package com.lagradost.cloudstream3.utils

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import com.lagradost.cloudstream3.BuildConfig
import com.lagradost.cloudstream3.app
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.File
import java.security.MessageDigest

/** Only official, versioned Nimiflow assets signed by the installed release key may be installed. */
internal object NimiflowUpdateSecurity {
    private const val REPO = "https://github.com/deshmukhabhi77/Nimiflow"
    const val RELEASES_API = "https://api.github.com/repos/deshmukhabhi77/Nimiflow/releases?per_page=100"
    const val MAX_APK_BYTES = 256 * 1024 * 1024
    private const val RELEASE_PACKAGE = "com.dhiyugata.nimiflow"
    private val tagPattern = Regex("nimiflow-v([1-9][0-9]{0,9})")
    private val urlPattern = Regex(Regex.escape(REPO) + "/releases/download/nimiflow-v([1-9][0-9]{0,9})/Nimiflow-v([1-9][0-9]{0,9})\\.apk")

    fun tagVersion(tag: String): Int? = tagPattern.matchEntire(tag)?.groupValues?.get(1)?.toIntOrNull()
    fun assetName(code: Int): String = "Nimiflow-v" + code + ".apk"

    fun releaseVersion(url: String): Int? {
        val match = urlPattern.matchEntire(url) ?: return null
        val code = match.groupValues[1].toIntOrNull() ?: return null
        return code.takeIf { match.groupValues[1] == match.groupValues[2] }
    }

    @Suppress("DEPRECATION")
    private fun version(info: PackageInfo): Long =
        if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else info.versionCode.toLong()

    @Suppress("DEPRECATION")
    private fun fingerprints(info: PackageInfo): Set<List<Byte>> {
        val signatures = if (Build.VERSION.SDK_INT >= 28) {
            info.signingInfo?.apkContentsSigners
        } else info.signatures
        return signatures?.map {
            MessageDigest.getInstance("SHA-256").digest(it.toByteArray()).toList()
        }?.toSet().orEmpty()
    }

    @Suppress("DEPRECATION")
    private fun verifyArchive(context: Context, file: File, expectedCode: Int) {
        check(!BuildConfig.DEBUG && context.packageName == RELEASE_PACKAGE)
        val flags = if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES
            else PackageManager.GET_SIGNATURES
        val pm = context.packageManager
        val installed = pm.getPackageInfo(context.packageName, flags)
        val incoming = pm.getPackageArchiveInfo(file.absolutePath, flags)
            ?: error("Invalid APK archive")
        check(incoming.packageName == RELEASE_PACKAGE)
        check(version(incoming) == expectedCode.toLong() && version(incoming) > version(installed))
        val currentSigners = fingerprints(installed)
        check(currentSigners.size == 1 && fingerprints(incoming) == currentSigners)
    }

    suspend fun downloadVerified(
        context: Context, url: String, progress: (Long, Long) -> Unit = { _, _ -> }
    ): File {
        check(!BuildConfig.DEBUG && context.packageName == RELEASE_PACKAGE)
        val code = releaseVersion(url) ?: error("Untrusted update asset")
        check(code > BuildConfig.VERSION_CODE)
        // A private cache file allows verification before either installer gets any bytes.
        val file = File.createTempFile("Nimiflow-update-", ".apk", context.cacheDir)
        try {
            app.get(url).body.use { body ->
                val total = body.contentLength()
                check(total == -1L || total in 1L..MAX_APK_BYTES.toLong())
                body.byteStream().use { input ->
                    file.outputStream().use { output ->
                        val buffer = ByteArray(64 * 1024)
                        var count = 0L
                        var lastReported = 0L
                        val coroutine = currentCoroutineContext()
                        while (true) {
                            coroutine.ensureActive()
                            val read = input.read(buffer)
                            if (read < 0) break
                            count += read
                            check(count <= MAX_APK_BYTES)
                            output.write(buffer, 0, read)
                            if (count - lastReported >= 256 * 1024) {
                                progress(count, total)
                                lastReported = count
                            }
                        }
                        progress(count, total)
                        check(count > 0 && (total == -1L || count == total))
                    }
                }
            }
            verifyArchive(context, file, code)
            return file
        } catch (e: Throwable) {
            file.delete()
            throw e
        }
    }
}
