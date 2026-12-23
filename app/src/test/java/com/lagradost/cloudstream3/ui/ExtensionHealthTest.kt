package com.lagradost.cloudstream3.ui

import com.lagradost.cloudstream3.MainAPI
import com.lagradost.cloudstream3.newSearchResponseList
import com.lagradost.cloudstream3.mvvm.Resource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Test

class ExtensionHealthTest {
    @Test fun emptySearchIsNotAnError() = runBlocking {
        val store = ExtensionHealthStore()
        store.observe("source") { newSearchResponseList(emptyList()) }
        assertEquals(ExtensionHealthStore.Status.NO_RESULTS, store.observations.value["source"]?.status)
    }

    @Test fun timeoutsAndSourceErrorsRemainDistinct() = runBlocking {
        val store = ExtensionHealthStore()
        try { store.observe("timeout") { withTimeout(5) { delay(100); newSearchResponseList(emptyList()) } } }
        catch (_: kotlinx.coroutines.TimeoutCancellationException) { }
        try { store.observe("error") { error("Private query must not be stored") } }
        catch (_: IllegalStateException) { }
        assertEquals(ExtensionHealthStore.Status.TIMED_OUT, store.observations.value["timeout"]?.status)
        assertEquals(ExtensionHealthStore.Status.ERROR, store.observations.value["error"]?.status)
        assertFalse(store.observations.value.toString().contains("Private query"))
    }

    @Test fun cancellationDoesNotBecomeSourceFailure() = runBlocking {
        val store = ExtensionHealthStore()
        store.observe("source") { newSearchResponseList(emptyList()) }
        val before = store.observations.value
        try { store.observe("source") { throw CancellationException("Leaving dialog") } }
        catch (_: CancellationException) { }
        assertEquals(before, store.observations.value)
    }

    @Test fun olderRequestCannotOverwriteNewerResult() = runBlocking {
        val store = ExtensionHealthStore()
        val ready = CompletableDeferred<Unit>()
        val finish = CompletableDeferred<Unit>()
        val old = launch { store.observe("source") { ready.complete(Unit); finish.await(); newSearchResponseList(emptyList()) } }
        ready.await()
        try { store.observe("source") { error("Newer result") } } catch (_: IllegalStateException) { }
        finish.complete(Unit)
        old.join()
        assertEquals(ExtensionHealthStore.Status.ERROR, store.observations.value["source"]?.status)
    }

    @Test fun providersWithSameNameRemainSeparateAndStoreIsBounded() = runBlocking {
        assertNotEquals(ExtensionHealth.key("A", "https://one.example", "en"), ExtensionHealth.key("A", "https://two.example", "en"))
        val store = ExtensionHealthStore()
        repeat(520) { store.observe("source-$it") { newSearchResponseList(emptyList()) } }
        assertEquals(512, store.observations.value.size)
        assertFalse(store.observations.value.containsKey("source-0"))
    }

    @Test fun repositoryRecordsRealSearchAndQuickSearchWithoutExtraCalls() = runBlocking {
        var calls = 0
        val api = object : MainAPI() {
            override var name = "HealthIntegration"
            override var mainUrl = "https://example.com"
            override suspend fun search(query: String, page: Int) = newSearchResponseList(emptyList()).also { calls++ }
            override suspend fun quickSearch(query: String) = emptyList<com.lagradost.cloudstream3.SearchResponse>().also { calls++ }
        }
        val repository = APIRepository(api)
        assertTrue(repository.search("example", 1) is Resource.Success)
        assertTrue(repository.quickSearch("example") is Resource.Success)
        assertTrue(repository.search("", 1) is Resource.Success)
        assertEquals(2, calls)
        assertEquals(ExtensionHealthStore.Status.NO_RESULTS,
            ExtensionHealth.store.observations.value[ExtensionHealth.key(api.name, api.mainUrl, api.lang)]?.status)
    }
}
