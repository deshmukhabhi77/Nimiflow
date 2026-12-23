package com.lagradost.cloudstream3.ui

import com.lagradost.cloudstream3.SearchResponseList
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.net.SocketTimeoutException

/** Process-local search observations only: never retains queries, results or exception messages. */
internal class ExtensionHealthStore {
    enum class Status { RESPONDED, NO_RESULTS, TIMED_OUT, ERROR }
    data class Observation(val status: Status, val checkedAt: Long, val elapsedMs: Long, val sequence: Long)

    private val mutable = MutableStateFlow<Map<String, Observation>>(emptyMap())
    val observations = mutable.asStateFlow()
    private var sequence = 0L

    @Synchronized private fun nextSequence(): Long = ++sequence

    @Synchronized private fun record(key: String, observation: Observation) {
        if ((mutable.value[key]?.sequence ?: -1L) > observation.sequence) return
        val updated = mutable.value.toMutableMap()
        updated.remove(key)
        updated[key] = observation
        while (updated.size > 512) updated.remove(updated.keys.first())
        mutable.value = updated.toMap()
    }

    suspend fun observe(key: String, call: suspend () -> SearchResponseList): SearchResponseList {
        val id = nextSequence()
        val started = System.nanoTime()
        fun save(status: Status) = record(key, Observation(
            status, System.currentTimeMillis(), (System.nanoTime() - started) / 1_000_000, id
        ))
        return try {
            call().also { save(if (it.items.isEmpty()) Status.NO_RESULTS else Status.RESPONDED) }
        } catch (error: TimeoutCancellationException) {
            save(Status.TIMED_OUT)
            throw error
        } catch (error: CancellationException) {
            // Navigating away or superseding a query is not a source failure.
            throw error
        } catch (error: SocketTimeoutException) {
            save(Status.TIMED_OUT)
            throw error
        } catch (error: Throwable) {
            save(Status.ERROR)
            throw error
        }
    }
}

internal object ExtensionHealth {
    val store = ExtensionHealthStore()
    // Length prefixes prevent collisions; URLs are never displayed or exported.
    fun key(name: String, url: String, lang: String): String =
        listOf(name, url, lang).joinToString("") { "${it.length}:$it" }
}
