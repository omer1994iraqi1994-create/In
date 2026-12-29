package com.example.data.util

import com.example.data.model.CyberFinding
import com.example.data.model.CyberScanResult
import com.example.data.model.PlatformCatalog
import java.net.URI
import kotlin.math.min

/**
 * Deterministic local phishing & official-link verification engine.
 * Never connects to or loads untrusted URLs.
 */
object CyberUrlAnalyzer {
    private val shorteners = setOf(
        "bit.ly", "tinyurl.com", "t.co", "rb.gy", "is.gd", "shorturl.at",
        "cutt.ly", "goo.gl", "ow.ly", "buff.ly", "rebrand.ly"
    )

    private val suspiciousTlds = setOf(
        ".xyz", ".top", ".click", ".vip", ".support", ".online", ".site",
        ".info", ".icu", ".shop", ".club", ".rest", ".zip", ".buzz", ".loan"
    )

    private val phishingKeywords = listOf(
        "verify", "unlock", "appeal", "suspended", "disabled", "recover",
        "security-check", "login-fix", "helpdesk", "confirm", "bonus",
        "blue-badge", "meta-support", "ticket", "free-recovery", "password-reset"
    )

    private val brandRootMap = mapOf(
        "instagram" to "instagram",
        "facebook" to "facebook",
        "tiktok" to "tiktok",
        "snapchat" to "snapchat",
        "whatsapp" to "whatsapp",
        "telegram" to "telegram",
        "google" to "google"
    )

    private val ipRegex = Regex("""^\d{1,3}(\.\d{1,3}){3}$""")

    fun analyze(rawInput: String): CyberScanResult {
        val cleaned = rawInput.trim()
        if (cleaned.isEmpty()) {
            return CyberScanResult(
                inputUrl = rawInput,
                normalizedHost = "",
                riskScore = 0,
                verdict = "SUSPICIOUS",
                matchedPlatformId = null,
                findings = listOf(
                    CyberFinding(
                        titleAr = "الرابط فارغ",
                        titleEn = "Empty URL",
                        severity = "WARN",
                        detailAr = "أدخل رابطاً كاملاً للتحقق منه محلياً بأمان.",
                        detailEn = "Enter a URL to inspect locally without opening it."
                    )
                ),
                adviceAr = "لا تفتح أي رابط يصلك برسالة مفاجئة قبل التحقق من نطاقه الرسمي.",
                adviceEn = "Never open unexpected recovery links before verifying the official domain."
            )
        }

        val withScheme = if (cleaned.startsWith("http://", ignoreCase = true) ||
            cleaned.startsWith("https://", ignoreCase = true)
        ) cleaned else "https://$cleaned"

        val parsed = runCatching { URI(withScheme) }.getOrNull()
        val rawHost = parsed?.host?.lowercase().orEmpty().removePrefix("www.")
        val rawScheme = parsed?.scheme?.lowercase().orEmpty()
        val fullLower = withScheme.lowercase()
        val afterScheme = withScheme.substringAfter("://", withScheme)
        val authority = afterScheme.substringBefore("/")
        val hasAtSymbol = parsed?.userInfo != null || "@" in authority

        val findings = mutableListOf<CyberFinding>()
        var score = 0

        if (rawHost.isEmpty()) {
            return CyberScanResult(
                inputUrl = rawInput,
                normalizedHost = cleaned,
                riskScore = 65,
                verdict = "SUSPICIOUS",
                matchedPlatformId = null,
                findings = listOf(
                    CyberFinding(
                        titleAr = "صيغة رابط غير قياسية",
                        titleEn = "Malformed URL Format",
                        severity = "HIGH",
                        detailAr = "تعذّر تحليل اسم النطاق بشكل صحيح؛ غالباً ما تُستخدم الصيغ الملتبسة لإخفاء المواقع المزيفة.",
                        detailEn = "Host could not be safely parsed. Obfuscated links are often used in phishing."
                    )
                ),
                adviceAr = "تجنب الضغط على هذا الرابط وادخل مباشرة إلى مركز المساعدة الرسمي من داخل التطبيق.",
                adviceEn = "Do not click this link. Navigate directly inside the official app."
            )
        }

        // Check exact official platform match
        val matchedOfficialPlatform = PlatformCatalog.all.firstOrNull { platform ->
            platform.officialDomains.any { official ->
                rawHost == official || rawHost.endsWith(".$official")
            }
        }

        if (matchedOfficialPlatform != null && !hasAtSymbol && rawScheme == "https") {
            findings.add(
                CyberFinding(
                    titleAr = "نطاق رسمي موثوق (${matchedOfficialPlatform.name})",
                    titleEn = "Verified Official Domain (${matchedOfficialPlatform.name})",
                    severity = "SAFE",
                    detailAr = "يتطابق النطاق $rawHost تماماً مع القائمة الرسمية المعتمدة لمنصة ${matchedOfficialPlatform.nameAr}.",
                    detailEn = "The domain $rawHost matches the official verified domain list for ${matchedOfficialPlatform.name}."
                )
            )
            return CyberScanResult(
                inputUrl = rawInput,
                normalizedHost = rawHost,
                riskScore = 5,
                verdict = "OFFICIAL",
                matchedPlatformId = matchedOfficialPlatform.id,
                findings = findings,
                adviceAr = "النطاق رسمي وآمن مبدئياً. مع ذلك تأكد دائماً أنك لا تشارك رموز التحقق أو كلمة المرور مع أي شخص.",
                adviceEn = "Domain looks official and uses HTTPS. Still never share OTP codes or passwords with anyone."
            )
        }

        // Not official — run deep phishing heuristics
        if (rawScheme == "http" || cleaned.startsWith("http://", ignoreCase = true)) {
            score += 25
            findings.add(
                CyberFinding(
                    titleAr = "اتصال غير مشفر (HTTP)",
                    titleEn = "Insecure HTTP Protocol",
                    severity = "HIGH",
                    detailAr = "المواقع الرسمية لا تستخدم http:// غير المشفر لصفحات الدخول أو الاسترداد.",
                    detailEn = "Official recovery pages never use unencrypted HTTP."
                )
            )
        }

        if (hasAtSymbol) {
            score += 45
            findings.add(
                CyberFinding(
                    titleAr = "حيلة تضليل بالرمز (@)",
                    titleEn = "Credential-Masking '@' Trick",
                    severity = "HIGH",
                    detailAr = "وجود @ قبل النطاق يخفي الوجهة الحقيقية للموقع وهو أسلوب تصيد خطير جداً.",
                    detailEn = "The '@' symbol masks the real destination host — a classic phishing attack."
                )
            )
        }

        if (ipRegex.matches(rawHost)) {
            score += 45
            findings.add(
                CyberFinding(
                    titleAr = "عنوان IP مباشر بدلاً من نطاق رسمي",
                    titleEn = "Raw IP Address Host",
                    severity = "HIGH",
                    detailAr = "الشركات العالمية لا تطلب استرداد الحساب عبر عنوان رقمي مثل $rawHost.",
                    detailEn = "Legitimate platforms never conduct account recovery on a raw IP address."
                )
            )
        }

        if ("xn--" in rawHost) {
            score += 40
            findings.add(
                CyberFinding(
                    titleAr = "نطاق متشابه بصرياً (Punycode/IDN)",
                    titleEn = "Homograph Punycode Detected",
                    severity = "HIGH",
                    detailAr = "يحتوي النطاق على رموز ترميز دولية (xn--) قد تُستخدم لتقليد أحرف رسمية.",
                    detailEn = "Domain contains xn-- punycode commonly used for visual lookalike spoofing."
                )
            )
        }

        if (shorteners.any { rawHost == it || rawHost.endsWith(".$it") }) {
            score += 30
            findings.add(
                CyberFinding(
                    titleAr = "رابط مختصر يخفي الوجهة",
                    titleEn = "Shortened URL Hiding Destination",
                    severity = "WARN",
                    detailAr = "لا يمكن الوثوق بروابط الاسترداد المختصرة لأنها تخفي الموقع النهائي.",
                    detailEn = "Shortened links hide their real destination and should never be used for account recovery."
                )
            )
        }

        val badTld = suspiciousTlds.firstOrNull { rawHost.endsWith(it) }
        if (badTld != null) {
            score += 25
            findings.add(
                CyberFinding(
                    titleAr = "امتداد نطاق مشبوه ($badTld)",
                    titleEn = "High-Risk TLD ($badTld)",
                    severity = "HIGH",
                    detailAr = "المنصات الرسمية تستخدم نطاقات .com أو .org الرسمية وليس $badTld.",
                    detailEn = "Official portals do not operate account recovery under $badTld."
                )
            )
        }

        // Lookalike / Typosquatting check
        val hostLabels = rawHost.split(".")
        val suspectedBrand = findSpoofedBrand(rawHost, hostLabels)
        if (suspectedBrand != null) {
            score += 45
            findings.add(
                CyberFinding(
                    titleAr = "محاولة تقليد منصة $suspectedBrand",
                    titleEn = "Possible Brand Impersonation ($suspectedBrand)",
                    severity = "HIGH",
                    detailAr = "يبدو أن النطاق ينتحل اسم $suspectedBrand لكنه ليس ضمن النطاقات الرسمية المعتمدة.",
                    detailEn = "This host mimics '$suspectedBrand' while pointing outside its official domains."
                )
            )
        }

        val hitKeywords = phishingKeywords.filter { it in fullLower }
        if (hitKeywords.isNotEmpty()) {
            score += min(30, hitKeywords.size * 12)
            findings.add(
                CyberFinding(
                    titleAr = "عبارات استدراج شائعة في التصيد",
                    titleEn = "Phishing Keyword Triggers",
                    severity = "WARN",
                    detailAr = "رُصدت كلمات حساسة مثل: ${hitKeywords.take(3).joinToString(", ")} خارج النطاق الرسمي.",
                    detailEn = "Detected sensitive words (${hitKeywords.take(3).joinToString(", ")}) on a non-official host."
                )
            )
        }

        if (rawHost.count { it == '-' } >= 2 || hostLabels.size >= 4) {
            score += 18
            findings.add(
                CyberFinding(
                    titleAr = "بنية نطاقات فرعية معقدة",
                    titleEn = "Complex Subdomain/Hyphen Pattern",
                    severity = "WARN",
                    detailAr = "كثرة الشرطات أو النطاقات الفرعية شائعة في صفحات التصيد لإرباك المستخدم.",
                    detailEn = "Excessive hyphens or deep subdomains are frequently used to disguise phishing sites."
                )
            )
        }

        if (findings.isEmpty()) {
            score = 35
            findings.add(
                CyberFinding(
                    titleAr = "نطاق غير مدرج ضمن المراكز الرسمية",
                    titleEn = "Unverified Third-Party Domain",
                    severity = "WARN",
                    detailAr = "هذا الموقع ليس ضمن القائمة الرسمية لإنستغرام أو فيسبوك أو تيك توك أو سناب أو واتساب أو تيليغرام أو جوجل.",
                    detailEn = "This domain is not in the verified official help center list for supported platforms."
                )
            )
        }

        val finalScore = score.coerceIn(0, 100)
        val verdict = when {
            finalScore >= 55 -> "DANGEROUS"
            else -> "SUSPICIOUS"
        }

        return CyberScanResult(
            inputUrl = rawInput,
            normalizedHost = rawHost,
            riskScore = finalScore,
            verdict = verdict,
            matchedPlatformId = suspectedBrand,
            findings = findings,
            adviceAr = if (verdict == "DANGEROUS") {
                "تحذير أمني: لا تُدخل كلمة المرور أو رمز التحقق أو صورة هويتك في هذا الموقع إطلاقاً!"
            } else {
                "تريّث: هذا الرابط غير رسمي. اعتمد فقط على المراكز الرسمية داخل قسم المنصات."
            },
            adviceEn = if (verdict == "DANGEROUS") {
                "Security alert: NEVER enter your password, OTP code, or ID documents on this site."
            } else {
                "Proceed with caution: unverified host. Use only official links inside the Platforms tab."
            }
        )
    }

    private fun findSpoofedBrand(rawHost: String, labels: List<String>): String? {
        brandRootMap.forEach { (id, root) ->
            if (root in rawHost || "meta" in rawHost && (id == "instagram" || id == "facebook")) {
                return id
            }
            for (label in labels.dropLast(1)) {
                if (label.length >= 5 && levenshtein(label, root) in 1..2) {
                    return id
                }
            }
        }
        return null
    }

    internal fun levenshtein(a: String, b: String): Int {
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j
        for (i in 1..a.length) {
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[i][j] = min(
                    min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        return dp[a.length][b.length]
    }
}
