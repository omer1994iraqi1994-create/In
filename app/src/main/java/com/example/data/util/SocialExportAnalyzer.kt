package com.example.data.util

import org.json.JSONArray
import org.json.JSONObject

data class SocialExportReport(
    val sourceName: String,
    val totalLines: Int,
    val estimatedMessages: Int,
    val topSenders: List<Pair<String, Int>>,
    val totalLinks: Int,
    val suspiciousLinks: List<String>,
    val scamScore: Int,
    val summaryAr: String,
    val summaryEn: String
)

/**
 * Analyzes user-authorized exported social data files (.txt WhatsApp exports, .json archives).
 * Runs 100% locally on device without uploading personal conversations anywhere.
 */
object SocialExportAnalyzer {
    private val waLineRegex = Regex("""^\[?\d{1,4}[/.\-]\d{1,2}[/.\-]\d{1,4}[,\s]+\d{1,2}:\d{2}(?::\d{2})?(?:\s?[APap][Mm])?\]?\s*[-–]?\s*([^:\n]{2,40}):\s+(.+)$""")
    private val urlRegex = Regex("""https?://[^\s<>"')]+""", RegexOption.IGNORE_CASE)

    fun analyzeTextExport(fileName: String, rawContent: String): SocialExportReport {
        val sample = if (rawContent.length > 200_000) rawContent.substring(0, 200_000) else rawContent
        val lines = sample.lines()
        val senderCounts = mutableMapOf<String, Int>()
        val extractedUrls = mutableSetOf<String>()
        var msgCount = 0

        if (sample.trimStart().startsWith("{") || sample.trimStart().startsWith("[")) {
            // Try structured JSON message archive parsing (Instagram/Facebook/Telegram style)
            runCatching {
                val arr = if (sample.trimStart().startsWith("[")) {
                    JSONArray(sample)
                } else {
                    val obj = JSONObject(sample)
                    obj.optJSONArray("messages") ?: obj.optJSONArray("items") ?: JSONArray()
                }
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val sender = item.optString("sender_name", item.optString("from", "Participant"))
                    val body = item.optString("content", item.optString("text", ""))
                    if (body.isNotBlank()) {
                        msgCount++
                        senderCounts[sender] = (senderCounts[sender] ?: 0) + 1
                        urlRegex.findAll(body).forEach { extractedUrls.add(it.value.trimEnd('.', ',')) }
                    }
                }
            }
        }

        if (msgCount == 0) {
            // Plain text chat export (e.g., WhatsApp .txt)
            for (line in lines) {
                val match = waLineRegex.find(line.trim())
                if (match != null) {
                    val sender = match.groupValues[1].trim()
                    val body = match.groupValues[2]
                    if (sender.isNotBlank() && body.isNotBlank()) {
                        msgCount++
                        senderCounts[sender] = (senderCounts[sender] ?: 0) + 1
                    }
                }
                urlRegex.findAll(line).forEach { extractedUrls.add(it.value.trimEnd('.', ',')) }
            }
        }

        val suspicious = extractedUrls.filter { url ->
            val res = CyberUrlAnalyzer.analyze(url)
            res.verdict == "DANGEROUS" || res.verdict == "SUSPICIOUS"
        }
        val scamCheck = ScamMessageAnalyzer.analyze(sample.take(25_000))
        val topSenders = senderCounts.entries
            .sortedByDescending { it.value }
            .take(5)
            .map { it.key to it.value }

        val effectiveMsgs = if (msgCount > 0) msgCount else lines.count { it.isNotBlank() }

        val summaryAr = "تم فحص $fileName محلياً: $effectiveMsgs سطر/رسالة، ${extractedUrls.size} رابط، " +
            "${suspicious.size} رابط مشبوه، ومؤشر مخاطر الاحتيال ${scamCheck.riskScore}/100."
        val summaryEn = "Locally analyzed $fileName: $effectiveMsgs messages/entries, ${extractedUrls.size} links, " +
            "${suspicious.size} suspicious link(s), scam risk score ${scamCheck.riskScore}/100."

        return SocialExportReport(
            sourceName = fileName,
            totalLines = lines.size,
            estimatedMessages = effectiveMsgs,
            topSenders = topSenders,
            totalLinks = extractedUrls.size,
            suspiciousLinks = suspicious.take(10),
            scamScore = scamCheck.riskScore,
            summaryAr = summaryAr,
            summaryEn = summaryEn
        )
    }
}
