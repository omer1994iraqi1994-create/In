package com.example

import com.example.data.model.SituationStatus
import com.example.data.model.SituationTriageEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SituationTriageTest {

    @Test
    fun countdownCalculatesFutureDaysHoursMinutesCorrectly() {
        val now = 1_000_000_000L
        val twoDaysThreeHoursTenMin = (2L * 86_400_000L) + (3L * 3_600_000L) + (10L * 60_000L)
        val snap = SituationTriageEngine.computeCountdown(deadlineMillis = now + twoDaysThreeHoursTenMin, nowMillis = now)

        assertFalse(snap.isExpired)
        assertEquals(2L, snap.days)
        assertEquals(3L, snap.hours)
        assertEquals(10L, snap.minutes)
    }

    @Test
    fun countdownMarksPastOrZeroDeadlineAsExpired() {
        val now = 1_000_000_000L
        val past = SituationTriageEngine.computeCountdown(deadlineMillis = now - 5_000L, nowMillis = now)
        assertTrue(past.isExpired)
        assertEquals(0L, past.totalMillisLeft)

        val unset = SituationTriageEngine.computeCountdown(deadlineMillis = 0L, nowMillis = now)
        assertTrue(unset.isExpired)
    }

    @Test
    fun diagnoseMapsSignalsDeterministically() {
        assertEquals(
            SituationStatus.HACKED,
            SituationTriageEngine.diagnose(emailOrPhoneChanged = true, seesErrorOrTimer = false, hasEmailAccess = true)
        )
        assertEquals(
            SituationStatus.HACKED,
            SituationTriageEngine.diagnose(emailOrPhoneChanged = false, seesErrorOrTimer = true, hasEmailAccess = false)
        )
        assertEquals(
            SituationStatus.REVIEW_WITH_TIMER,
            SituationTriageEngine.diagnose(emailOrPhoneChanged = false, seesErrorOrTimer = true, hasEmailAccess = true)
        )
        assertEquals(
            SituationStatus.REVIEW_CLOSED,
            SituationTriageEngine.diagnose(emailOrPhoneChanged = false, seesErrorOrTimer = false, hasEmailAccess = true)
        )
        assertEquals(
            SituationStatus.UNKNOWN,
            SituationTriageEngine.diagnose(emailOrPhoneChanged = null, seesErrorOrTimer = null, hasEmailAccess = null)
        )
    }

    @Test
    fun closedReviewGuidanceClearlyStatesNoGuarantee() {
        val ar = SituationTriageEngine.honestGuidance(SituationStatus.REVIEW_CLOSED, isArabic = true).joinToString(" ")
        val en = SituationTriageEngine.honestGuidance(SituationStatus.REVIEW_CLOSED, isArabic = false).joinToString(" ")

        assertTrue(ar.contains("لا يمكن"))
        assertTrue(ar.contains("ضمان"))
        assertTrue(en.lowercase().contains("guarantee"))
    }
}
