package com.example.data.ml

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs
import kotlin.math.sqrt

data class RealVisionAnalysis(
    val extractedText: String,
    val labels: List<Pair<String, Float>>,
    val widthPx: Int,
    val heightPx: Int,
    val avgBrightness: Int, // 0..255
    val contrastScore: Int, // 0..100
    val dHashHex: String,
    val mlKitSucceeded: Boolean,
    val diagnosticNote: String
)

data class ImageComparisonResult(
    val similarityPercent: Int,
    val hammingDistance: Int,
    val hashA: String,
    val hashB: String,
    val sizeA: String,
    val sizeB: String,
    val verdict: String
)

/**
 * Real on-device computer vision engine:
 * - ML Kit OCR (Latin text extraction)
 * - ML Kit Image Labeling (object/scene recognition)
 * - 64-bit Perceptual Difference Hash (dHash) for image similarity comparison
 * - Real bitmap quality metrics & ColorMatrix enhancement
 */
object OnDeviceVisionEngine {

    suspend fun analyzeImageUri(context: Context, uri: Uri): RealVisionAnalysis =
        withContext(Dispatchers.IO) {
            val bitmap = decodeScaledBitmap(context, uri, 1280)
                ?: return@withContext RealVisionAnalysis(
                    extractedText = "",
                    labels = emptyList(),
                    widthPx = 0,
                    heightPx = 0,
                    avgBrightness = 0,
                    contrastScore = 0,
                    dHashHex = "",
                    mlKitSucceeded = false,
                    diagnosticNote = "Could not decode image stream."
                )

            val (brightness, contrast) = computeBrightnessContrast(bitmap)
            val dHash = computeDHash(bitmap)

            var ocrText = ""
            var labels = emptyList<Pair<String, Float>>()
            var mlOk = false
            val notes = mutableListOf<String>()

            runCatching {
                val inputImage = InputImage.fromBitmap(bitmap, 0)
                val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                val textResult = recognizer.process(inputImage).await()
                ocrText = textResult.text.trim()
                recognizer.close()
                mlOk = true
            }.onFailure { err ->
                notes.add("OCR unavailable: ${err.localizedMessage ?: "error"}")
            }

            runCatching {
                val inputImage = InputImage.fromBitmap(bitmap, 0)
                val labeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS)
                val labelResults = labeler.process(inputImage).await()
                labels = labelResults
                    .sortedByDescending { it.confidence }
                    .take(8)
                    .map { it.text to it.confidence }
                labeler.close()
                mlOk = true
            }.onFailure { err ->
                notes.add("Labeler unavailable: ${err.localizedMessage ?: "error"}")
            }

            val width = bitmap.width
            val height = bitmap.height
            bitmap.recycle()

            RealVisionAnalysis(
                extractedText = ocrText,
                labels = labels,
                widthPx = width,
                heightPx = height,
                avgBrightness = brightness,
                contrastScore = contrast,
                dHashHex = dHash.toULong().toString(16).padStart(16, '0'),
                mlKitSucceeded = mlOk,
                diagnosticNote = if (notes.isEmpty()) "On-device ML Kit completed." else notes.joinToString(" | ")
            )
        }

    suspend fun compareImages(
        context: Context,
        uriA: Uri,
        uriB: Uri,
        isArabic: Boolean
    ): ImageComparisonResult? = withContext(Dispatchers.IO) {
        val bmpA = decodeScaledBitmap(context, uriA, 512) ?: return@withContext null
        val bmpB = decodeScaledBitmap(context, uriB, 512) ?: run {
            bmpA.recycle()
            return@withContext null
        }

        val hashA = computeDHash(bmpA)
        val hashB = computeDHash(bmpB)
        val dist = hammingDistance64(hashA, hashB)
        val similarity = (((64 - dist) / 64.0) * 100.0).toInt().coerceIn(0, 100)
        val sizeA = "${bmpA.width}×${bmpA.height}"
        val sizeB = "${bmpB.width}×${bmpB.height}"
        bmpA.recycle()
        bmpB.recycle()

        val verdict = when {
            similarity >= 92 -> if (isArabic) "تطابق بصري شبه تام (نسخة مكررة أو معادة الحفظ)" else "Near-identical visual match (duplicate or re-saved copy)"
            similarity >= 76 -> if (isArabic) "تشابه بصري مرتفع (قد تكون لقطة مقصوصة أو معدّلة)" else "High visual similarity (likely cropped or edited)"
            similarity >= 55 -> if (isArabic) "تشابه متوسط في التكوين" else "Moderate structural similarity"
            else -> if (isArabic) "صورتان مختلفتان بصرياً" else "Visually distinct images"
        }

        ImageComparisonResult(
            similarityPercent = similarity,
            hammingDistance = dist,
            hashA = hashA.toULong().toString(16).padStart(16, '0'),
            hashB = hashB.toULong().toString(16).padStart(16, '0'),
            sizeA = sizeA,
            sizeB = sizeB,
            verdict = verdict
        )
    }

    suspend fun enhanceImageForDocumentReadability(
        context: Context,
        uri: Uri,
        contrastFactor: Float = 1.28f,
        brightnessOffset: Float = 14f
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val source = decodeScaledBitmap(context, uri, 1600)
                ?: error("Unable to load source image")
            val output = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(output)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            val translate = (-0.5f * contrastFactor + 0.5f) * 255f + brightnessOffset
            val cm = ColorMatrix(
                floatArrayOf(
                    contrastFactor, 0f, 0f, 0f, translate,
                    0f, contrastFactor, 0f, 0f, translate,
                    0f, 0f, contrastFactor, 0f, translate,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            paint.colorFilter = ColorMatrixColorFilter(cm)
            canvas.drawBitmap(source, 0f, 0f, paint)
            source.recycle()

            val dir = File(context.cacheDir, "reports").apply { mkdirs() }
            val outFile = File(dir, "TitanEnhanced_${System.currentTimeMillis()}.png")
            FileOutputStream(outFile).use { output.compress(Bitmap.CompressFormat.PNG, 95, it) }
            output.recycle()
            outFile
        }
    }

    private fun decodeScaledBitmap(context: Context, uri: Uri, maxDim: Int): Bitmap? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            var sample = 1
            while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            }
        }.getOrNull()
    }

    internal fun computeDHash(bitmap: Bitmap): Long {
        val scaled = Bitmap.createScaledBitmap(bitmap, 9, 8, true)
        var hash = 0L
        var bit = 0
        for (y in 0 until 8) {
            for (x in 0 until 8) {
                val left = luminance(scaled.getPixel(x, y))
                val right = luminance(scaled.getPixel(x + 1, y))
                if (left > right) {
                    hash = hash or (1L shl bit)
                }
                bit++
            }
        }
        if (scaled != bitmap) scaled.recycle()
        return hash
    }

    private fun computeBrightnessContrast(bitmap: Bitmap): Pair<Int, Int> {
        val tiny = Bitmap.createScaledBitmap(bitmap, 64, 64, true)
        var sum = 0.0
        var sqSum = 0.0
        val count = 64 * 64
        for (y in 0 until 64) {
            for (x in 0 until 64) {
                val lum = luminance(tiny.getPixel(x, y)).toDouble()
                sum += lum
                sqSum += lum * lum
            }
        }
        if (tiny != bitmap) tiny.recycle()
        val mean = sum / count
        val variance = (sqSum / count) - (mean * mean)
        val stdDev = sqrt(variance.coerceAtLeast(0.0))
        val contrastScore = ((stdDev / 90.0) * 100.0).toInt().coerceIn(0, 100)
        return mean.toInt().coerceIn(0, 255) to contrastScore
    }

    private fun luminance(color: Int): Int {
        val r = (color shr 16) and 0xFF
        val g = (color shr 8) and 0xFF
        val b = color and 0xFF
        return (0.299 * r + 0.587 * g + 0.114 * b).toInt()
    }

    internal fun hammingDistance64(a: Long, b: Long): Int = (a xor b).countOneBits()

    fun similarityFromHex(hexA: String, hexB: String): Int {
        val a = hexA.toULongOrNull(16)?.toLong() ?: return 0
        val b = hexB.toULongOrNull(16)?.toLong() ?: return 0
        return (((64 - abs(hammingDistance64(a, b))) / 64.0) * 100.0).toInt().coerceIn(0, 100)
    }
}
