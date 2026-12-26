package com.lagradost.cloudstream3.ui.player

/** One software-first attempt only when the selected decoding mode permits it. */
internal object DecoderRecoveryPolicy {
    fun shouldRetry(
        decoderInitFailure: Boolean,
        video: Boolean,
        protectedContent: Boolean,
        softwareAllowed: Boolean,
        attempted: Boolean,
    ): Boolean = decoderInitFailure && video && !protectedContent && softwareAllowed && !attempted
}
