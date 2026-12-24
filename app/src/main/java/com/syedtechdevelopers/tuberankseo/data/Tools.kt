package com.syedtechdevelopers.tuberankseo.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Result of checking a title the user wrote. */
data class TitleReport(val title: String, val score: Int, val checks: List<Check>, val better: List<String>)

/** Scores a title the user wrote and says what to improve. Works offline. */
object TitleChecker {

    private val power = setOf(
        "easy", "best", "secret", "secrets", "complete", "ultimate", "perfect", "honest", "fast", "simple", "pro",
        "mistakes", "hidden", "must", "beginners", "step", "tips", "tricks", "authentic", "asaan", "new", "proven",
        "quick", "top", "amazing", "shocking", "insane", "full", "guide", "tutorial", "explained", "review",
    )
    private val spam = listOf("100%", "guaranteed", "free money", "click here", "!!!", "sub4sub", "must click")

    fun check(titleRaw: String, keywordRaw: String, platform: Platform = Platform.YouTube): TitleReport {
        val title = titleRaw.trim().replace(Regex("\\s+"), " ")
        val kw = keywordRaw.trim().lowercase()
        val t = title.lowercase()
        val max = platform.headlineMax
        val ideal = if (platform == Platform.YouTube) 40..60 else 20..max * 3 / 4
        val words = t.split(Regex("[^\\p{L}\\p{N}]+")).filter { it.isNotBlank() }
        val letterWords = title.split(" ").filter { w -> w.count { it.isLetter() } >= 3 }
        val caps = letterWords.count { w -> w.filter { it.isLetter() }.all { it.isUpperCase() } }
        val emojis = title.codePoints().filter { Character.getType(it) == Character.OTHER_SYMBOL.toInt() }.count().toInt()
        val repeated = words.filter { it.length > 3 }.groupBy { it }.filter { it.value.size > 1 }.keys

        // Each check has a weight; length and the keyword matter most.
        val weighted = mutableListOf<Pair<Check, Int>>()
        weighted += Check(title.length in ideal, "Length ${title.length} characters (best ${ideal.first}–${ideal.last}, max $max)") to 20
        if (kw.isNotEmpty()) {
            val i = t.indexOf(kw)
            weighted += Check(i >= 0, if (i >= 0) "Contains your keyword \"$keywordRaw\"" else "Add your keyword \"$keywordRaw\" to the title") to 15
            weighted += Check(i in 0..30, "Keyword in the first 30 characters") to 10
        } else {
            weighted += Check(false, "Type your main keyword above to check its placement") to 0
        }
        weighted += Check(title.any { it.isDigit() }, "Has a number (10 tips, 2026, 5 minutes…)") to 10
        weighted += Check(words.any { it in power }, "Has a strong word (easy, secret, complete, mistakes…)") to 10
        weighted += Check(listOf("(", "|", ":", "–", "-", "?").any { it in title }, "Uses ( ) | : or ? to make it easy to read") to 8
        weighted += Check(letterWords.isEmpty() || caps * 2 <= letterWords.size, "Not written in ALL CAPS") to 8
        weighted += Check(spam.none { it in t }, "No spammy words (100%, guaranteed, click here, !!!)") to 9
        weighted += Check(emojis <= 2, "At most 2 emojis") to 5
        weighted += Check(repeated.isEmpty(), if (repeated.isEmpty()) "No repeated words" else "Repeated words: ${repeated.joinToString(", ")}") to 5
        val checks = weighted.map { it.first }
        val total = weighted.sumOf { it.second }
        val got = weighted.filter { it.first.ok }.sumOf { it.second }
        val tooShort = if (title.length < 20) 20 else 0
        val score = if (title.isBlank()) 0 else (got * 100 / total - tooShort).coerceIn(5, 100)
        val better = if (kw.isNotEmpty()) {
            SeoEngine.build(keywordRaw, emptyMap(), false, "en", "GLOBAL", platform).titles
                .filter { !it.equals(title, true) }.take(3)
        } else emptyList()
        return TitleReport(title, score, checks, better)
    }
}

/** Title, channel and tags of one YouTube video. */
data class VideoInfo(val id: String, val title: String, val channel: String, val views: Long, val tags: List<String>)

/** Reads the public tags of a YouTube video from its page. */
object VideoTags {

    /** Video ID from any YouTube link (watch, youtu.be, shorts, live, embed) or a bare 11-character ID. */
    fun videoId(input: String): String? {
        val s = input.trim()
        if (Regex("^[A-Za-z0-9_-]{11}$").matches(s)) return s
        val patterns = listOf(
            Regex("[?&]v=([A-Za-z0-9_-]{11})"),
            Regex("youtu\\.be/([A-Za-z0-9_-]{11})"),
            Regex("/(?:shorts|live|embed|v)/([A-Za-z0-9_-]{11})"),
        )
        return patterns.firstNotNullOfOrNull { it.find(s)?.groupValues?.get(1) }
    }

    /** Finds the JSON object that starts at [start] (a '{'), respecting strings. */
    private fun objectAt(text: String, start: Int): String? {
        var depth = 0
        var inStr = false
        var esc = false
        for (i in start until text.length) {
            val c = text[i]
            if (inStr) {
                if (esc) esc = false else if (c == '\\') esc = true else if (c == '"') inStr = false
            } else when (c) {
                '"' -> inStr = true
                '{' -> depth++
                '}' -> { depth--; if (depth == 0) return text.substring(start, i + 1) }
            }
        }
        return null
    }

    /** Parses the "videoDetails" block of a watch page. */
    fun parse(html: String): VideoInfo? {
        val key = html.indexOf("\"videoDetails\":")
        if (key < 0) return null
        val start = html.indexOf('{', key)
        val json = objectAt(html, start) ?: return null
        val o = runCatching { JSONObject(json) }.getOrNull() ?: return null
        val kws = o.optJSONArray("keywords")
        val tags = if (kws == null) emptyList() else (0 until kws.length()).map { kws.getString(it) }
        return VideoInfo(
            id = o.optString("videoId"), title = o.optString("title"), channel = o.optString("author"),
            views = o.optString("viewCount", "0").toLongOrNull() ?: 0L, tags = tags,
        )
    }

    /** Replaceable in tests. */
    var downloader: (String) -> String? = ::download

    private fun download(url: String): String? {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8000; readTimeout = 10000
            setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Safari/537.36")
            setRequestProperty("Accept-Language", "en-US,en;q=0.9")
            setRequestProperty("Cookie", "CONSENT=YES+cb; SOCS=CAI")
        }
        return try {
            if (conn.responseCode != 200) null else conn.inputStream.use { it.readBytes().toString(Charsets.UTF_8) }
        } finally {
            conn.disconnect()
        }
    }

    suspend fun fetch(link: String): Result<VideoInfo> = withContext(Dispatchers.IO) {
        val id = videoId(link) ?: return@withContext Result.failure(IllegalArgumentException("Paste a YouTube video link"))
        val html = runCatching { downloader("https://www.youtube.com/watch?v=$id&hl=en") }.getOrNull()
            ?: return@withContext Result.failure(IllegalStateException("No internet or YouTube did not answer. Try again."))
        parse(html)?.let { Result.success(it) } ?: Result.failure(IllegalStateException("Could not read this video. Is it public?"))
    }
}

/** One trending search, with Google's rough traffic label ("20K+"). */
data class TrendItem(val title: String, val traffic: String)

/** What people search for today: Google Trends by country, plus fresh video searches for a niche. */
object Trends {

    /** Parses the Google Trends daily RSS feed. */
    fun parseRss(xml: String): List<TrendItem> =
        Regex("<item>(.*?)</item>", RegexOption.DOT_MATCHES_ALL).findAll(xml).mapNotNull { m ->
            val body = m.groupValues[1]
            val title = Regex("<title>(.*?)</title>", RegexOption.DOT_MATCHES_ALL).find(body)?.groupValues?.get(1)
                ?.replace("<![CDATA[", "")?.replace("]]>", "")?.let(::unescape)?.trim()
            val traffic = Regex("<ht:approx_traffic>(.*?)</ht:approx_traffic>").find(body)?.groupValues?.get(1)?.trim().orEmpty()
            title?.takeIf { it.isNotEmpty() }?.let { TrendItem(it, traffic) }
        }.distinctBy { it.title.lowercase() }.toList()

    private fun unescape(s: String) = s.replace("&amp;", "&").replace("&quot;", "\"").replace("&#39;", "'").replace("&lt;", "<").replace("&gt;", ">")

    /** Replaceable in tests. */
    var downloader: (String) -> String? = { url ->
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8000; readTimeout = 10000
            setRequestProperty("User-Agent", "Mozilla/5.0 (Android) TubeRankSEO")
        }
        try {
            if (conn.responseCode != 200) null else conn.inputStream.use { it.readBytes().toString(Charsets.UTF_8) }
        } finally {
            conn.disconnect()
        }
    }

    /** Today's top searches in [country] ("GLOBAL" uses the US list). */
    suspend fun daily(country: String): List<TrendItem> = withContext(Dispatchers.IO) {
        val geo = if (country == "GLOBAL") "US" else country
        runCatching { downloader("https://trends.google.com/trending/rss?geo=$geo")?.let(::parseRss) }.getOrNull().orEmpty()
    }

    /** Seed words searched for each niche. */
    fun seeds(n: Niche): List<String> = when (n) {
        Niche.Recipe -> listOf("recipe", "food")
        Niche.Gaming -> listOf("gameplay", "game")
        Niche.Tech -> listOf("phone review", "tech")
        Niche.Education -> listOf("how to learn", "class")
        Niche.Fitness -> listOf("workout", "weight loss")
        Niche.Beauty -> listOf("makeup", "skin care")
        Niche.Travel -> listOf("travel", "tour")
        Niche.Islamic -> listOf("naat", "bayan")
        Niche.Music -> listOf("song", "cover")
        Niche.Business -> listOf("online earning", "business ideas")
        Niche.Vlog -> listOf("vlog", "daily vlog")
        Niche.Comedy -> listOf("funny video", "comedy")
        Niche.General -> listOf("how to", "best")
    }

    /** Fresh video searches for a niche, most repeated first. */
    suspend fun niche(n: Niche, lang: String, country: String): List<String> = withContext(Dispatchers.IO) {
        val y = SeoEngine.year
        val queries = seeds(n).flatMap { s -> listOf("$s ", "new $s", "$s $y", "$s trend", "latest $s") }
        val lists = coroutineScope {
            queries.map { q -> async { runCatching { Suggest.fetcher(q, lang, country, true) }.getOrNull().orEmpty() } }.awaitAll()
        }
        val score = LinkedHashMap<String, Int>()
        lists.forEach { l -> l.forEachIndexed { i, s -> val k = s.lowercase().trim(); if (k.length > 3) score[k] = (score[k] ?: 0) + (10 - i.coerceAtMost(9)) } }
        score.entries.sortedByDescending { it.value }.map { it.key }.take(30)
    }
}

/** Something the user saved to use later. */
data class Favorite(val type: String, val text: String, val time: Long = System.currentTimeMillis())
