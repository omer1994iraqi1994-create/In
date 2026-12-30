package com.example.data.model

enum class SituationStatus(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val shortAr: String,
    val shortEn: String,
    val descAr: String,
    val descEn: String
) {
    REVIEW_WITH_TIMER(
        id = "review_with_timer",
        titleAr = "مراجعة متاحة مع عدّاد",
        titleEn = "Review Open with Timer",
        shortAr = "مراجعة بعدّاد",
        shortEn = "Timer Active",
        descAr = "المنصة سمحت لك بطلب مراجعة أو اعتراض قبل انتهاء مهلة محددة.",
        descEn = "The platform offers a review or appeal window before a deadline."
    ),
    REVIEW_CLOSED(
        id = "review_closed",
        titleAr = "مراجعة مغلقة",
        titleEn = "Review Closed",
        shortAr = "مراجعة مغلقة",
        shortEn = "Closed",
        descAr = "تم رفض الاعتراض أو انتهت المهلة الرسمية لإعادة المراجعة.",
        descEn = "The appeal was rejected or the official review window has expired."
    ),
    HACKED(
        id = "hacked",
        titleAr = "حساب مخترق",
        titleEn = "Account Hacked",
        shortAr = "اختراق",
        shortEn = "Hacked",
        descAr = "تم الدخول لحسابك أو تغيير البريد أو الرقم بدون إذنك.",
        descEn = "Unauthorized access or contact info change happened on your account."
    ),
    UNKNOWN(
        id = "unknown",
        titleAr = "غير معروف",
        titleEn = "Not Sure Yet",
        shortAr = "تشخيص سريع",
        shortEn = "Diagnose",
        descAr = "لا تعرف بالضبط شنو صار؟ جاوب على 3 أسئلة بسيطة لتحديد وضعك.",
        descEn = "Not sure what happened? Answer 3 quick questions to narrow it down."
    );

    fun title(isArabic: Boolean): String = if (isArabic) titleAr else titleEn
    fun shortLabel(isArabic: Boolean): String = if (isArabic) shortAr else shortEn
    fun desc(isArabic: Boolean): String = if (isArabic) descAr else descEn

    fun toSuggestedIssue(): IssueType = when (this) {
        REVIEW_WITH_TIMER -> IssueType.DISABLED
        REVIEW_CLOSED -> IssueType.APPEAL_REJECTED
        HACKED -> IssueType.HACKED
        UNKNOWN -> IssueType.DISABLED
    }

    companion object {
        fun fromId(id: String): SituationStatus? = entries.firstOrNull { it.id == id }
    }
}

data class CountdownSnapshot(
    val isExpired: Boolean,
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val totalMillisLeft: Long
)

object SituationTriageEngine {

    private const val MINUTE_MS = 60_000L
    private const val HOUR_MS = 60L * MINUTE_MS
    private const val DAY_MS = 24L * HOUR_MS

    fun computeCountdown(deadlineMillis: Long, nowMillis: Long = System.currentTimeMillis()): CountdownSnapshot {
        if (deadlineMillis <= 0L) {
            return CountdownSnapshot(isExpired = true, days = 0, hours = 0, minutes = 0, totalMillisLeft = 0L)
        }
        val diff = deadlineMillis - nowMillis
        if (diff <= 0L) {
            return CountdownSnapshot(isExpired = true, days = 0, hours = 0, minutes = 0, totalMillisLeft = 0L)
        }
        val days = diff / DAY_MS
        val hours = (diff % DAY_MS) / HOUR_MS
        val minutes = (diff % HOUR_MS) / MINUTE_MS
        return CountdownSnapshot(
            isExpired = false,
            days = days,
            hours = hours,
            minutes = minutes,
            totalMillisLeft = diff
        )
    }

    fun diagnose(
        emailOrPhoneChanged: Boolean?,
        seesErrorOrTimer: Boolean?,
        hasEmailAccess: Boolean?
    ): SituationStatus {
        return when {
            emailOrPhoneChanged == true -> SituationStatus.HACKED
            seesErrorOrTimer == true && hasEmailAccess == false -> SituationStatus.HACKED
            seesErrorOrTimer == true -> SituationStatus.REVIEW_WITH_TIMER
            emailOrPhoneChanged == false && seesErrorOrTimer == false -> SituationStatus.REVIEW_CLOSED
            else -> SituationStatus.UNKNOWN
        }
    }

    fun honestGuidance(status: SituationStatus, isArabic: Boolean): List<String> = when (status) {
        SituationStatus.REVIEW_WITH_TIMER -> if (isArabic) listOf(
            "أرسل اعتراضاً واحداً فقط بصياغة رسمية صادقة ومختصرة قبل انتهاء العدّاد.",
            "احتفظ بلقطات شاشة لرسالة التعطيل والعدّاد وتاريخ الإرسال.",
            "تجنّب تكرار الطلبات يومياً لأن ذلك قد يبطئ المراجعة الرسمية.",
            "لا ترسل كلمة مرورك أو رمز التحقق لأي شخص أو نموذج غير رسمي."
        ) else listOf(
            "Submit a single concise, truthful appeal before the countdown expires.",
            "Save screenshots of the notice, countdown timer, and submission timestamp.",
            "Avoid spamming duplicate appeals as it can delay official review.",
            "Never share your password or verification codes with any third party."
        )

        SituationStatus.REVIEW_CLOSED -> if (isArabic) listOf(
            "بكل صراحة: إذا أغلقت المنصة المراجعة نهائياً، فقد يكون الطريق الرسمي مسدوداً حالياً ولا يمكن لأي تطبيق أو شخص ضمان فتح الحساب.",
            "احذر بشدة من نصابي الاسترداد الذين يطلبون مالاً أو رموز تحقق بحجة امتلاك «علاقات داخلية».",
            "تحقق من البوابة الرسمية إن كان ما يزال خيار تنزيل نسخة بياناتك متاحاً.",
            "احتفظ بكل الأدلة والرسائل محلياً تحسّباً لأي فتح مستقبلي لمسار تظلّم رسمي."
        ) else listOf(
            "Honestly: when the platform closes review permanently, the official path may be exhausted and no app or person can guarantee recovery.",
            "Watch out for recovery scammers demanding money or codes claiming 'insider access'.",
            "Check the official portal to see if downloading your account data is still offered.",
            "Keep your records locally in case an eligible official review channel reopens later."
        )

        SituationStatus.HACKED -> if (isArabic) listOf(
            "أمّن بريدك الإلكتروني المرتبط أولاً: غيّر كلمة مروره وأخرج الأجهزة الغريبة من داخل مزود البريد الرسمي.",
            "استخدم حصرياً رابط «حسابي مخترق» الرسمي الخاص بالمنصة وليس روابط الرسائل الخاصة.",
            "سجّل التاريخ والوقت والتغييرات التي حدثت (البريد/الرقم/المنشورات) واحتفظ بلقطات الشاشة.",
            "تطبيقنا لا يطلب كلمة مرورك أو رموز التحقق أبداً."
        ) else listOf(
            "Secure your linked email account first and sign out unknown devices from your official provider.",
            "Use only the platform's verified 'My Account Was Hacked' official flow — never DM links.",
            "Record the exact date, time, and unauthorized changes with screenshots.",
            "This app never asks for your platform password or verification codes."
        )

        SituationStatus.UNKNOWN -> if (isArabic) listOf(
            "أجب على الأسئلة الثلاثة أعلاه لتحديد أقرب حالة رسمية لحسابك.",
            "يمكنك أيضاً فحص لقطة شاشة الخطأ في مختبر الرؤية لقراءة تفاصيلها.",
            "لا تُدخل بيانات دخولك في أي رابط خارجي قبل فحصه."
        ) else listOf(
            "Answer the 3 quick questions above to pinpoint your situation.",
            "You can also scan the error screenshot in Vision Lab to extract details.",
            "Never enter login credentials into an external link before verifying it."
        )
    }

    fun formatCountdownLabel(snapshot: CountdownSnapshot, isArabic: Boolean): String {
        return if (snapshot.isExpired) {
            if (isArabic) "انتهت المهلة المسجّلة" else "Recorded deadline passed"
        } else {
            if (isArabic) {
                "${snapshot.days} يوم • ${snapshot.hours} ساعة • ${snapshot.minutes} دقيقة"
            } else {
                "${snapshot.days}d • ${snapshot.hours}h • ${snapshot.minutes}m left"
            }
        }
    }
}
