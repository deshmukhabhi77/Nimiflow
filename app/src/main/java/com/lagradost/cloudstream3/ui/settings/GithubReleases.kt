package com.lagradost.cloudstream3.ui.settings

import com.lagradost.cloudstream3.BuildConfig
import com.lagradost.cloudstream3.utils.NimiflowUpdateSecurity
import com.lagradost.cloudstream4.viewmodels.NoUpdateAvailableException
import com.lagradost.cloudstream4.viewmodels.GithubFile
import com.lagradost.cloudstream4.viewmodels.GithubRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

object GithubReleases : GithubRepository {
    @Serializable
    private data class GithubAsset(
        val name: String,
        val size: Int,
        @SerialName("browser_download_url") val browserDownloadUrl: String,
        @SerialName("content_type") val contentType: String,
        val digest: String? = null,
    )

    @Serializable
    private data class GithubRelease(
        @SerialName("tag_name") val tagName: String,
        val name: String? = null,
        val body: String? = null,
        val assets: List<GithubAsset>,
        val prerelease: Boolean,
        val draft: Boolean,
        @SerialName("node_id") val nodeId: String,
    )

    const val APK_USERNAME = "deshmukhabhi77"
    const val APK_REPOSITORY = "Nimiflow"
    const val APK_PRERELEASE = "pre-release"
    const val APK_CONTENT_TYPE = "application/vnd.android.package-archive"
    private val json = Json { ignoreUnknownKeys = true }

    // Independent HTTPS client also works when WorkManager starts a cold process.
    // Never use extension cookies, custom headers or an insecure TLS client here.
    private val client by lazy {
        OkHttpClient.Builder()
            .followRedirects(false)
            .followSslRedirects(false)
            .callTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    internal fun selectRelease(response: String, installedCode: Int): GithubFile {
        val releases = json.decodeFromString<List<GithubRelease>>(response)
        val newer = releases.asSequence()
            .filter { !it.prerelease && !it.draft }
            .mapNotNull { release ->
                val code = NimiflowUpdateSecurity.tagVersion(release.tagName) ?: return@mapNotNull null
                if (code <= installedCode) null else code to release
            }.toList()
        val found = newer.mapNotNull { (code, release) ->
            val asset = release.assets.singleOrNull {
                it.name == NimiflowUpdateSecurity.assetName(code) &&
                    NimiflowUpdateSecurity.releaseVersion(it.browserDownloadUrl) == code &&
                    it.size in 1..NimiflowUpdateSecurity.MAX_APK_BYTES &&
                    (it.contentType == APK_CONTENT_TYPE || it.contentType == "application/octet-stream")
            } ?: return@mapNotNull null
            Triple(code, release, asset)
        }.maxByOrNull { it.first }
        if (found == null) {
            if (newer.isNotEmpty()) throw IOException("A newer Nimiflow release does not have a matching APK yet.")
            throw NoUpdateAvailableException()
        }
        val label = found.second.name?.trim()?.take(100)?.takeIf { it.isNotEmpty() }
        return GithubFile(
            digest = found.third.digest,
            downloadUrl = found.third.browserDownloadUrl,
            displayName = if (label == null) "Nimiflow " + found.first else "$label (build ${found.first})",
            changeLog = found.second.body.orEmpty(),
            tagName = found.second.tagName,
            nodeId = found.second.nodeId,
            sizeBytes = found.third.size.toLong()
        )
    }

    override suspend fun getSha(userName: String, repository: String, tag: String): String {
        throw NoUpdateAvailableException()
    }

    override suspend fun getRelease(
        userName: String,
        repository: String,
        prerelease: Boolean,
        prereleaseTag: String,
        contentType: String,
    ): GithubFile {
        if (BuildConfig.DEBUG || prerelease || userName != APK_USERNAME || repository != APK_REPOSITORY)
            throw NoUpdateAvailableException()
        return withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url(NimiflowUpdateSecurity.RELEASES_API)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "Nimiflow-Updater")
                .header("Cache-Control", "no-cache")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("Nimiflow update check failed (HTTP ${response.code}).")
                selectRelease(response.body?.string() ?: throw IOException("Empty GitHub response"), BuildConfig.VERSION_CODE)
            }
        }
    }
}
