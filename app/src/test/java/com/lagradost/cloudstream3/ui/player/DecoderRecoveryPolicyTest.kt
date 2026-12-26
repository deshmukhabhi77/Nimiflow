package com.lagradost.cloudstream3.ui.player

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DecoderRecoveryPolicyTest {
    @Test
    fun firstClearVideoDecoderFailureMayRecover() {
        assertTrue(DecoderRecoveryPolicy.shouldRetry(true, true, false, true, false))
    }

    @Test
    fun secondFailureMustNotLoop() {
        assertFalse(DecoderRecoveryPolicy.shouldRetry(true, true, false, true, true))
    }

    @Test
    fun hardwareOnlyPreferenceIsRespected() {
        assertFalse(DecoderRecoveryPolicy.shouldRetry(true, true, false, false, false))
    }

    @Test
    fun protectedPlaybackDoesNotUseSoftwareFirstRecovery() {
        assertFalse(DecoderRecoveryPolicy.shouldRetry(true, true, true, true, false))
    }

    @Test
    fun audioAndNetworkErrorsDoNotTriggerVideoRecovery() {
        assertFalse(DecoderRecoveryPolicy.shouldRetry(true, false, false, true, false))
        assertFalse(DecoderRecoveryPolicy.shouldRetry(false, true, false, true, false))
    }
}
