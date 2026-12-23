package com.lagradost.cloudstream3.utils

import org.junit.Assert.*
import org.junit.Test

class NimiEnginePolicyTest {
    @Test fun unknownOrMissingPreferenceDefaultsToBalanced() {
        assertEquals(NimiPerformanceMode.BALANCED, NimiPerformanceMode.fromStored(null))
        assertEquals(NimiPerformanceMode.BALANCED, NimiPerformanceMode.fromStored("unknown"))
        assertEquals(NimiPerformanceMode.ECO, NimiPerformanceMode.fromStored("ECO"))
    }

    @Test fun ecoReducesWorkWithoutZeroingCacheOrDisablingSearch() {
        val eco = NimiEnginePolicy.resolve(NimiPerformanceMode.ECO, false, false)
        val balanced = NimiEnginePolicy.resolve(NimiPerformanceMode.BALANCED, false, false)
        assertTrue(eco.memoryCacheFraction > 0 && eco.memoryCacheFraction < balanced.memoryCacheFraction)
        assertTrue(eco.searchConcurrency > 0 && eco.searchConcurrency < balanced.searchConcurrency)
        assertTrue(eco.suggestionsDebounceMs > balanced.suggestionsDebounceMs)
        assertFalse(eco.strongImageReferences)
        assertEquals(0, eco.imageCrossfadeMs)
    }

    @Test fun turboRemainsWithinExplicitBounds() {
        val turbo = NimiEnginePolicy.resolve(NimiPerformanceMode.TURBO, false, false)
        assertEquals(0.14, turbo.memoryCacheFraction, 0.0001)
        assertEquals(6, turbo.searchConcurrency)
    }

    @Test fun allProfilesRespectLowRamLimits() {
        NimiPerformanceMode.entries.forEach { mode ->
            val policy = NimiEnginePolicy.resolve(mode, true, false)
            assertTrue(policy.memoryCacheFraction <= 0.06)
            assertTrue(policy.searchConcurrency <= 2)
            assertFalse(policy.strongImageReferences)
            assertEquals(0, policy.imageCrossfadeMs)
        }
    }

    @Test fun batterySaverOverridesEveryRequestedMode() {
        NimiPerformanceMode.entries.forEach { mode ->
            val policy = NimiEnginePolicy.resolve(mode, false, true)
            assertEquals(NimiPerformanceMode.ECO, policy.mode)
            assertEquals(2, policy.searchConcurrency)
        }
    }
}
