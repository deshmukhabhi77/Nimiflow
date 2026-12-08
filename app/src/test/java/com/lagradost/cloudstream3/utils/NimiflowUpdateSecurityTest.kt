package com.lagradost.cloudstream3.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NimiflowUpdateSecurityTest {
    @Test fun acceptsExactOfficialRelease() {
        assertEquals(73, NimiflowUpdateSecurity.tagVersion("nimiflow-v73"))
        assertEquals("Nimiflow-v73.apk", NimiflowUpdateSecurity.assetName(73))
        assertEquals(73, NimiflowUpdateSecurity.releaseVersion(
            "https://github.com/deshmukhabhi77/Nimiflow/releases/download/nimiflow-v73/Nimiflow-v73.apk"
        ))
    }

    @Test fun rejectsUpstreamAndMismatchedReleaseAssets() {
        listOf(
            "https://github.com/recloudstream/cloudstream/releases/download/v4.9.1/4.9.1.apk",
            "https://github.com/deshmukhabhi77/Nimiflow/releases/download/nimiflow-v73/Nimiflow-v74.apk",
            "https://github.com.evil.example/deshmukhabhi77/Nimiflow/releases/download/nimiflow-v73/Nimiflow-v73.apk",
            "http://github.com/deshmukhabhi77/Nimiflow/releases/download/nimiflow-v73/Nimiflow-v73.apk",
            "https://github.com/deshmukhabhi77/Nimiflow/releases/download/nimiflow-v73/Nimiflow-v73.apk?redirect=1"
        ).forEach { assertNull(it, NimiflowUpdateSecurity.releaseVersion(it)) }
        listOf("v4.9.1", "pre-release", "nimiflow-v0", "nimiflow-v073", "nimiflow-v9999999999")
            .forEach { assertNull(it, NimiflowUpdateSecurity.tagVersion(it)) }
    }
}
