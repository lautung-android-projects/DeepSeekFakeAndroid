package com.lautung.deepseek_fake.data

import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * Service for performing web searches using DuckDuckGo Instant Answer API
 */
class SearchService {

    private val client = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    companion object {
        private const val DUCKDUCKGO_API = "https://html.duckduckgo.com/html/"
    }

    /**
     * Perform a web search and return formatted results
     * @param query The search query
     * @return Formatted search results as a string
     */
    suspend fun search(query: String): String = withContext(Dispatchers.IO) {
        try {
            val encodedQuery = URLEncoder.encode(query, "UTF-8")
            val request = Request.Builder()
                .url("$DUCKDUCKGO_API?q=$encodedQuery")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .build()

            val response = client.newCall(request).execute()

            if (!response.isSuccessful) {
                return@withContext "Search failed: HTTP ${response.code}"
            }

            val body = response.body?.string() ?: return@withContext "No results found"

            // Parse HTML results
            parseSearchResults(body)
        } catch (e: Exception) {
            "Search error: ${e.message}"
        }
    }

    /**
     * Parse DuckDuckGo HTML results into a formatted string
     */
    private fun parseSearchResults(html: String): String {
        val results = mutableListOf<String>()

        // Simple regex-based parsing for result links and snippets
        val linkPattern = Regex("""<a class="result__a" href="([^"]+)"[^>]*>([^<]+)</a>""")
        val snippetPattern = Regex("""<a class="result__snippet"[^>]*>([^<]+)</a>""")

        val links = linkPattern.findAll(html).take(5).toList()
        val snippets = snippetPattern.findAll(html).take(5).toList()

        for (i in links.indices) {
            val title = links[i].groupValues[2].replace(Regex("<[^>]*>"), "").trim()
            val url = links[i].groupValues[1]
            val snippet = if (i < snippets.size) {
                snippets[i].groupValues[1].replace(Regex("<[^>]*>"), "").trim()
            } else ""

            results.add("${i + 1}. $title\n   $snippet\n   Source: $url")
        }

        return if (results.isEmpty()) {
            "No search results found for the query."
        } else {
            "Search Results:\n\n" + results.joinToString("\n\n")
        }
    }
}

/**
 * Search result data class
 */
data class SearchResult(
    val title: String,
    val url: String,
    val snippet: String
)
