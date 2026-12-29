package com.example.data.repository

import com.example.data.local.RecoveryCaseEntity
import com.example.data.model.AppealTone
import com.example.data.model.CaseAssessment
import com.example.data.model.GeneratedAppeal
import com.example.data.model.IssueType
import com.example.data.model.PlatformCatalog
import com.example.data.model.ReplyAnalysis
import com.example.data.model.VisionAnalysisResult
import kotlinx.coroutines.delay

/**
 * Offline sample implementation used while Firebase AI Logic is disabled.
 * Every response is clearly labeled as sample output requiring Firebase for live Gemini inference.
 */
class SampleAiRepository : AiRepository {
    override val isLiveGeminiEnabled: Boolean = false

    override suspend fun analyzeScreenshot(
        imageUri: String,
        platformId: String,
        userNote: String,
        isArabic: Boolean
    ): VisionAnalysisResult {
        delay(950)
        val platform = PlatformCatalog.byId(platformId)
        val lowerNote = userNote.lowercase()
        val inferredIssue = when {
            "hack" in lowerNote || "اختراق" in lowerNote || "سرق" in lowerNote || "تهكر" in lowerNote -> IssueType.HACKED
            "reject" in lowerNote || "رفض" in lowerNote || "denied" in lowerNote -> IssueType.APPEAL_REJECTED
            "id" in lowerNote || "هوية" in lowerNote || "selfie" in lowerNote || "بطاقة" in lowerNote -> IssueType.ID_VERIFICATION
            "code" in lowerNote || "login" in lowerNote || "دخول" in lowerNote || "كود" in lowerNote || "2fa" in lowerNote -> IssueType.LOGIN_LOST
            else -> IssueType.DISABLED
        }

        val snippet = if (isArabic) {
            "[تحليل تجريبي] رُصدت لقطة مرتبطة بمنصة ${platform.nameAr} — التصنيف المبدئي: ${inferredIssue.labelAr}." +
                if (userNote.isNotBlank()) " الملاحظة المرفقة: \"$userNote\"" else ""
        } else {
            "[Sample Vision Analysis] Screenshot tagged for ${platform.name} — Estimated category: ${inferredIssue.labelEn}." +
                if (userNote.isNotBlank()) " Attached note: \"$userNote\"" else ""
        }

        val explanation = if (isArabic) {
            "تنبيه: هذا تحليل تجريبي محلي بدون قراءة بصرية حية بالذكاء الاصطناعي. لتفعيل استخراج النصوص الفعلي من لقطات الشاشة وفهم أسباب الرفض تلقائياً، يلزم تفعيل Firebase AI Logic."
        } else {
            "Notice: This is a local sample analysis without live OCR/vision AI. Enable Firebase AI Logic to extract real screenshot text and detect exact rejection causes via Gemini."
        }

        val recommended = platform.stepsFor(inferredIssue, isArabic).firstOrNull()
            ?: if (isArabic) "افتح مركز المساعدة الرسمي للمنصة." else "Open the platform's official help center."

        return VisionAnalysisResult(
            platformId = platform.id,
            issueType = inferredIssue,
            extractedSnippet = snippet,
            explanation = explanation,
            recommendedAction = recommended,
            confidenceNote = if (isArabic) "وضع تجريبي (يتطلب Firebase AI Logic للرؤية الحية)" else "Sample Mode (Requires Firebase AI Logic)",
            isSampleAi = true
        )
    }

    override suspend fun generateAppeal(
        platformId: String,
        handle: String,
        issueType: IssueType,
        languageCode: String,
        tone: AppealTone,
        factualDetails: String,
        truthConfirmed: Boolean
    ): GeneratedAppeal {
        delay(650)
        val platform = PlatformCatalog.byId(platformId)
        val cleanHandle = handle.trim().ifEmpty { "@your_account" }
        val cleanFacts = factualDetails.trim().ifEmpty {
            when (languageCode) {
                "ar" -> "لم أقم بأي مخالفة مقصودة لإرشادات المنصة وأرغب بمراجعة الحالة عبر المسار الرسمي."
                "fr" -> "Je n'ai commis aucune violation intentionnelle des règles et je souhaite un examen officiel."
                "tr" -> "Platform kurallarını kasıtlı olarak ihlal etmedim ve resmi inceleme talep ediyorum."
                "es" -> "No he cometido ninguna infracción intencional y solicito una revisión oficial."
                else -> "I have not intentionally violated platform guidelines and kindly request an official review."
            }
        }

        val subject = when (languageCode) {
            "ar" -> "طلب مراجعة رسمية لحساب ${platform.nameAr} — $cleanHandle"
            "fr" -> "Demande de révision officielle (${platform.name}) — $cleanHandle"
            "tr" -> "${platform.name} Resmi Hesap İnceleme Talebi — $cleanHandle"
            "es" -> "Solicitud oficial de revisión (${platform.name}) — $cleanHandle"
            else -> "Official Account Review Request (${platform.name}) — $cleanHandle"
        }

        val toneLine = when (languageCode) {
            "ar" -> when (tone) {
                AppealTone.FORMAL -> "تحية طيبة فريق دعم ${platform.name} المحترمين،"
                AppealTone.CONCISE -> "مرحباً فريق ${platform.name}،"
                AppealTone.URGENT_SECURITY -> "إشعار أمان عاجل لفريق حماية حسابات ${platform.name}،"
            }
            "fr" -> "Bonjour l'équipe d'assistance ${platform.name},"
            "tr" -> "Sayın ${platform.name} Destek Ekibi,"
            "es" -> "Estimado equipo de soporte de ${platform.name},"
            else -> when (tone) {
                AppealTone.FORMAL -> "Dear ${platform.name} Support & Review Team,"
                AppealTone.CONCISE -> "Hello ${platform.name} Team,"
                AppealTone.URGENT_SECURITY -> "Urgent Account Security Notice — ${platform.name} Support,"
            }
        }

        val body = when (languageCode) {
            "ar" -> """
                [مسودة تجريبية — تتطلب Firebase AI Logic للصياغة الحية بـ Gemini]

                $toneLine

                أتقدم بهذا الطلب الرسمي بخصوص حسابي: $cleanHandle
                نوع المشكلة: ${issueType.labelAr}

                التفاصيل الواقعية:
                $cleanFacts

                أؤكد أن جميع المعلومات المقدمة أعلاه صحيحة وحقيقية، وأنا مستعد لإتمام أي خطوة تحقق رسمية داخل المنصة (دون مشاركة كلمة المرور أو رموز التحقق خارج المسارات الرسمية).

                مع خالص التقدير والاحترام.
            """.trimIndent()

            "fr" -> """
                [Brouillon d'exemple — Firebase AI Logic requis pour Gemini en direct]

                $toneLine

                Je soumets une demande officielle concernant mon compte : $cleanHandle
                Type de problème : ${issueType.labelEn}

                Faits vérifiables :
                $cleanFacts

                Je confirme que ces informations sont exactes et je suis prêt(e) à compléter toute vérification officielle.

                Cordialement.
            """.trimIndent()

            "tr" -> """
                [Örnek taslak — Canlı Gemini için Firebase AI Logic gerekir]

                $toneLine

                Hesabım ($cleanHandle) hakkında resmi inceleme talep ediyorum.
                Sorun türü: ${issueType.labelEn}

                Doğru bilgiler:
                $cleanFacts

                Verdiğim tüm bilgilerin doğru olduğunu onaylıyor ve resmi doğrulama adımlarını tamamlamaya hazırım.

                Saygılarımla.
            """.trimIndent()

            "es" -> """
                [Borrador de ejemplo — Se requiere Firebase AI Logic para Gemini en vivo]

                $toneLine

                Solicito una revisión oficial de mi cuenta: $cleanHandle
                Tipo de problema: ${issueType.labelEn}

                Detalles reales:
                $cleanFacts

                Confirmo que toda la información proporcionada es veraz y estoy disponible para completar la verificación oficial.

                Atentamente.
            """.trimIndent()

            else -> """
                [Sample Draft — Firebase AI Logic required for live Gemini rewriting]

                $toneLine

                I am submitting an official review request for my account: $cleanHandle
                Issue category: ${issueType.labelEn}

                Factual summary:
                $cleanFacts

                I confirm that all statements above are accurate and truthful. I am ready to complete any official in-app identity or ownership verification step.

                Thank you for your time and review.
            """.trimIndent()
        }

        val notes = mutableListOf<String>()
        if (languageCode == "ar") {
            notes.add("تم تجنب أي عبارات عاطفية أو وعود غير واقعية للحفاظ على مهنية الاعتراض.")
            notes.add("لا تُضِف كلمة المرور أو رموز التحقق إلى نص الرسالة إطلاقاً.")
            if (!truthConfirmed) notes.add("يُنصح بتأكيد صحة المعلومات قبل الإرسال الرسمي.")
        } else {
            notes.add("Kept tone objective and factual to improve clarity during human or automated review.")
            notes.add("Never include passwords, OTP codes, or unverified claims inside appeal messages.")
            if (!truthConfirmed) notes.add("Confirm factual accuracy before submitting to the official portal.")
        }

        return GeneratedAppeal(
            subject = subject,
            body = body,
            improvementNotes = notes,
            isSampleAi = true
        )
    }

    override suspend fun analyzeSupportReply(
        platformId: String,
        replyText: String,
        isArabic: Boolean
    ): ReplyAnalysis {
        delay(550)
        val platform = PlatformCatalog.byId(platformId)
        val lower = replyText.lowercase()
        val isRejected = "permanently" in lower || "cannot restore" in lower || "رفض" in lower || "نهائي" in lower || "final decision" in lower
        val needsId = "id" in lower || "selfie" in lower || "verify" in lower || "هوية" in lower || "تحقق" in lower || "صورة" in lower
        val isApproved = "restored" in lower || "reactivated" in lower || "تم استرداد" in lower || "تم تفعيل" in lower

        return when {
            isApproved -> ReplyAnalysis(
                outcomeLabel = if (isArabic) "إيجابي — تم القبول (تحليل تجريبي)" else "Positive — Restored (Sample)",
                summary = if (isArabic) "يشير النص إلى قبول المراجعة أو إعادة تفعيل الحساب." else "The reply indicates account restoration or reactivation.",
                nextAction = if (isArabic) "غيّر كلمة المرور فوراً، فعّل المصادقة الثنائية بتطبيق مصادقة، واحفظ رموز النسخ الاحتياطي." else "Update password immediately, enable authenticator-based 2FA, and save backup codes."
            )
            needsId -> ReplyAnalysis(
                outcomeLabel = if (isArabic) "طلب تحقق إضافي (تحليل تجريبي)" else "Additional Verification Requested (Sample)",
                summary = if (isArabic) "تطلب منصة ${platform.nameAr} إثبات ملكية أو هوية لإكمال المراجعة." else "${platform.name} is requesting ownership or ID verification.",
                nextAction = if (isArabic) "تحقق أولاً أن المرسل رسمي داخل قسم الحماية، ثم ارفع التحقق عبر التطبيق الرسمي فقط." else "Verify the sender domain in Cyber Shield first, then submit inside the official app only."
            )
            isRejected -> ReplyAnalysis(
                outcomeLabel = if (isArabic) "قرار رفض أو تقييد نهائي (تحليل تجريبي)" else "Rejection / Final Decision (Sample)",
                summary = if (isArabic) "يشير النص إلى عدم الموافقة في هذه الجولة من المراجعة." else "The message indicates the appeal was declined in this round.",
                nextAction = if (isArabic) "احتفظ بالرد في سجل الحالة. لا تدفع لأي شخص يدّعي القدرة على فك الحظر، وتحقق من خيار تنزيل بياناتك إن وُجد." else "Archive the reply in your case log. Never pay third parties claiming insider unlocks."
            )
            else -> ReplyAnalysis(
                outcomeLabel = if (isArabic) "قيد المراجعة / يحتاج متابعة (تحليل تجريبي)" else "Under Review / Follow-Up (Sample)",
                summary = if (isArabic) "لا يظهر قرار نهائي واضح في النص المُدخل." else "No clear final decision keywords detected.",
                nextAction = if (isArabic) "انتظر مهلة الاستجابة المعتادة (${platform.responseWindowAr}) وسجّل الرد في تايملاين القضية." else "Wait the typical response window (${platform.responseWindowEn}) and log this update in your case."
            )
        }
    }

    override suspend fun sendChatMessage(
        message: String,
        attachedImageUri: String?,
        linkedCase: RecoveryCaseEntity?,
        isArabic: Boolean
    ): String {
        delay(650)
        val lower = message.lowercase()
        val caseContextLine = if (linkedCase != null) {
            val platform = PlatformCatalog.byId(linkedCase.platformId)
            if (isArabic) "\n📌 السياق المرفق بموافقتك: قضية ${linkedCase.caseCode} (${platform.nameAr} — ${linkedCase.accountHandle})"
            else "\n📌 Consented case context: ${linkedCase.caseCode} (${platform.name} — ${linkedCase.accountHandle})"
        } else ""

        val imageNote = if (attachedImageUri != null) {
            if (isArabic) "\n🖼️ لاحظت إرفاق صورة: في الوضع التجريبي لا أقرأ محتوى الصورة تلقائياً. فعّل Firebase AI Logic لتحليل لقطات الشاشة مباشرة بـ Gemini."
            else "\n🖼️ I see an attached screenshot: live image reading requires Firebase AI Logic."
        } else ""

        val isIraqi = listOf("شلون", "شسوي", "تهكر", "انسرق", "انقفل", "ما يفتح", "دزولي", "خويه", "عيني", "اكدر", "ارجع", "انحظر").any { it in lower }

        val response = when {
            "كلمة السر" in lower || "باسورد" in lower || "otp" in lower || "كود" in lower && "دزولي" in lower -> {
                if (isArabic) {
                    "أهلاً بك! تحذير مهم كلش: لا تشارك رمز التحقق (OTP) ولا كلمة المرور ويا أي شخص، لا هنا ولا بأي موقع خارجي. إذا دزولك رابط، افحصه أولاً بقسم الحماية السيبرانية قبل ما تفتحه."
                } else {
                    "Important safety warning: never share your password or OTP verification code with anyone — not here or on any external site. Scan suspicious links in Cyber Shield before opening them."
                }
            }
            "تهكر" in lower || "انسرق" in lower || "hack" in lower -> {
                if (isArabic) {
                    if (isIraqi) {
                        "هلا بيك خوية، لا تقلق وخلّينا نمشي بالخطوات الرسمية بهدوء:\n1) لا تراسل أي شخص يكولك «أرجع الحساب مقابل فلوس».\n2) افتح بريدك الإلكتروني فوراً وغيّر الباسورد مالته حتى تقفل الباب على المخترق.\n3) فوت لمركز المنصة الرسمي من تبويب «المنصات» (مثل instagram.com/hacked أو facebook.com/hacked).\n4) سوّي حالة جديدة بمركز الحالات حتى نتابع التواريخ والخطوات الناقصة."
                    } else {
                        "إليك المسار الرسمي لحالات الاختراق:\n1) أمّن البريد الإلكتروني الأساسي أولاً وغيّر كلمة مروره.\n2) ادخل لبوابة الاختراق الرسمية للمنصة من تبويب المنصات.\n3) تجنب أي وسطاء يطلبون الدفع أو كلمات المرور.\n4) وثّق التاريخ والخطوات في مركز الحالات."
                    }
                } else {
                    "Official hacked-account triage:\n1) Secure your primary email password first.\n2) Use the official hacked-account portal inside the Platforms tab.\n3) Ignore anyone offering paid insider unlocks.\n4) Log timestamps and replies inside your Cases hub."
                }
            }
            "انقفل" in lower || "انحظر" in lower || "معطل" in lower || "disable" in lower || "suspend" in lower -> {
                if (isArabic) {
                    if (isIraqi) {
                        "عيني، إذا الحساب انقفل أو انحظر:\n1) صوّر شاشة الخطأ وخليها يمك.\n2) شوف إذا اكو زر «اعتراض / Appeal» داخل التطبيق الرسمي.\n3) استخدم «مصنع الاعتراضات» حتى ترتّب رسالة رسمية صادقة ومختصرة.\n4) لا تدز عشرات الطلبات بنفس اليوم حتى ما تتأخر المراجعة."
                    } else {
                        "خطوات التعامل مع تعطيل الحساب:\n1) احتفظ بلقطة شاشة من إشعار التعطيل.\n2) استخدم زر الاعتراض الرسمي داخل التطبيق.\n3) جهّز رسالة مهنية صادقة عبر مصنع الاعتراضات.\n4) التزم بإرسال طلب واحد واضح دون تكرار مفرط."
                    }
                } else {
                    "For disabled/suspended accounts:\n1) Save a screenshot of the exact notice.\n2) Submit the official in-app Appeal button.\n3) Use Appeal Factory to draft a concise, truthful message.\n4) Avoid submitting duplicate forms on the same day."
                }
            }
            "رفض" in lower || "reject" in lower -> {
                if (isArabic) {
                    "إذا وصلك رد رفض، انسخ نص الرد وألصقه في «محلل ردود الدعم» داخل تبويب الأدوات. راح يساعدك تفهم إذا الرد نهائي لو طالبين تحقق هوية إضافي، وتوثّق القضية بملف PDF."
                } else {
                    "Paste the rejection message into the Reply Analyzer inside the Lab tab to categorize whether ID verification is still requested or if the decision is final."
                }
            }
            else -> {
                if (isArabic) {
                    "هلا بيك بـ Infinity AI! أفهم اللهجة العراقية والعربية الفصحى والإنجليزية. خبرني: يا منصة حسابك بيها مشكلة (إنستغرام، فيسبوك، تيك توك، سناب، واتساب، تيليغرام، جوجل)؟ وشنو اللي صار وياك: انحظر، تهكر، لو نسيت الدخول؟"
                } else {
                    "Welcome to Infinity AI! Tell me which platform you need help with (Instagram, Facebook, TikTok, Snapchat, WhatsApp, Telegram, or Google) and whether the issue is disabled, hacked, lost login, or ID verification."
                }
            }
        }

        val sampleBadge = if (isArabic) {
            "\n\n— رد تجريبي (يتطلب تفعيل Firebase AI Logic للرد الحي عبر Gemini)"
        } else {
            "\n\n— Sample AI response (Enable Firebase AI Logic for live Gemini replies)"
        }

        return "$response$caseContextLine$imageNote$sampleBadge"
    }

    override fun assessCase(caseEntity: RecoveryCaseEntity): CaseAssessment {
        val platform = PlatformCatalog.byId(caseEntity.platformId)
        val issue = IssueType.fromId(caseEntity.issueType)

        val availableAr = mutableListOf<String>()
        val availableEn = mutableListOf<String>()
        val missingAr = mutableListOf<String>()
        val missingEn = mutableListOf<String>()

        var score = 15 // base platform + issue identified
        if (caseEntity.accountHandle.isNotBlank()) {
            score += 15
            availableAr.add("معرّف الحساب: ${caseEntity.accountHandle}")
            availableEn.add("Account handle: ${caseEntity.accountHandle}")
        } else {
            missingAr.add("اسم المستخدم أو البريد/الرقم الدقيق")
            missingEn.add("Exact username, email, or phone number")
        }

        if (caseEntity.hasRegisteredEmail) {
            score += 20
            availableAr.add("إمكانية الوصول للبريد المسجّل")
            availableEn.add("Access to registered email")
        } else {
            missingAr.add("استعادة أو تأكيد البريد الإلكتروني الأساسي")
            missingEn.add("Access to the registered email inbox")
        }

        if (caseEntity.hasPhoneAccess) {
            score += 15
            availableAr.add("إمكانية الوصول لرقم الهاتف لاستلام SMS")
            availableEn.add("Phone number access for SMS verification")
        } else {
            missingAr.add("تأكيد رقم الهاتف المرتبط بالحساب")
            missingEn.add("Linked phone number access")
        }

        if (caseEntity.hasGovernmentIdReady) {
            score += 20
            availableAr.add("وثيقة هوية رسمية جاهزة للتحقق الرسمي فقط")
            availableEn.add("Government ID ready for official in-app verification")
        } else if (issue == IssueType.ID_VERIFICATION || issue == IssueType.DISABLED || issue == IssueType.HACKED) {
            missingAr.add("وثيقة هوية سارية مطابقة لبيانات الحساب (عند طلبها رسمياً)")
            missingEn.add("Valid government ID matching account details (if requested officially)")
        } else {
            score += 10
        }

        if (caseEntity.hasTwoFactorBackup) {
            score += 15
            availableAr.add("رموز استرداد المصادقة الثنائية محفوظة")
            availableEn.add("2FA backup/recovery codes available")
        } else {
            missingAr.add("رموز الاسترداد الاحتياطية (Backup Codes)")
            missingEn.add("Saved 2FA backup codes")
        }

        val bounded = score.coerceIn(10, 100)
        val officialStepAr = platform.stepsFor(issue, true).firstOrNull() ?: "افتح مركز المساعدة الرسمي."
        val officialStepEn = platform.stepsFor(issue, false).firstOrNull() ?: "Open the official help center."

        val nextStepAr = when {
            caseEntity.hasRejectionNotice && caseEntity.rejectionText.isBlank() ->
                "أدخل نص رسالة الرفض لتحليلها قبل إرسال طلب جديد."
            missingAr.isNotEmpty() && !caseEntity.hasRegisteredEmail ->
                "الأولوية الأولى: استعد الوصول إلى البريد الإلكتروني المسجل قبل بدء الاعتراض."
            else ->
                "افتح بوابة ${platform.nameAr} الرسمية ونفّذ: $officialStepAr"
        }

        val nextStepEn = when {
            caseEntity.hasRejectionNotice && caseEntity.rejectionText.isBlank() ->
                "Paste the rejection notice to review it before submitting another request."
            missingEn.isNotEmpty() && !caseEntity.hasRegisteredEmail ->
                "Top priority: regain access to the primary registered email first."
            else ->
                "Open ${platform.name}'s official portal and follow: $officialStepEn"
        }

        return CaseAssessment(
            completenessScore = bounded,
            whatHappenedAr = "${platform.nameAr} — ${issue.labelAr}",
            whatHappenedEn = "${platform.name} — ${issue.labelEn}",
            availableInfoAr = availableAr,
            availableInfoEn = availableEn,
            missingInfoAr = missingAr,
            missingInfoEn = missingEn,
            officialActionAr = officialStepAr,
            officialActionEn = officialStepEn,
            nextStepAr = nextStepAr,
            nextStepEn = nextStepEn,
            needsRejectionAnalysis = caseEntity.hasRejectionNotice || issue == IssueType.APPEAL_REJECTED,
            explanationAr = "درجة الجاهزية ($bounded%) تعكس اكتمال المعلومات والمستندات المتوفرة لديك فقط، ولا تمثل ضماناً لنتيجة الاسترداد. القرار النهائي دائماً بيد ${platform.nameAr}.",
            explanationEn = "Readiness score ($bounded%) measures information completeness only — never a guaranteed outcome. Final decisions rest exclusively with ${platform.name}."
        )
    }
}
