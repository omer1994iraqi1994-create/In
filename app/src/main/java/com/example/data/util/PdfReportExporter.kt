package com.example.data.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.local.AppealEntity
import com.example.data.local.CaseActionEntity
import com.example.data.local.RecoveryCaseEntity
import com.example.data.model.CaseAssessment
import com.example.data.model.CaseStatus
import com.example.data.model.IssueType
import com.example.data.model.PlatformCatalog
import java.io.File
import java.io.FileOutputStream

/**
 * Generates real multi-section PDF recovery dossiers locally using Android PdfDocument
 * and exposes them safely via FileProvider for sharing or printing.
 */
object PdfReportExporter {

    fun generateAndShare(
        context: Context,
        caseEntity: RecoveryCaseEntity,
        actions: List<CaseActionEntity>,
        appeals: List<AppealEntity>,
        assessment: CaseAssessment,
        isArabic: Boolean
    ): Result<File> = runCatching {
        val pdf = PdfDocument()
        val pageWidth = 595 // A4 pt
        val pageHeight = 842
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        val platform = PlatformCatalog.byId(caseEntity.platformId)
        val issue = IssueType.fromId(caseEntity.issueType)
        val status = CaseStatus.fromId(caseEntity.status)

        // Header banner
        val headerPaint = Paint().apply { color = Color.rgb(12, 14, 36) }
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 116f, headerPaint)

        val accentPaint = Paint().apply { color = Color.rgb(139, 92, 246) }
        canvas.drawRect(0f, 112f, pageWidth.toFloat(), 116f, accentPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(125, 211, 252)
            textSize = 11.5f
        }
        canvas.drawText("RECOVERY AI X INFINITY", 36f, 48f, titlePaint)
        canvas.drawText(
            "Official Account Recovery Case Dossier  •  Case ${caseEntity.caseCode}",
            36f,
            72f,
            subtitlePaint
        )
        canvas.drawText(
            "Generated: ${DateTimeUtils.formatDateTime(System.currentTimeMillis(), false)}",
            36f,
            92f,
            subtitlePaint
        )

        var y = 148f
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(109, 40, 217)
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(24, 28, 52)
            textSize = 11f
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(92, 100, 130)
            textSize = 10f
        }
        val boxBg = Paint().apply { color = Color.rgb(244, 245, 252) }
        val boxBorder = Paint().apply {
            color = Color.rgb(212, 218, 240)
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        // Summary card
        val cardRect = RectF(36f, y - 16f, pageWidth - 36f, y + 104f)
        canvas.drawRoundRect(cardRect, 10f, 10f, boxBg)
        canvas.drawRoundRect(cardRect, 10f, 10f, boxBorder)

        canvas.drawText("CASE OVERVIEW", 50f, y + 6f, sectionPaint)
        y += 28f
        canvas.drawText("Platform: ${platform.name}   |   Handle: ${caseEntity.accountHandle}", 50f, y, bodyPaint)
        y += 18f
        canvas.drawText("Issue Type: ${issue.labelEn}   |   Status: ${status.labelEn}", 50f, y, bodyPaint)
        y += 18f
        canvas.drawText(
            "Completeness Score: ${caseEntity.completenessScore}%   |   Submitted: ${DateTimeUtils.formatDate(caseEntity.submittedAtMillis, false)}",
            50f,
            y,
            bodyPaint
        )
        y += 18f
        canvas.drawText("Official Portal: ${platform.primaryRecoveryUrl}", 50f, y, mutedPaint)
        y += 42f

        // Assessment section
        canvas.drawText("RECOVERY INTELLIGENCE ASSESSMENT", 36f, y, sectionPaint)
        y += 18f
        y = drawWrappedText(canvas, "What happened: ${assessment.whatHappenedEn}", 36f, y, 520f, bodyPaint)
        y += 6f
        y = drawWrappedText(canvas, "Official action: ${assessment.officialActionEn}", 36f, y, 520f, bodyPaint)
        y += 6f
        y = drawWrappedText(canvas, "Next step: ${assessment.nextStepEn}", 36f, y, 520f, bodyPaint)
        if (assessment.missingInfoEn.isNotEmpty()) {
            y += 6f
            y = drawWrappedText(
                canvas,
                "Missing info: ${assessment.missingInfoEn.joinToString("; ")}",
                36f,
                y,
                520f,
                bodyPaint
            )
        }
        y += 22f

        // Action timeline
        canvas.drawText("ACTION TIMELINE (${actions.size})", 36f, y, sectionPaint)
        y += 18f
        if (actions.isEmpty()) {
            canvas.drawText("No actions logged yet.", 36f, y, mutedPaint)
            y += 18f
        } else {
            actions.take(8).forEach { act ->
                if (y < pageHeight - 130f) {
                    val dateStr = DateTimeUtils.formatDateTime(act.timestampMillis, false)
                    y = drawWrappedText(canvas, "• [$dateStr] ${act.title} — ${act.detail}", 36f, y, 520f, bodyPaint)
                    y += 4f
                }
            }
        }
        y += 16f

        // Saved Appeals
        if (y < pageHeight - 150f) {
            canvas.drawText("LINKED APPEALS (${appeals.size})", 36f, y, sectionPaint)
            y += 18f
            if (appeals.isEmpty()) {
                canvas.drawText("No appeals saved for this case yet.", 36f, y, mutedPaint)
            } else {
                appeals.take(3).forEach { ap ->
                    if (y < pageHeight - 110f) {
                        y = drawWrappedText(canvas, "• ${ap.subject} (${ap.languageCode.uppercase()})", 36f, y, 520f, bodyPaint)
                        y += 4f
                    }
                }
            }
        }

        // Footer disclaimer
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(110, 118, 146)
            textSize = 9f
        }
        canvas.drawLine(36f, pageHeight - 54f, pageWidth - 36f, pageHeight - 54f, boxBorder)
        canvas.drawText(
            "Disclaimer: Recovery AI X Infinity guides official recovery channels only and holds no internal access to any platform.",
            36f,
            pageHeight - 36f,
            footerPaint
        )
        canvas.drawText(
            "Privacy: Never store passwords or OTP verification codes in this report.",
            36f,
            pageHeight - 22f,
            footerPaint
        )

        pdf.finishPage(page)

        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(reportsDir, "Recovery_${caseEntity.caseCode}.pdf")
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_SUBJECT,
                if (isArabic) "تقرير استرداد الحساب ${caseEntity.caseCode}" else "Recovery Report ${caseEntity.caseCode}"
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(
            shareIntent,
            if (isArabic) "مشاركة تقرير PDF" else "Share PDF Report"
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
        file
    }

    private fun drawWrappedText(
        canvas: android.graphics.Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint
    ): Float {
        var y = startY
        val words = text.split(" ")
        var line = StringBuilder()
        for (word in words) {
            val candidate = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(candidate) > maxWidth) {
                canvas.drawText(line.toString(), x, y, paint)
                y += 15f
                line = StringBuilder(word)
            } else {
                line = StringBuilder(candidate)
            }
        }
        if (line.isNotEmpty()) {
            canvas.drawText(line.toString(), x, y, paint)
            y += 15f
        }
        return y
    }
}
