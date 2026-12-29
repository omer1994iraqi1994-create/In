package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.FacebookAccent
import com.example.ui.theme.GoogleAccent
import com.example.ui.theme.InstagramAccent
import com.example.ui.theme.SnapchatAccent
import com.example.ui.theme.TelegramAccent
import com.example.ui.theme.TikTokAccent
import com.example.ui.theme.WhatsAppAccent

enum class IssueType(val id: String, val labelAr: String, val labelEn: String) {
    DISABLED("disabled", "تعطيل أو حظر الحساب", "Account Disabled / Suspended"),
    HACKED("hacked", "اختراق وسرقة الحساب", "Hacked / Compromised"),
    LOGIN_LOST("login_lost", "فقدان بيانات الدخول أو 2FA", "Lost Login / 2FA"),
    ID_VERIFICATION("id_verification", "مشاكل التحقق من الهوية", "Identity Verification"),
    APPEAL_REJECTED("appeal_rejected", "رفض الاعتراض السابق", "Appeal Rejected");

    fun label(isArabic: Boolean): String = if (isArabic) labelAr else labelEn

    companion object {
        fun fromId(id: String): IssueType = entries.firstOrNull { it.id == id } ?: DISABLED
    }
}

enum class CaseStatus(val id: String, val labelAr: String, val labelEn: String) {
    DIAGNOSING("diagnosing", "قيد التحليل", "Diagnosing"),
    APPEAL_READY("appeal_ready", "جاهز للاعتراض", "Appeal Ready"),
    SUBMITTED("submitted", "تم الإرسال رسمياً", "Submitted"),
    WAITING_REPLY("waiting_reply", "بانتظار الرد", "Waiting Reply"),
    RESOLVED("resolved", "تم الاسترداد", "Resolved"),
    CLOSED("closed", "مغلق", "Closed");

    fun label(isArabic: Boolean): String = if (isArabic) labelAr else labelEn

    companion object {
        fun fromId(id: String): CaseStatus = entries.firstOrNull { it.id == id } ?: DIAGNOSING
    }
}

enum class AppealTone(val id: String, val labelAr: String, val labelEn: String) {
    FORMAL("formal", "رسمي وقانوني", "Formal & Professional"),
    CONCISE("concise", "مختصر ومباشر", "Concise & Direct"),
    URGENT_SECURITY("urgent_security", "أمني (اختراق)", "Urgent Security");

    fun label(isArabic: Boolean): String = if (isArabic) labelAr else labelEn
}

data class OfficialLink(
    val labelAr: String,
    val labelEn: String,
    val url: String
)

data class PlatformModule(
    val id: String,
    val name: String,
    val nameAr: String,
    val badgeCode: String,
    val accent: Color,
    val officialDomains: List<String>,
    val helpCenterUrl: String,
    val primaryRecoveryUrl: String,
    val officialLinks: List<OfficialLink>,
    val scenarios: Map<IssueType, List<String>>,
    val scenariosEn: Map<IssueType, List<String>>,
    val responseWindowAr: String,
    val responseWindowEn: String
) {
    fun displayName(isArabic: Boolean): String = if (isArabic) "$nameAr ($name)" else name
    fun shortName(isArabic: Boolean): String = if (isArabic) nameAr else name
    fun stepsFor(issue: IssueType, isArabic: Boolean): List<String> =
        (if (isArabic) scenarios[issue] else scenariosEn[issue]).orEmpty()
}

data class CaseAssessment(
    val completenessScore: Int,
    val whatHappenedAr: String,
    val whatHappenedEn: String,
    val availableInfoAr: List<String>,
    val availableInfoEn: List<String>,
    val missingInfoAr: List<String>,
    val missingInfoEn: List<String>,
    val officialActionAr: String,
    val officialActionEn: String,
    val nextStepAr: String,
    val nextStepEn: String,
    val needsRejectionAnalysis: Boolean,
    val explanationAr: String,
    val explanationEn: String
)

data class VisionAnalysisResult(
    val platformId: String,
    val issueType: IssueType,
    val extractedSnippet: String,
    val explanation: String,
    val recommendedAction: String,
    val confidenceNote: String,
    val isSampleAi: Boolean = true
)

data class GeneratedAppeal(
    val subject: String,
    val body: String,
    val improvementNotes: List<String>,
    val isSampleAi: Boolean = true
)

data class ReplyAnalysis(
    val outcomeLabel: String,
    val summary: String,
    val nextAction: String,
    val isSampleAi: Boolean = true
)

data class CyberFinding(
    val titleAr: String,
    val titleEn: String,
    val severity: String, // "SAFE", "WARN", "HIGH"
    val detailAr: String,
    val detailEn: String
)

data class CyberScanResult(
    val inputUrl: String,
    val normalizedHost: String,
    val riskScore: Int, // 0 = safe, 100 = critical phishing risk
    val verdict: String, // "OFFICIAL", "SUSPICIOUS", "DANGEROUS"
    val matchedPlatformId: String?,
    val findings: List<CyberFinding>,
    val adviceAr: String,
    val adviceEn: String
)

object PlatformCatalog {
    val all: List<PlatformModule> = listOf(
        PlatformModule(
            id = "instagram",
            name = "Instagram",
            nameAr = "إنستغرام",
            badgeCode = "IG",
            accent = InstagramAccent,
            officialDomains = listOf("instagram.com", "help.instagram.com", "meta.com", "facebook.com"),
            helpCenterUrl = "https://help.instagram.com/",
            primaryRecoveryUrl = "https://www.instagram.com/hacked/",
            officialLinks = listOf(
                OfficialLink("مركز مساعدة إنستغرام", "Instagram Help Center", "https://help.instagram.com/"),
                OfficialLink("بوابة الحسابات المخترقة", "Hacked Account Portal", "https://www.instagram.com/hacked/"),
                OfficialLink("إعدادات الأمان والمصادقة", "Security & 2FA Guide", "https://help.instagram.com/566810106808145")
            ),
            scenarios = mapOf(
                IssueType.DISABLED to listOf(
                    "افتح تطبيق إنستغرام وسجّل الدخول لقراءة سبب التعطيل بدقة.",
                    "اضغط على خيار الاعتراض (Request Review / Appeal) داخل الشاشة الرسمية.",
                    "أتمم التحقق بالفيديو أو الهوية الحكومية فقط عبر واجهة Meta الرسمية.",
                    "تابع البريد الإلكتروني المرتبط بالحساب لرسائل المراجعة."
                ),
                IssueType.HACKED to listOf(
                    "انتقل فوراً إلى instagram.com/hacked من متصفح موثوق.",
                    "تحقق من بريدك للبحث عن رسالة من security@mail.instagram.com للتراجع عن تغيير البريد.",
                    "قدّم فيديو سيلفي للتحقق من الملكية إذا طُلبت الصور الشخصية.",
                    "فعّل المصادقة الثنائية بتطبيق مصادقة فور استرجاع الوصول."
                ),
                IssueType.LOGIN_LOST to listOf(
                    "استخدم خيار «هل نسيت كلمة السر؟» وأدخل اسم المستخدم أو البريد أو الهاتف.",
                    "تحقق من رموز الاسترداد الاحتياطية (Backup Codes) الخاصة بالمصادقة الثنائية.",
                    "اطلب دعماً إضافياً عبر خيار Need more help في شاشة الدخول."
                ),
                IssueType.ID_VERIFICATION to listOf(
                    "التقط صورة واضحة لهوية رسمية بدون انعكاس أو قص للأطراف.",
                    "تأكد من مطابقة الاسم وتاريخ الميلاد للمعلومات المسجلة إن أمكن.",
                    "امتنع تماماً عن إرسال الهوية عبر أي رابط أو حساب خارج التطبيق الرسمي."
                ),
                IssueType.APPEAL_REJECTED to listOf(
                    "احتفظ بلقطة شاشة من قرار الرفض مع التاريخ.",
                    "راجع سياسات المجتمع للتأكد من عدم تكرار نفس سبب الرفض في النص.",
                    "أعد التقديم فقط عند توفر خيار مراجعة رسمي إضافي أو تحقق ملكية عبر Meta Verified."
                )
            ),
            scenariosEn = mapOf(
                IssueType.DISABLED to listOf(
                    "Sign in inside the official Instagram app to read the exact suspension notice.",
                    "Tap Appeal / Request Review inside the official screen.",
                    "Complete video selfie or ID verification exclusively within Meta's official flow.",
                    "Monitor the registered email inbox for official review updates."
                ),
                IssueType.HACKED to listOf(
                    "Visit instagram.com/hacked from a trusted browser immediately.",
                    "Search your inbox for security@mail.instagram.com to revert unauthorized email changes.",
                    "Submit a video selfie verification if requested by Instagram.",
                    "Enable an authenticator app for 2FA immediately after recovery."
                ),
                IssueType.LOGIN_LOST to listOf(
                    "Use Forgot Password with your exact username, email, or phone number.",
                    "Locate any saved 8-digit 2FA backup codes.",
                    "Use the 'Need more help' option inside the official login flow."
                ),
                IssueType.ID_VERIFICATION to listOf(
                    "Capture a crisp, well-lit government ID photo with all four corners visible.",
                    "Ensure name and birthdate match your account details where applicable.",
                    "Never share ID photos with third-party agents or unverified websites."
                ),
                IssueType.APPEAL_REJECTED to listOf(
                    "Archive a screenshot of the rejection decision with its date.",
                    "Review Community Guidelines so your next official inquiry stays accurate.",
                    "Escalate only through official Meta channels if a second review option is available."
                )
            ),
            responseWindowAr = "عادة من 24 ساعة حتى 7 أيام عمل",
            responseWindowEn = "Typically 24 hours to 7 business days"
        ),
        PlatformModule(
            id = "facebook",
            name = "Facebook",
            nameAr = "فيسبوك",
            badgeCode = "FB",
            accent = FacebookAccent,
            officialDomains = listOf("facebook.com", "fb.com", "meta.com", "m.facebook.com"),
            helpCenterUrl = "https://www.facebook.com/help",
            primaryRecoveryUrl = "https://www.facebook.com/hacked",
            officialLinks = listOf(
                OfficialLink("مركز مساعدة فيسبوك", "Facebook Help Center", "https://www.facebook.com/help"),
                OfficialLink("الإبلاغ عن حساب مخترق", "Report Compromised Account", "https://www.facebook.com/hacked"),
                OfficialLink("العثور على الحساب", "Identify Your Account", "https://www.facebook.com/login/identify")
            ),
            scenarios = mapOf(
                IssueType.DISABLED to listOf(
                    "افتح حسابك من جهاز معتاد لقراءة إشعار التعطيل والمدة المتاحة للاعتراض.",
                    "قدّم طلب مراجعة رسمي مع بيانات صحيحة فقط دون تعديل مصطنع.",
                    "تحقق من أن الحساب المرتبط بمركز الحسابات (Meta Accounts Center) لم يسبّب تعليقاً متبادلاً."
                ),
                IssueType.HACKED to listOf(
                    "افتح facebook.com/hacked من متصفح أو جهاز سبق استخدامه.",
                    "اختر «حسابي مخترق» واتبع خطوات تأمين البريد وإزالة الجلسات الغريبة.",
                    "غيّر كلمة مرور البريد الإلكتروني الأساسي قبل إعادة تعيين كلمة مرور فيسبوك."
                ),
                IssueType.LOGIN_LOST to listOf(
                    "استخدم صفحة facebook.com/login/identify للبحث عن الحساب.",
                    "جرّب جهازاً وشبكة إنترنت معتادة لتسهيل التحقق من الهوية.",
                    "استعد رمز المصادقة عبر تطبيق المصادقة أو المفاتيح الاحتياطية."
                ),
                IssueType.ID_VERIFICATION to listOf(
                    "أرسل وثيقة رسمية سارية عبر البوابة الرسمية فقط.",
                    "اطمس المعلومات غير المطلوبة (مثل الرقم الوطني) مع إبقاء الاسم والصورة وتاريخ الميلاد واضحة."
                ),
                IssueType.APPEAL_REJECTED to listOf(
                    "وثّق رقم الحالة أو تاريخ آخر مراجعة.",
                    "تأكد من أن البريد الإلكتروني لم تُرسل إليه رسالة طلب معلومات إضافية.",
                    "تجنب إرسال نماذج متكررة في نفس اليوم لتفادي تباطؤ المراجعة."
                )
            ),
            scenariosEn = mapOf(
                IssueType.DISABLED to listOf(
                    "Sign in on a familiar device to read the suspension notice and appeal deadline.",
                    "Submit an official review request with accurate, verifiable details.",
                    "Check whether another linked Meta Accounts Center profile triggered the action."
                ),
                IssueType.HACKED to listOf(
                    "Open facebook.com/hacked from a previously trusted device.",
                    "Follow the guided flow to secure email and remove unknown sessions.",
                    "Change your primary email password before resetting Facebook credentials."
                ),
                IssueType.LOGIN_LOST to listOf(
                    "Search your account via facebook.com/login/identify.",
                    "Retry from a familiar Wi-Fi network and browser.",
                    "Use saved backup codes or secondary recovery emails."
                ),
                IssueType.ID_VERIFICATION to listOf(
                    "Upload a valid government ID only through Facebook's official prompt.",
                    "Mask sensitive numbers unrelated to name, photo, and date of birth if allowed."
                ),
                IssueType.APPEAL_REJECTED to listOf(
                    "Record your case ID and rejection timestamp.",
                    "Verify spam/junk folders for follow-up Meta notices.",
                    "Avoid flooding duplicate forms on the same day."
                )
            ),
            responseWindowAr = "عادة من 2 إلى 14 يوم عمل",
            responseWindowEn = "Typically 2 to 14 business days"
        ),
        PlatformModule(
            id = "tiktok",
            name = "TikTok",
            nameAr = "تيك توك",
            badgeCode = "TT",
            accent = TikTokAccent,
            officialDomains = listOf("tiktok.com", "support.tiktok.com"),
            helpCenterUrl = "https://support.tiktok.com/",
            primaryRecoveryUrl = "https://www.tiktok.com/legal/report/feedback",
            officialLinks = listOf(
                OfficialLink("مركز دعم تيك توك", "TikTok Support Center", "https://support.tiktok.com/"),
                OfficialLink("نموذج الاعتراض الرسمي", "Official Feedback & Appeal Form", "https://www.tiktok.com/legal/report/feedback")
            ),
            scenarios = mapOf(
                IssueType.DISABLED to listOf(
                    "افتح إشعار الحظر داخل التطبيق واضغط على زر Appeal.",
                    "قدّم شرحاً واضحاً ومختصراً بالعربية أو الإنجليزية دون مبالغة.",
                    "يمكنك أيضاً استخدام نموذج tiktok.com/legal/report/feedback وإرفاق لقطة شاشة."
                ),
                IssueType.HACKED to listOf(
                    "افتح تطبيق تيك توك وانتقل إلى الإبلاغ عن مشكلة ثم استرداد الحساب.",
                    "جهّز تاريخ إنشاء الحساب التقريبي ونوع الهاتف المستخدم والموقع المعتاد.",
                    "أبلغ عبر النموذج الرسمي مع ذكر البريد والهاتف الأصليين."
                ),
                IssueType.LOGIN_LOST to listOf(
                    "تحقق من طريقة التسجيل الأصلية (Google، Apple، هاتف أو بريد).",
                    "تأكد من وصول رمز التحقق دون استخدام VPN."
                ),
                IssueType.ID_VERIFICATION to listOf(
                    "تُستخدم إثباتات العمر عادة في حالات تقييد السن عبر البطاقة الرسمية داخل التطبيق فقط."
                ),
                IssueType.APPEAL_REJECTED to listOf(
                    "احتفظ بلقطة لسبب الرفض وتأكد مما إذا كان مسموحاً بإرسال طلب توضيح عبر نموذج الدعم."
                )
            ),
            scenariosEn = mapOf(
                IssueType.DISABLED to listOf(
                    "Open the ban banner inside TikTok and tap Appeal.",
                    "Write a calm, factual explanation citing no policy violation.",
                    "Optionally submit supporting screenshots via tiktok.com/legal/report/feedback."
                ),
                IssueType.HACKED to listOf(
                    "Use 'Report a problem' > Account Recovery inside TikTok.",
                    "Prepare approximate signup date, phone model, and original linked email/phone.",
                    "Submit via the official feedback portal."
                ),
                IssueType.LOGIN_LOST to listOf(
                    "Confirm the original sign-in method (Google, Apple, phone, or email).",
                    "Disable VPNs when requesting SMS verification codes."
                ),
                IssueType.ID_VERIFICATION to listOf(
                    "For age-related locks, complete ID confirmation strictly within TikTok's official screen."
                ),
                IssueType.APPEAL_REJECTED to listOf(
                    "Document the rejection notice and only submit new evidence via the official support portal."
                )
            ),
            responseWindowAr = "عادة من 24 إلى 72 ساعة",
            responseWindowEn = "Typically 24 to 72 hours"
        ),
        PlatformModule(
            id = "snapchat",
            name = "Snapchat",
            nameAr = "سناب شات",
            badgeCode = "SC",
            accent = SnapchatAccent,
            officialDomains = listOf("snapchat.com", "help.snapchat.com", "accounts.snapchat.com"),
            helpCenterUrl = "https://help.snapchat.com/",
            primaryRecoveryUrl = "https://accounts.snapchat.com/accounts/password_reset_request",
            officialLinks = listOf(
                OfficialLink("مركز مساعدة سناب شات", "Snapchat Support", "https://help.snapchat.com/"),
                OfficialLink("إعادة تعيين كلمة المرور", "Password Reset Portal", "https://accounts.snapchat.com/accounts/password_reset_request")
            ),
            scenarios = mapOf(
                IssueType.DISABLED to listOf(
                    "تحقق من نوع القفل: مؤقت (Temporary) أو دائم (Permanent) أو قفل جهاز.",
                    "إذا كان القفل بسبب تطبيق غير رسمي، احذفه تماماً وانتظر المدة المحددة.",
                    "في القفل الدائم، اضغط زر Appeal داخل شاشة الحظر إن ظهر لك."
                ),
                IssueType.HACKED to listOf(
                    "تواصل فوراً عبر help.snapchat.com واختر My Account is Compromised.",
                    "أعد تعيين كلمة المرور من accounts.snapchat.com إذا بقي البريد متاحاً."
                ),
                IssueType.LOGIN_LOST to listOf(
                    "استخدم البريد أو رقم الهاتف لإعادة التعيين عبر البوابة الرسمية.",
                    "أدخل رمز الاسترداد (Recovery Code) لتجاوز المصادقة الثنائية المفقودة."
                ),
                IssueType.ID_VERIFICATION to listOf(
                    "لا يطلب سناب شات إرسال صور هويتك عبر أطراف ثالثة؛ تحقق دائماً من نطاق help.snapchat.com."
                ),
                IssueType.APPEAL_REJECTED to listOf(
                    "في حال رفض الاستئناف نهائياً، احترم قرار المنصة واحفظ بياناتك المتاحة عبر Download My Data إن سمح النظام."
                )
            ),
            scenariosEn = mapOf(
                IssueType.DISABLED to listOf(
                    "Identify whether the lock is temporary, permanent, or device-level (SS06).",
                    "Remove any unofficial tweaks/apps before attempting re-login.",
                    "Use the in-app Appeal button when available for permanent locks."
                ),
                IssueType.HACKED to listOf(
                    "Submit a report at help.snapchat.com under 'My Account is Compromised'.",
                    "Reset your password immediately if your original email is still accessible."
                ),
                IssueType.LOGIN_LOST to listOf(
                    "Reset access via accounts.snapchat.com using verified email or phone.",
                    "Use your saved Recovery Code if 2FA device is lost."
                ),
                IssueType.ID_VERIFICATION to listOf(
                    "Never send ID photos to third parties; trust only help.snapchat.com."
                ),
                IssueType.APPEAL_REJECTED to listOf(
                    "If a final appeal is denied, check whether Download My Data is available for personal backups."
                )
            ),
            responseWindowAr = "عادة من 24 ساعة حتى 5 أيام",
            responseWindowEn = "Typically 24 hours to 5 days"
        ),
        PlatformModule(
            id = "whatsapp",
            name = "WhatsApp",
            nameAr = "واتساب",
            badgeCode = "WA",
            accent = WhatsAppAccent,
            officialDomains = listOf("whatsapp.com", "faq.whatsapp.com"),
            helpCenterUrl = "https://faq.whatsapp.com/",
            primaryRecoveryUrl = "https://www.whatsapp.com/contact/",
            officialLinks = listOf(
                OfficialLink("الأسئلة الشائعة الرسمية", "WhatsApp Help Center", "https://faq.whatsapp.com/"),
                OfficialLink("نموذج التواصل الرسمي", "Contact WhatsApp Support", "https://www.whatsapp.com/contact/")
            ),
            scenarios = mapOf(
                IssueType.DISABLED to listOf(
                    "اضغط «طلب مراجعة» (Request a review) داخل التطبيق الرسمي مباشرة.",
                    "احذف أي نسخ معدّلة غير رسمية واستخدم النسخة الرسمية من المتجر.",
                    "أدخل رقمك بالصيغة الدولية الكاملة عند مراسلة support من صفحة التواصل."
                ),
                IssueType.HACKED to listOf(
                    "أعد تسجيل رقمك في التطبيق الرسمي فوراً لإخراج المخترق.",
                    "أدخل رمز التحقق المكوّن من 6 أرقام ولا تشاركه مع أي شخص إطلاقاً.",
                    "إذا فعّل المخترق التحقق بخطوتين (PIN)، فقد تحتاج للانتظار 7 أيام لإعادة تعيينه رسمياً."
                ),
                IssueType.LOGIN_LOST to listOf(
                    "تحقق من استقبال رسائل SMS أو الاتصال الصوتي وشبكة الهاتف.",
                    "في حال نسيان رمز التحقق بخطوتين، استخدم البريد الاستردادي أو انتظر مهلة الأمان."
                ),
                IssueType.ID_VERIFICATION to listOf(
                    "واتساب يعتمد على ملكية الرقم والـ PIN الرسمي ولا يطلب جواز سفر عبر رسائل الدردشة."
                ),
                IssueType.APPEAL_REJECTED to listOf(
                    "إذا بقي الحظر بعد المراجعة، يمكنك إرسال توضيح وحيد عبر whatsapp.com/contact بالصيغة الدولية."
                )
            ),
            scenariosEn = mapOf(
                IssueType.DISABLED to listOf(
                    "Tap 'Request a review' inside the official WhatsApp application.",
                    "Remove all unofficial modified clients and reinstall the official app.",
                    "Provide your full international phone number if using whatsapp.com/contact."
                ),
                IssueType.HACKED to listOf(
                    "Re-register your phone number immediately in the official WhatsApp app.",
                    "Never share your 6-digit SMS registration code with anyone.",
                    "If the attacker set a 2-step PIN, wait the official 7-day reset window if no recovery email exists."
                ),
                IssueType.LOGIN_LOST to listOf(
                    "Ensure SMS/voice call delivery works without carrier blocking.",
                    "Use your recovery email to reset a forgotten two-step verification PIN."
                ),
                IssueType.ID_VERIFICATION to listOf(
                    "WhatsApp verifies ownership via phone number/PIN, never via chat requests for ID photos."
                ),
                IssueType.APPEAL_REJECTED to listOf(
                    "Submit one polite factual inquiry via whatsapp.com/contact with full country code."
                )
            ),
            responseWindowAr = "عادة من 24 ساعة حتى 72 ساعة",
            responseWindowEn = "Typically 24 to 72 hours"
        ),
        PlatformModule(
            id = "telegram",
            name = "Telegram",
            nameAr = "تيليغرام",
            badgeCode = "TG",
            accent = TelegramAccent,
            officialDomains = listOf("telegram.org", "t.me"),
            helpCenterUrl = "https://telegram.org/faq",
            primaryRecoveryUrl = "https://telegram.org/support",
            officialLinks = listOf(
                OfficialLink("دعم تيليغرام الرسمي", "Telegram Support", "https://telegram.org/support"),
                OfficialLink("الأسئلة الشائعة", "Telegram FAQ", "https://telegram.org/faq")
            ),
            scenarios = mapOf(
                IssueType.DISABLED to listOf(
                    "إذا ظهر تقييد مراسلات، تحقق عبر بوت @SpamBot الرسمي فقط.",
                    "لتعطيل رقم الهاتف بالكامل، راسل الدعم عبر telegram.org/support باللغة الإنجليزية مع الرقم الدولي."
                ),
                IssueType.HACKED to listOf(
                    "إذا بقي لديك وصول على جهاز آخر، ادخل الإعدادات > الأجهزة وانهِ الجلسات الغريبة فوراً.",
                    "فعّل كلمة مرور التحقق بخطوتين مع بريد استرداد آمن."
                ),
                IssueType.LOGIN_LOST to listOf(
                    "تحقق من وصول رمز الدخول داخل جلسات تيليغرام المفتوحة على أجهزة أخرى أولاً.",
                    "إن نسيت كلمة مرور 2FA بدون بريد استرداد، قد يعرض التطبيق خيار إعادة التعيين بعد فترة أمان."
                ),
                IssueType.ID_VERIFICATION to listOf(
                    "تيليغرام لا يطلب صور هويات عبر البوتات العشوائية؛ تجنب أي بوت يدّعي التوثيق أو الاسترداد."
                ),
                IssueType.APPEAL_REJECTED to listOf(
                    "تابع رد البريد الرسمي وأرسل توضيحاً موجزاً دون تكرار الرسائل."
                )
            ),
            scenariosEn = mapOf(
                IssueType.DISABLED to listOf(
                    "For messaging limits, check only the official @SpamBot inside Telegram.",
                    "For banned phone numbers, contact telegram.org/support with your full international number."
                ),
                IssueType.HACKED to listOf(
                    "From any active trusted session, open Settings > Devices and terminate unknown sessions.",
                    "Enable a Two-Step Verification password with a verified recovery email."
                ),
                IssueType.LOGIN_LOST to listOf(
                    "Check active Telegram sessions on other devices first for the login code.",
                    "If 2FA password and email are lost, follow the official reset waiting period."
                ),
                IssueType.ID_VERIFICATION to listOf(
                    "Ignore any unofficial bot claiming to verify identity or unlock accounts."
                ),
                IssueType.APPEAL_REJECTED to listOf(
                    "Wait for an official reply from support and avoid spammy duplicate emails."
                )
            ),
            responseWindowAr = "عادة من 2 إلى 10 أيام عمل",
            responseWindowEn = "Typically 2 to 10 business days"
        ),
        PlatformModule(
            id = "google",
            name = "Google",
            nameAr = "جوجل",
            badgeCode = "G",
            accent = GoogleAccent,
            officialDomains = listOf("google.com", "accounts.google.com", "support.google.com", "myaccount.google.com"),
            helpCenterUrl = "https://support.google.com/accounts",
            primaryRecoveryUrl = "https://accounts.google.com/signin/recovery",
            officialLinks = listOf(
                OfficialLink("استرداد حساب جوجل", "Google Account Recovery", "https://accounts.google.com/signin/recovery"),
                OfficialLink("مركز مساعدة حسابات جوجل", "Google Account Help", "https://support.google.com/accounts"),
                OfficialLink("فحص الأمان", "Security Checkup", "https://myaccount.google.com/security")
            ),
            scenarios = mapOf(
                IssueType.DISABLED to listOf(
                    "سجّل الدخول إلى accounts.google.com لعرض رسالة التعطيل وخيار Start Appeal.",
                    "قدّم اعتراضاً صادقاً ومختصراً وتأكد من إمكانية الوصول لبريد تواصل بديل."
                ),
                IssueType.HACKED to listOf(
                    "انتقل فوراً إلى accounts.google.com/signin/recovery من جهاز ومتصفح معتادين.",
                    "اتصل بنفس شبكة Wi-Fi المنزلية المستخدمة سابقاً لأن جوجل يعتمد على إشارات الجهاز والموقع.",
                    "راجع الأجهزة المتصلة وأذونات التطبيقات بمجرد الدخول."
                ),
                IssueType.LOGIN_LOST to listOf(
                    "أجب عن جميع الأسئلة بأكبر قدر من الدقة دون تخطّي غير ضروري.",
                    "استخدم رموز النسخ الاحتياطي المكونة من 8 أرقام إن كانت محفوظة لديك."
                ),
                IssueType.ID_VERIFICATION to listOf(
                    "يتم التحقق عبر الهاتف، مفاتيح المرور (Passkeys)، البريد الاستردادي، أو الأجهزة الموثوقة."
                ),
                IssueType.APPEAL_REJECTED to listOf(
                    "راجع إمكانية تنزيل بياناتك عبر Google Takeout إذا أتاحتها شاشة التعطيل، واقرأ سبب الرفض الرسمي."
                )
            ),
            scenariosEn = mapOf(
                IssueType.DISABLED to listOf(
                    "Sign in at accounts.google.com to view the suspension reason and 'Start Appeal'.",
                    "Submit a factual appeal and provide an accessible contact email."
                ),
                IssueType.HACKED to listOf(
                    "Use accounts.google.com/signin/recovery from a familiar device and browser.",
                    "Connect via a known Wi-Fi network to strengthen ownership signals.",
                    "Run Security Checkup immediately after regaining access."
                ),
                IssueType.LOGIN_LOST to listOf(
                    "Answer every prompt as accurately as possible without unnecessary skips.",
                    "Use saved 8-digit backup codes if available."
                ),
                IssueType.ID_VERIFICATION to listOf(
                    "Google verifies via trusted devices, Passkeys, recovery phone, and recovery email."
                ),
                IssueType.APPEAL_REJECTED to listOf(
                    "Check whether Google Takeout data download is offered on the suspension screen."
                )
            ),
            responseWindowAr = "عادة من 24 ساعة حتى 5 أيام عمل",
            responseWindowEn = "Typically 24 hours to 5 business days"
        )
    )

    fun byId(id: String): PlatformModule = all.firstOrNull { it.id == id } ?: all.first()
}
