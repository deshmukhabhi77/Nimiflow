package com.lagradost.cloudstream3.utils

/** Pure policy: no engine threads, persistent data or player settings are changed here. */
internal enum class NimiPerformanceMode {
    ECO, BALANCED, TURBO;

    companion object {
        fun fromStored(value: String?): NimiPerformanceMode =
            entries.firstOrNull { it.name == value } ?: BALANCED
    }
}

internal data class NimiPerformancePolicy(
    val mode: NimiPerformanceMode,
    val memoryCacheFraction: Double,
    val strongImageReferences: Boolean,
    val imageCrossfadeMs: Int,
    val searchConcurrency: Int,
    val suggestionsDebounceMs: Long,
)

internal object NimiEnginePolicy {
    fun resolve(
        requested: NimiPerformanceMode,
        lowRam: Boolean,
        batterySaver: Boolean,
    ): NimiPerformancePolicy {
        val effective = if (batterySaver) NimiPerformanceMode.ECO else requested
        val profile = when (effective) {
            NimiPerformanceMode.ECO -> NimiPerformancePolicy(effective, 0.05, false, 0, 2, 450)
            NimiPerformanceMode.BALANCED -> NimiPerformancePolicy(effective, 0.10, true, 120, 4, 300)
            NimiPerformanceMode.TURBO -> NimiPerformancePolicy(effective, 0.14, true, 80, 6, 250)
        }
        // Do not increase pressure on constrained devices, even when Turbo is selected.
        return if (lowRam) profile.copy(
            memoryCacheFraction = minOf(profile.memoryCacheFraction, 0.06),
            strongImageReferences = false,
            imageCrossfadeMs = 0,
            searchConcurrency = minOf(profile.searchConcurrency, 2),
        ) else profile
    }
}
