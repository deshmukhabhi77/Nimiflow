package com.lagradost.cloudstream3.ui

import com.lagradost.cloudstream3.LoadResponse
import com.lagradost.cloudstream3.MainAPI
import com.lagradost.cloudstream3.MainActivity.Companion.afterPluginsLoadedEvent
import com.lagradost.cloudstream3.TvType
import com.lagradost.cloudstream3.mvvm.Resource
import com.lagradost.cloudstream3.newMovieLoadResponse
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class APIRepositoryObserverTest {
    @Test fun creatingRepositoriesDoesNotAccumulatePluginObservers() {
        val api = object : MainAPI() {}
        APIRepository(api)
        val before = afterPluginsLoadedEvent.size
        repeat(200) { APIRepository(api) }
        assertEquals(before, afterPluginsLoadedEvent.size)
    }

    @Test fun onlyForcedPluginReloadInvalidatesSharedResponseCache() = runBlocking {
        var loads = 0
        val api = object : MainAPI() {
            override var name = "ObserverReloadRegression"
            override var mainUrl = "https://example.com"
            override suspend fun load(url: String): LoadResponse {
                loads++
                return newMovieLoadResponse("Example", url, TvType.Movie, "video")
            }
        }
        val repo = APIRepository(api)
        afterPluginsLoadedEvent.invoke(true)
        assertTrue(repo.load("https://example.com/movie") is Resource.Success)
        assertTrue(APIRepository(api).load("https://example.com/movie") is Resource.Success)
        assertEquals(1, loads)
        afterPluginsLoadedEvent.invoke(false)
        assertTrue(repo.load("https://example.com/movie") is Resource.Success)
        assertEquals(1, loads)
        afterPluginsLoadedEvent.invoke(true)
        assertTrue(repo.load("https://example.com/movie") is Resource.Success)
        assertEquals(2, loads)
    }

    @Test fun responseCacheEvictsOldestAtConfiguredLimit() = runBlocking {
        var loads = 0
        val api = object : MainAPI() {
            override var name = "BoundedResponseCacheRegression"
            override var mainUrl = "https://example.com"
            override suspend fun load(url: String): LoadResponse {
                loads++
                return newMovieLoadResponse("Example", url, TvType.Movie, "video")
            }
        }
        afterPluginsLoadedEvent.invoke(true)
        val repo = APIRepository(api)
        repeat(APIRepository.CACHE_SIZE + 1) { index ->
            assertTrue(repo.load("https://example.com/movie/$index") is Resource.Success)
        }
        assertEquals(APIRepository.CACHE_SIZE + 1, loads)
        assertTrue(repo.load("https://example.com/movie/1") is Resource.Success)
        assertEquals(APIRepository.CACHE_SIZE + 1, loads)
        assertTrue(repo.load("https://example.com/movie/0") is Resource.Success)
        assertEquals(APIRepository.CACHE_SIZE + 2, loads)
    }
}
