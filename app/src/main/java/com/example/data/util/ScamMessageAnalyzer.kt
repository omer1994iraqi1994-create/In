package com.example.data.util

import com.example.data.model.CyberScanResult

data class ScamMessageReport(
    val riskScore: Int, // 0..100
    val verdict: String, // "LOW_RISK", "SUSPICIOUS", "SCAM_ALERT"
    val indicatorsAr: List<String>,
    val indicatorsEn: List<String>,
    val extractedUrls: List<String>,
    val dangerousUrls: List<CyberScanResult>
)

/**
 * Defensive scam & social-engineering message detector supporting Iraqi Arabic, MSA, and English.
 */
object ScamMessageAnalyzer {
    private val urlRegex = Regex("""https?://[^\s<>"')]+""", RegexOption.IGNORE_CASE)

    private val otpTerms = listOf(
        "otp", "verification code", "6-digit", "security code", "send the code",
        "رمز التحقق", "كود التحقق", "الكود", "دز الكود", "دزلي الرمز", "رمز الأمان", "ارسل الرمز", "الرقم السري"
    )
    private val urgencyTerms = listOf(
        "urgent", "immediately", "24 hours", "permanently deleted", "final warning", "last chance",
        "فوراً", "عاجل", "خلال 24 ساعة", "سيتم حذف", "تحذير نهائي", "آخر فرصة", "راح ينحذف", "ينسد"
    )
    private val paymentTerms = listOf(
        "pay", "fee", "usdt", "crypto", "bitcoin", "gift card", "zain cash", "asia hawala", "mastercard", "qi card",
        "فلوس", "تحويل", "رصيد", "دفع", "زين كاش", "آسيا حوالة", "ماستر", "مقابل", "رسوم", "تبرع", "كارت"
    )
    private val impersonationTerms = listOf(
        "meta support", "instagram team", "facebook security", "whatsapp team", "copyright infringement",
        "blue badge", "verified badge", "فريق الدعم", "إدارة إنستغرام", "إدارة فيسبوك", "حقوق النشر", "توثيق الحساب", "العلامة الزرقاء"
    )

    fun analyze(text: String): ScamMessageReport {
        val lower = text.lowercase()
        val indicatorsAr = mutableListOf<String>()
        val indicatorsEn = mutableListOf<String>()
        var score = 0

        val urls = urlRegex.findAll(text).map { it.value.trimEnd('.', ',', ';') }.distinct().toList()
        val analyzedUrls = urls.map { CyberUrlAnalyzer.analyze(it) }
        val riskyUrls = analyzedUrls.filter { it.verdict == "DANGEROUS" || it.verdict == "SUSPICIOUS" }

        if (otpTerms.any { it in lower }) {
            score += 40
            indicatorsAr.add("طلب رمز تحقق أو كلمة مرور (مؤشر احتيال شديد الخطورة).")
            indicatorsEn.add("Requests OTP/verification code or password (critical scam indicator).")
        }
        if (paymentTerms.any { it in lower }) {
            score += 28
            indicatorsAr.add("طلب دفع مالي أو تحويل رصيد / عملات رقمية مقابل خدمة أو استرداد.")
            indicatorsEn.add("Mentions payment, transfer, crypto, or gift card for recovery/service.")
        }
        if (urgencyTerms.any { it in lower }) {
            score += 20
            indicatorsAr.add("أسلوب ضغط واستعجال وتهديد بحذف الحساب خلال وقت قصير.")
            indicatorsEn.add("Uses high-pressure urgency or threats of imminent account deletion.")
        }
        if (impersonationTerms.any { it in lower }) {
            score += 20
            indicatorsAr.add("انتحال محتمل لصفة فريق الدعم الرسمي أو حقوق النشر أو التوثيق.")
            indicatorsEn.add("Potential impersonation of official platform support, copyright, or verification.")
        }
        if (riskyUrls.isNotEmpty()) {
            val maxRisk = riskyUrls.maxOf { it.riskScore }
            score += if (maxRisk >= 55) 40 else 22
            indicatorsAr.add("يحتوي النص على رابط مشبوه أو مزيف (${riskyUrls.size}).")
            indicatorsEn.add("Contains suspicious or phishing URL(s) (${riskyUrls.size}).")
        }

        if (indicatorsEn.isEmpty()) {
            indicatorsAr.add("لم تُرصد مؤشرات احتيال شائعة، لكن لا تشارك بيانات الدخول أبداً.")
            indicatorsEn.add("No common scam phrases detected — still never share login credentials.")
        }

        val finalScore = score.coerceIn(0, 100)
        val verdict = when {
            finalScore >= 55 -> "SCAM_ALERT"
            finalScore >= 25 -> "SUSPICIOUS"
            else -> "LOW_RISK"
        }

        return ScamMessageReport(
            riskScore = finalScore,
            verdict = verdict,
            indicatorsAr = indicatorsAr,
            indicatorsEn = indicatorsEn,
            extractedUrls = urls,
            dangerousUrls = riskyUrls
        )
    }
}
