package com.lagradost.cloudstream3.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import com.lagradost.cloudstream4.viewmodels.GithubUpdateDialogState
import com.lagradost.cloudstream4.viewmodels.UpdateStage
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.Assert.fail
import com.lagradost.cloudstream3.ui.settings.GithubReleases
import com.lagradost.cloudstream4.viewmodels.NoUpdateAvailableException
import java.io.IOException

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

    private fun release(code: Int, draft: Boolean = false, pre: Boolean = false, assetCode: Int = code): String =
        """{"tag_name":"nimiflow-v$code","name":"Nimiflow release $code","body":"Changes","draft":$draft,"prerelease":$pre,"node_id":"node-$code","assets":[{"name":"Nimiflow-v$assetCode.apk","size":100,"browser_download_url":"https://github.com/deshmukhabhi77/Nimiflow/releases/download/nimiflow-v$code/Nimiflow-v$assetCode.apk","content_type":"application/vnd.android.package-archive"}]}"""

    @Test fun selectsHighestOfficialCompatibleRelease() {
        val file = GithubReleases.selectRelease("[${release(74)},${release(76)},${release(75)},${release(77, pre = true)},${release(78, draft = true)}]", 74)
        assertEquals("nimiflow-v76", file.tagName)
        assertEquals("node-76", file.nodeId)
        assertEquals(76, NimiflowUpdateSecurity.releaseVersion(file.downloadUrl))
    }

    @Test fun reportsNoUpdateOnlyWhenNoNewerPublishedReleaseExists() {
        for (response in listOf("[]", "[${release(74)},${release(75, pre = true)},${release(76, draft = true)}]")) {
            try {
                GithubReleases.selectRelease(response, 74)
                fail("Expected no update")
            } catch (_: NoUpdateAvailableException) { }
        }
    }

    @Test fun rejectsNewerReleaseWithMismatchedApkRatherThanClaimLatest() {
        try {
            GithubReleases.selectRelease("[${release(75, assetCode = 76)}]", 74)
            fail("Expected invalid release error")
        } catch (_: IOException) { }
    }

    private val official = "https://github.com/deshmukhabhi77/Nimiflow/releases/download/nimiflow-v76/Nimiflow-v76.apk"

    @Test fun acceptsOfficialAndGithubReleaseCdnUrls() {
        listOf(
            official,
            "https://release-assets.githubusercontent.com/example?token=example",
            "https://objects.githubusercontent.com/example",
            "https://github-releases.githubusercontent.com/example"
        ).forEach { assertTrue(it, NimiflowUpdateSecurity.isAllowedDownloadUrl(official, it)) }
    }

    @Test fun rejectsUnsafeOrUnexpectedRedirects() {
        listOf(
            "http://release-assets.githubusercontent.com/example",
            "https://release-assets.githubusercontent.com.evil.example/example",
            "https://example.com/file.apk",
            "https://user:pass@release-assets.githubusercontent.com/example",
            "https://release-assets.githubusercontent.com:8443/example",
            "https://github.com/recloudstream/cloudstream/releases/download/v4.9.1/app.apk"
        ).forEach { assertFalse(it, NimiflowUpdateSecurity.isAllowedDownloadUrl(official, it)) }
        assertFalse(NimiflowUpdateSecurity.isAllowedDownloadUrl("https://example.com/app.apk", official))
    }

    @Test fun preservesPublishedApkSize() {
        val result = GithubReleases.selectRelease("[" + release(76) + "]", 75)
        assertEquals(100L, result.sizeBytes)
    }

    @Test fun displaysBoundedProgressAndUnknownLength() {
        assertEquals(0.5f, GithubUpdateDialogState.DownloadProgress(50, 100).fraction!!, 0.001f)
        assertEquals(1.0f, GithubUpdateDialogState.DownloadProgress(120, 100).fraction!!, 0.001f)
        assertEquals(0.0f, GithubUpdateDialogState.DownloadProgress(-1, 100).fraction!!, 0.001f)
        assertNull(GithubUpdateDialogState.DownloadProgress(50, null).fraction)
        assertNull(GithubUpdateDialogState.DownloadProgress(50, 0).fraction)
    }

    @Test fun preservesTransferDetailsInVerificationStage() {
        val transfer = GithubUpdateDialogState.DownloadProgress(100, 100, 50)
        assertEquals(UpdateStage.Downloading, transfer.stage)
        val verifying = transfer.copy(stage = UpdateStage.Verifying)
        assertEquals(100L, verifying.progress)
        assertEquals(50L, verifying.bytesPerSecond!!)
        assertEquals(UpdateStage.Verifying, verifying.stage)
        assertEquals(UpdateStage.OpeningInstaller, verifying.copy(stage = UpdateStage.OpeningInstaller).stage)
    }

    @Test fun selectsBuild78ForAnInstalled77() {
        val file = GithubReleases.selectRelease("[${release(77)},${release(78)}]", 77)
        assertEquals("nimiflow-v78", file.tagName)
        assertEquals(78, NimiflowUpdateSecurity.releaseVersion(file.downloadUrl))
    }
}
