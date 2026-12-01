package com.realtalk.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONException

private const val TIMEOUT_MS = 15_000

sealed interface NewsState {
    data object Loading : NewsState
    data object Failed : NewsState
    data class Loaded(val articles: List<Article>) : NewsState
}

class NewsViewModel : ViewModel() {
    var state by mutableStateOf<NewsState>(NewsState.Loading)
        private set

    var refreshing by mutableStateOf(false)
        private set

    init {
        load()
    }

    fun retry() {
        state = NewsState.Loading
        load()
    }

    fun refresh() {
        refreshing = true
        load()
    }

    private fun load() {
        viewModelScope.launch {
            state = try {
                NewsState.Loaded(fetchPublished())
            } catch (_: IOException) {
                keptOrFailed()
            } catch (_: JSONException) {
                keptOrFailed()
            }
            refreshing = false
        }
    }

    private fun keptOrFailed(): NewsState = state as? NewsState.Loaded ?: NewsState.Failed

    private suspend fun fetchPublished(): List<Article> = withContext(Dispatchers.IO) {
        val connection = URL(Site.page("/api/v1/articles")).openConnection() as HttpURLConnection
        connection.connectTimeout = TIMEOUT_MS
        connection.readTimeout = TIMEOUT_MS
        try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("Articles returned ${connection.responseCode}")
            }
            parseFeed(connection.inputStream.bufferedReader().use { it.readText() })
        } finally {
            connection.disconnect()
        }
    }
}
