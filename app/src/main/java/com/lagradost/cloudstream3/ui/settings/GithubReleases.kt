package com.lagradost.cloudstream3.ui.settings

import com.fasterxml.jackson.annotation.JsonProperty
import com.lagradost.cloudstream3.app
import com.lagradost.cloudstream3.BuildConfig
import com.lagradost.cloudstream3.utils.NimiflowUpdateSecurity
import com.lagradost.cloudstream4.viewmodels.NoUpdateAvailableException
import com.lagradost.cloudstream4.viewmodels.GithubFile
import com.lagradost.cloudstream4.viewmodels.GithubRepository
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

object GithubReleases : GithubRepository {
    @Serializable
    private data class GithubAsset(
        @JsonProperty("name") @SerialName("name") val name: String,
        @JsonProperty("size") @SerialName("size") val size: Int, // Size in bytes
        @JsonProperty("browser_download_url") @SerialName("browser_download_url") val browserDownloadUrl: String,
        @JsonProperty("content_type") @SerialName("content_type") val contentType: String, // application/vnd.android.package-archive
        @JsonProperty("digest") @SerialName("digest") val digest: String? = null, // sha256:..., may be null
    )

    @Serializable
    private data class GithubRelease(
        @JsonProperty("tag_name") @SerialName("tag_name") val tagName: String, // Version code
        @JsonProperty("body") @SerialName("body") val body: String? = null, // Description
        @JsonProperty("assets") @SerialName("assets") val assets: List<GithubAsset>,
        @JsonProperty("target_commitish") @SerialName("target_commitish") val targetCommitish: String, // Branch
        @JsonProperty("prerelease") @SerialName("prerelease") val prerelease: Boolean,
        @JsonProperty("draft") @SerialName("draft") val draft: Boolean = false,
        @JsonProperty("node_id") @SerialName("node_id") val nodeId: String,
        @JsonProperty("created_at") @SerialName("created_at") val createdAt: String, // YYYY-MM-DDTHH:MM:SSZ
    )

    @Serializable
    private data class GithubObject(
        @JsonProperty("sha") @SerialName("sha") val sha: String, // SHA-256 hash
        //@JsonProperty("type") @SerialName("type") val type: String,
        ///@JsonProperty("url") @SerialName("url") val url: String,
    )

    @Serializable
    private data class GithubTag(
        //@JsonProperty("node_id") @SerialName("node_id") val nodeId: String,
        @JsonProperty("object") @SerialName("object") val githubObject: GithubObject,
    )

    const val APK_USERNAME = "deshmukhabhi77"
    const val APK_REPOSITORY = "Nimiflow"
    const val APK_PRERELEASE = "pre-release"
    const val APK_CONTENT_TYPE = "application/vnd.android.package-archive"

    private val defaultHeaders = mapOf("Accept" to "application/vnd.github.v3+json")

    @Throws
    override suspend fun getSha(
        userName: String,
        repository: String,
        tag: String,
    ): String {
        throw NoUpdateAvailableException()
    }

    @Throws
    override suspend fun getRelease(
        userName: String,
        repository: String,
        prerelease: Boolean,
        prereleaseTag: String,
        contentType: String,
    ): GithubFile {
        if (BuildConfig.DEBUG || prerelease || userName != APK_USERNAME || repository != APK_REPOSITORY)
            throw NoUpdateAvailableException()
        val releases = app.get(
            url = NimiflowUpdateSecurity.RELEASES_API,
            headers = defaultHeaders
        ).parsed<List<GithubRelease>>()
        val found = releases.asSequence()
            .filter { !it.prerelease && !it.draft }
            .mapNotNull { release ->
                val code = NimiflowUpdateSecurity.tagVersion(release.tagName) ?: return@mapNotNull null
                if (code <= BuildConfig.VERSION_CODE) return@mapNotNull null
                val asset = release.assets.singleOrNull {
                    it.name == NimiflowUpdateSecurity.assetName(code) &&
                        NimiflowUpdateSecurity.releaseVersion(it.browserDownloadUrl) == code &&
                        it.size in 1..NimiflowUpdateSecurity.MAX_APK_BYTES &&
                        (it.contentType == APK_CONTENT_TYPE || it.contentType == "application/octet-stream")
                } ?: return@mapNotNull null
                Triple(code, release, asset)
            }.maxByOrNull { it.first } ?: throw NoUpdateAvailableException()
        return GithubFile(
            digest = found.third.digest,
            downloadUrl = found.third.browserDownloadUrl,
            displayName = "Nimiflow " + found.first,
            changeLog = found.second.body.orEmpty(),
            tagName = found.second.tagName,
            nodeId = found.second.nodeId
        )
    }
}
