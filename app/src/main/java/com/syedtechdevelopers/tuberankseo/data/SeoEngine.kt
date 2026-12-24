package com.syedtechdevelopers.tuberankseo.data

import java.util.Calendar

data class Check(val ok: Boolean, val text: String)

/**
 * Per-platform rules (2026):
 *  YouTube   – title ≤ 100 (≤ 70 shows fully), tags box 500 chars, max 15 hashtags
 *              (with more than 15 YouTube ignores ALL hashtags on the video)
 *  TikTok    – caption 2,200 chars, only the first ~100 show in the feed; up to 20 hashtags
 *  Instagram – caption 2,200 chars, ~125 show before "more"; hard limit of 5 hashtags per post/reel
 *  Facebook  – long posts allowed, ~80 chars show before "See more"; up to 20 hashtags
 */
enum class Platform(
    val label: String,
    val emoji: String,
    val headlineName: String,
    val headlineMax: Int,
    val textName: String,
    val textMax: Int,
    val keywordsName: String,
    val maxHashtags: Int,
) {
    YouTube("YouTube", "▶️", "Titles", 70, "Description", 5000, "Tags", 15),
    TikTok("TikTok", "🎵", "Hooks", 100, "Caption", 2200, "Keywords", 20),
    Instagram("Instagram", "📸", "Hooks", 125, "Caption", 2200, "Keywords", 5),
    Facebook("Facebook", "📘", "Headlines", 80, "Post", 5000, "Keywords", 20),
    ;

    companion object {
        fun of(name: String) = entries.firstOrNull { it.name == name } ?: YouTube
    }
}

data class SeoResult(
    val keyword: String,
    val lang: String,
    val country: String,
    val titles: List<String>,
    val description: String,
    val tags: List<String>,
    val hashtags: List<String>,
    val ideas: List<String>,
    val score: Int,
    val volume: String,
    val competition: String,
    val online: Boolean,
    val platform: Platform = Platform.YouTube,
    val pro: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    /** Kind of video detected from the keyword (Recipe, Gaming, Tech…). */
    val niche: Niche = Niche.General,
) {
    /** Share of the SEO checklist this result completes (Basic ≈ 50%, PRO = 100% when online). */
    val optimization: Int get() = checklist().let { c -> c.count { it.ok } * 100 / c.size }

    /** Big 2–4 word texts for the thumbnail / video cover. */
    val thumbnailTexts: List<String> get() = SeoEngine.thumbnailTexts(this)

    /** Comment to pin under the video (YouTube) or post as the first comment. */
    val pinnedComment: String get() = SeoEngine.pinnedComment(this)

    /** What to say and show in the first seconds, then how to structure the video. */
    val script: List<String> get() = SeoEngine.script(this)

    val tagsText: String get() = tags.joinToString(", ")
    val hashtagsText: String get() = hashtags.joinToString(" ")
    val tagsChars: Int get() = tagsText.length

    fun checklist(): List<Check> {
        val t = titles.firstOrNull().orEmpty()
        val kw = keyword.lowercase()
        val kwFirst = t.lowercase().indexOf(kw).let { it in 0..25 }
        val p = platform
        val list = mutableListOf(
            Check(t.length <= p.headlineMax, "${p.headlineName.dropLast(1)} length ${t.length}/${p.headlineMax} characters"),
            Check(kwFirst, "Main keyword near the start"),
        )
        when (p) {
            Platform.YouTube -> {
                list += Check(description.length >= 800, "Description is ${description.length} characters (800+ recommended)")
                list += Check(description.lowercase().take(160).contains(kw), "Keyword in the first 2 lines of the description")
                list += Check(tagsChars in 200..500, "Tags use $tagsChars/500 characters")
                list += Check(hashtags.size in 5..15, "${hashtags.size} hashtags (5–15, first 3 show above the title)")
                list += Check(description.contains("00:00"), "Chapters / timestamps in the description")
                list += Check(description.contains("Related searches"), "Related search phrases in the description")
            }
            else -> {
                list += Check(description.length <= p.textMax, "${p.textName} is ${description.length}/${p.textMax} characters")
                list += Check(description.lowercase().take(p.headlineMax).contains(kw), "Keyword in the first line people see")
                list += Check(hashtags.size in minOf(5, p.maxHashtags)..p.maxHashtags, "${hashtags.size} hashtags (max ${p.maxHashtags} on ${p.label})")
                list += Check(tags.size >= 10, "${tags.size} search keywords to say in your video / on-screen text")
                list += Check(description.contains("✨"), "Keyword-rich points in the ${p.textName.lowercase()}")
                list += Check(description.contains("➕") || description.contains("👍"), "Call to action (follow, save, share)")
            }
        }
        list += Check(ideas.size >= 10, "${ideas.size} long-tail keyword ideas for more videos")
        list += Check(online, if (online) "Based on live search suggestions" else "Offline mode: connect to the internet for live data")
        return list
    }
}

object SeoEngine {

    val year: Int get() = Calendar.getInstance().get(Calendar.YEAR)

    private val platformWords = setOf("youtube", "tiktok", "instagram", "insta", "facebook", "fb", "reels", "reel", "shorts", "short", "ig")

    private val stopWords = setOf(
        "a", "an", "the", "and", "or", "of", "to", "in", "on", "for", "with", "is", "are", "how", "what",
        "my", "your", "me", "i", "it", "at", "by", "from", "vs", "be", "do", "kaise", "ka", "ki", "ke", "se",
        "hai", "kya", "aur", "mein", "this", "that", "best", "new", "video", "videos",
    ) + platformWords

    /** Words with a fixed spelling ("iphone" -> "iPhone", "pubg" -> "PUBG"). */
    private val fixedCase = mapOf(
        "iphone" to "iPhone", "ipad" to "iPad", "ios" to "iOS", "macbook" to "MacBook", "ai" to "AI", "pubg" to "PUBG",
        "gta" to "GTA", "cod" to "COD", "bgmi" to "BGMI", "seo" to "SEO", "pc" to "PC", "tv" to "TV", "diy" to "DIY",
        "chatgpt" to "ChatGPT", "mdcat" to "MDCAT", "ecat" to "ECAT", "css" to "CSS", "ielts" to "IELTS", "ui" to "UI",
        "tiktok" to "TikTok", "youtube" to "YouTube", "fifa" to "FIFA", "usa" to "USA", "uk" to "UK", "uae" to "UAE",
    )

    fun titleCase(s: String): String = s.split(" ").filter { it.isNotBlank() }.joinToString(" ") { w ->
        val fixed = fixedCase[w.lowercase()]
        if (fixed != null) {
            fixed
        } else if (w.length <= 3 && w.lowercase() in setOf("a", "an", "the", "of", "to", "in", "on", "for", "and", "or", "vs")) {
            w.lowercase()
        } else if (w.any { it.isUpperCase() } || w.any { it.isDigit() }) {
            w
        } else {
            w.replaceFirstChar { it.uppercase() }
        }
    }.let { t -> if (t.firstOrNull()?.isLowerCase() == true && fixedCase.values.none { t.startsWith(it) }) t.replaceFirstChar { it.uppercase() } else t }

    private fun camel(s: String): String =
        s.split(Regex("[^\\p{L}\\p{N}]+")).filter { it.isNotBlank() }
            .joinToString("") { w -> fixedCase[w.lowercase()] ?: w.replaceFirstChar { c -> c.uppercase() } }

    /** Words too vague to be a hashtag or a "keyword + word" tag on their own. */
    private val weakWords = setOf(
        "make", "style", "home", "pro", "app", "free", "fire", "part", "full", "new", "easy", "good", "top", "one",
        "two", "day", "time", "way", "man", "girl", "boy", "real", "live", "song", "use", "using", "kaise", "kare",
    )

    /** Words that people add to the keyword when searching, best first. */
    fun modifiers(keyword: String, ranked: List<String>): List<String> {
        val kwWords = keyword.lowercase().split(" ").toSet()
        val count = LinkedHashMap<String, Int>()
        ranked.forEachIndexed { i, s ->
            s.split(" ").filter { it.length > 2 && it !in kwWords && it !in stopWords && !it.all(Char::isDigit) }
                .forEach { count[it] = (count[it] ?: 0) + (ranked.size - i) }
        }
        return count.entries.sortedByDescending { it.value }.map { it.key }
    }

    /** Removes platform names from a phrase ("biryani recipe tiktok" -> "biryani recipe"). */
    private fun clean(s: String): String =
        s.split(" ").filter { it !in platformWords }.joinToString(" ").trim()

    /**
     * Drops phrases that would be bad metadata: other creators' names ("... by xyz"),
     * the keyword repeated twice, or a dangling single letter ("biryani k").
     */
    private fun usable(s: String, kw: String): Boolean {
        val words = s.split(" ")
        if (" by " in " $s " || s.startsWith("by ")) return false
        if (words.last().length == 1 && !words.last()[0].isDigit()) return false
        if (kw.length > 3 && s.indexOf(kw) != s.lastIndexOf(kw)) return false
        return true
    }

    fun build(
        keywordRaw: String,
        weights: Map<String, Double>,
        online: Boolean,
        lang: String,
        country: String,
        platform: Platform = Platform.YouTube,
        pro: Boolean = true,
    ): SeoResult {
        val keyword = keywordRaw.trim().replace(Regex("\\s+"), " ")
        val kw = keyword.lowercase()
        val merged = LinkedHashMap<String, Double>()
        weights.entries.sortedByDescending { it.value }.forEach { (k, v) ->
            val c = clean(k)
            if (c.length >= 2 && c != kw && usable(c, kw)) merged[c] = (merged[c] ?: 0.0) + v
        }
        var ranked = merged.entries.sortedByDescending { it.value }.map { it.key }
        if (ranked.isEmpty()) ranked = fallback(kw, lang)
        val kwWords = kw.split(" ").filter { it !in stopWords }
        val relevant = ranked.filter { s -> kwWords.isEmpty() || kwWords.any { s.contains(it) } }
            .ifEmpty { ranked }
        val mods = modifiers(kw, relevant)
        val niche = Niche.detect(kw, relevant)

        val titles = headlines(platform, keyword, relevant, mods, lang, seed = 0, niche = niche)
        val tags = if (platform == Platform.YouTube) tags(kw, relevant, mods, niche) else keywords(kw, relevant, mods, niche)
        val hashtags = hashtags(platform, kw, relevant, mods, niche)
        val description = when (platform) {
            Platform.YouTube -> description(keyword, titles.first(), relevant, hashtags, lang, niche)
            else -> caption(platform, keyword, titles.first(), relevant, hashtags, lang, niche)
        }
        val ideas = relevant.take(40).map { titleCase(it) }

        // Estimated score: search demand + how specific (long-tail) the keyword is.
        val seedHits = if (weights.containsKey(kw)) 1 else 0
        val demand = (weights.size / 2.5).coerceAtMost(100.0)
        val words = kw.split(" ").size
        val longTail = when {
            words >= 4 -> 90.0
            words == 3 -> 78.0
            words == 2 -> 60.0
            else -> 38.0
        }
        val score = if (!online) 0 else (demand * 0.5 + longTail * 0.4 + seedHits * 10).toInt().coerceIn(15, 98)
        val volume = when {
            !online -> "Unknown"
            weights.size >= 180 -> "High"
            weights.size >= 80 -> "Medium"
            else -> "Low"
        }
        val competition = when {
            words <= 1 -> "High"
            words == 2 -> if (volume == "High") "High" else "Medium"
            words == 3 -> "Medium"
            else -> "Low"
        }
        val full = SeoResult(
            keyword = keyword, lang = lang, country = country, titles = titles, description = description,
            tags = tags, hashtags = hashtags, ideas = ideas, score = score, volume = volume,
            competition = competition, online = online, platform = platform, niche = niche,
        )
        return full.copy(pro = pro)
    }

    /** Free (Basic) view of a full result: fewer titles, short text, fewer tags/hashtags, 3 ideas. */
    fun basic(r: SeoResult): SeoResult {
        val tags = mutableListOf<String>()
        var chars = 0
        for (t in r.tags) {
            val add = t.length + if (tags.isEmpty()) 0 else 2
            if (chars + add > 150 || (r.platform != Platform.YouTube && tags.size >= 5)) break
            tags += t; chars += add
        }
        val hashtags = r.hashtags.take(5)
        val first = r.titles.first()
        val text = if (r.platform == Platform.YouTube) {
            "$first\n\nIn this video you will learn ${r.keyword} step by step. " +
                "Watch till the end for the best tips about ${r.keyword}.\n\n" + hashtags.joinToString(" ")
        } else {
            "$first\n\nEverything about ${r.keyword} in one place.\n\n" + hashtags.joinToString(" ")
        }
        return r.copy(
            titles = r.titles.take(3), description = text, tags = tags, hashtags = hashtags,
            ideas = r.ideas.take(3), pro = false,
        )
    }

    private fun fallback(kw: String, lang: String): List<String> {
        val base = mutableListOf(
            "$kw tutorial", "$kw for beginners", "$kw tips", "$kw $year", "how to $kw", "$kw explained",
            "$kw guide", "best $kw", "$kw step by step", "$kw tricks", "$kw ideas", "$kw complete course",
        )
        if (lang == "ur" || lang == "hi") base += listOf("$kw in urdu", "$kw in hindi", "$kw kaise kare")
        return base
    }

    private fun urduish(lang: String) = lang == "ur" || lang == "hi"

    /**
     * "More titles / hooks": up to 12 headlines that are NOT already in [r].titles.
     * Mixes the searched phrases and modifiers differently each [round] so every tap gives new ones.
     */
    fun moreHeadlines(r: SeoResult, round: Int): List<String> {
        val seen = r.titles.map { it.lowercase() }.toHashSet()
        val ideas = r.ideas.map { it.lowercase() }
        val mods = modifiers(r.keyword.lowercase(), ideas)
        val rnd = java.util.Random(r.createdAt + round * 7919L)
        val fresh = LinkedHashSet<String>()
        for (attempt in 0 until 10) {
            val rel = if (attempt == 0) ideas.drop(3) + ideas.take(3) else ideas.shuffled(rnd)
            val m = if (attempt == 0) mods.drop(1) + mods.take(1) else mods.shuffled(rnd)
            for (t in headlines(r.platform, r.keyword, rel, m, r.lang, round * 3 + attempt, r.niche)) {
                if (t.lowercase() !in seen) fresh += t
            }
            if (fresh.size >= 12) break
        }
        return fresh.take(12).toList()
    }

    fun headlines(
        platform: Platform, keyword: String, relevant: List<String>, mods: List<String>, lang: String, seed: Int,
        niche: Niche = Niche.General,
    ): List<String> =
        if (platform == Platform.YouTube) titles(keyword, relevant, mods, lang, seed, niche)
        else hooks(platform, keyword, relevant, mods, lang, seed, niche)

    /** Words that only describe the format, removed to get the subject ("chicken biryani recipe" -> "Chicken Biryani"). */
    private val formatWords = setOf(
        "recipe", "recipes", "tutorial", "review", "gameplay", "vlog", "tips", "tricks", "guide", "easy", "how", "to",
        "make", "kaise", "banaye", "banane", "ka", "tarika", "tareeqa", "best", "new", "full", "complete",
    )

    /** The subject of the keyword in Title Case, without format words; falls back to the whole keyword. */
    fun subject(keyword: String): String {
        val w = keyword.split(" ").filter { it.isNotBlank() && it.lowercase() !in formatWords }
        return titleCase(if (w.isEmpty()) keyword else w.joinToString(" "))
    }

    /** YouTube title templates for one niche. [k] = keyword, [d] = subject, [y] = year. */
    private fun nicheTitles(n: Niche, k: String, d: String, y: Int, urdu: Boolean): List<String> = when (n) {
        Niche.Recipe -> listOf(
            "$d Recipe | Restaurant Style at Home ($y)", "Perfect $d at Home – Easy Step by Step Recipe",
            "$d Recipe for Beginners (No Fail Method)", "The Secret to Perfect $d Every Time",
            "Easy $d Recipe in 30 Minutes", "How to Make $d – Simple & Tasty",
            "Mistakes That Ruin Your $d (And How to Fix Them)", "Authentic $d Recipe | Full Method",
            "$d Like a Pro Chef – Tips Nobody Tells You",
        ) + if (urdu) listOf("$d Banane Ka Asaan Tareeqa | Ghar Par ($y)", "Restaurant Jaisi $d Ghar Mein Banayein") else emptyList()
        Niche.Gaming -> listOf(
            "$k Gameplay – Best Moments ($y)", "$k Tips & Tricks to Win Every Match", "$k: Pro Settings & Secrets Revealed",
            "Beginner to Pro in $d – Full Guide", "Top 10 $d Tricks Only Pros Know", "$d Update $y – Everything New",
            "How to Get Better at $d Fast", "$k – Insane Moments You Won't Believe",
        ) + if (urdu) listOf("$d Mein Pro Kaise Banein? Asaan Tips ($y)") else emptyList()
        Niche.Tech -> listOf(
            "$d Review – Worth It in $y?", "$d: Honest Review After 30 Days", "$d – Hidden Features You Didn't Know",
            "$d Tips & Tricks Every User Should Know", "Should You Buy $d? Pros & Cons", "$d Setup Guide – Step by Step",
            "Top 10 $d Settings to Change Now", "$d Problems Fixed – Easy Solutions",
        ) + if (urdu) listOf("$d Ki Poori Maloomat | Urdu/Hindi Review ($y)") else emptyList()
        Niche.Education -> listOf(
            "$k – Complete Lesson for Beginners", "Learn $d in 10 Minutes (Easy Explanation)", "$d Explained Simply | Step by Step",
            "$d Full Course ($y) – From Zero to Pro", "$d: Important Questions & Tips", "Top Mistakes Students Make in $d",
            "How to Understand $d Easily",
        ) + if (urdu) listOf("$d Asaan Alfaaz Mein | Urdu/Hindi Lecture") else emptyList()
        Niche.Fitness -> listOf(
            "$k – Best Routine for Fast Results", "$d at Home (No Equipment Needed)", "$d for Beginners: Do This Every Day",
            "I Did $d for 30 Days – Here's What Happened", "$d Mistakes That Stop Your Progress",
            "10 Minute $d You Can Do Anywhere",
        ) + if (urdu) listOf("$d Ghar Par Kaise Karein | Asaan Tareeqa") else emptyList()
        Niche.Beauty -> listOf(
            "$k – Easy Look for Beginners", "$d Tutorial Step by Step ($y)", "$d Tips for Glowing Results",
            "Affordable $d Routine That Really Works", "$d Mistakes to Avoid", "$d Ideas You'll Love ($y)",
        ) + if (urdu) listOf("$d Ka Asaan Tareeqa | Ghar Par") else emptyList()
        Niche.Travel -> listOf(
            "$d Travel Guide ($y) – Everything You Need", "$d Trip: Best Places to Visit", "$d on a Budget – Full Plan & Cost",
            "Things to Know Before Visiting $d", "$d Tour: Hotels, Food & Tips", "$d Vlog – Most Beautiful Places",
        ) + if (urdu) listOf("$d Ki Sair | Poori Maloomat ($y)") else emptyList()
        Niche.Islamic -> listOf(
            "$k – Complete Explanation", "$k | Must Watch for Every Muslim", "Learn $d – Easy Step by Step",
            "$d: Questions & Answers", "Beautiful $d ($y)", "$d – Virtues & Benefits",
        ) + if (urdu) listOf("$d Ki Fazilat | Asaan Alfaaz Mein") else emptyList()
        Niche.Music -> listOf(
            "$k – Cover ($y)", "$d – Easy Tutorial for Beginners", "Learn $d in 10 Minutes", "$d – Live Performance",
            "$d | Best Version You'll Hear Today",
        )
        Niche.Business -> listOf(
            "$k – Complete Guide for Beginners ($y)", "How to Start $d – Step by Step", "$d: Step by Step Plan That Works",
            "$d Mistakes Beginners Make", "$d Tips to Grow Faster", "Is $d Worth It in $y? Honest Truth",
        ) + if (urdu) listOf("$d Kaise Shuru Karein? Poori Guide ($y)") else emptyList()
        Niche.Vlog -> listOf(
            "$k – A Day in My Life", "$d Vlog | Full Day ($y)", "$d – Fun Family Moments", "My $d Routine – Real & Honest",
            "$d: Behind the Scenes",
        )
        Niche.Comedy -> listOf(
            "$k – Try Not to Laugh", "$d Funny Moments Compilation", "Best $d Comedy ($y)", "$d – Wait for the End!",
        )
        Niche.General -> emptyList()
    }

    /** Short-video hooks for one niche. */
    private fun nicheHooks(n: Niche, k: String, d: String): List<String> = when (n) {
        Niche.Recipe -> listOf("This $d recipe is too easy 😍", "Restaurant style $d at home 🔥", "Save this $d recipe for later 📌")
        Niche.Gaming -> listOf("Only pros know this $d trick 🎮", "$d clutch moment 🔥", "Try this $d setting now ⚙️")
        Niche.Tech -> listOf("Hidden $d feature you need 📱", "$d: worth it or not? 🤔", "Change this $d setting now ⚙️")
        Niche.Education -> listOf("Learn $d in 60 seconds 📚", "$d made simple ✅", "Save this before your exam 📌")
        Niche.Fitness -> listOf("Do this $d every day 💪", "$d for beginners – no equipment 🏠", "Stop doing $d wrong ❌")
        Niche.Beauty -> listOf("Easy $d look in minutes 💄", "$d glow-up tip ✨", "Save this $d idea 📌")
        Niche.Travel -> listOf("Hidden gem: $d 🌍", "Save this $d travel tip ✈️", "$d on a budget 💸")
        Niche.Islamic -> listOf("$d – share this with your family 🤲", "Beautiful $d ✨", "Learn $d the easy way 📖")
        Niche.Music -> listOf("$d cover – how did I do? 🎤", "Learn $d in 60 seconds 🎶")
        Niche.Business -> listOf("$d tip that saves you hours 💼", "Start $d the right way ✅")
        Niche.Vlog -> listOf("A day in my life: $d ☀️", "$d vlog – come with me 🎥")
        Niche.Comedy -> listOf("Wait for the end 😂 $d", "$d gone funny 🤣")
        Niche.General -> emptyList()
    }

    /**
     * Estimated click-through quality of a title or hook (0–99): good length, keyword early,
     * a number, a separator ( | : – ( ), a power word and a question/exclamation all help.
     */
    fun titleScore(title: String, keyword: String, max: Int): Int {
        var s = 30
        val len = title.length
        val ideal = if (max >= 70) 40..60 else (max / 3)..(max * 3 / 4)
        s += when {
            len in ideal -> 18
            len <= max -> 8
            else -> -20
        }
        val i = title.lowercase().indexOf(keyword.lowercase())
        s += when {
            i in 0..39 -> 18
            i >= 0 -> 6
            subject(keyword).lowercase().let { title.lowercase().contains(it) } -> 10
            else -> 0
        }
        if (title.any { it.isDigit() }) s += 7
        if (listOf("(", "|", ":", "–").any { it in title }) s += 5
        val power = setOf(
            "easy", "best", "secret", "secrets", "complete", "ultimate", "perfect", "honest", "fast", "simple",
            "pro", "mistakes", "hidden", "must", "beginners", "step", "tips", "authentic", "asaan",
        )
        if (title.lowercase().split(Regex("[^\\p{L}]+")).any { it in power }) s += 8
        if ('?' in title || '!' in title) s += 3
        return s.coerceIn(0, 99)
    }

    fun titles(keyword: String, relevant: List<String>, mods: List<String>, lang: String, seed: Int, niche: Niche = Niche.General): List<String> {
        val k = titleCase(keyword)
        val d = subject(keyword)
        val m1 = mods.getOrNull(0)?.let { titleCase(it) } ?: "Guide"
        val m2 = mods.getOrNull(1)?.let { titleCase(it) } ?: "Tips"
        val y = year
        val top = relevant.take(6).map { titleCase(it) }
        val templates = mutableListOf(
            "$k – Complete $m1 Guide ($y)",
            "$k for Beginners: Step by Step Tutorial",
            "$k – Easy $m2 Anyone Can Follow",
            "10 $k Tips You Must Know in $y",
            "$k Explained in 10 Minutes",
            "Stop Making These $k Mistakes!",
            "The Ultimate $k Guide ($y Update)",
            "$k: Secrets Nobody Tells You",
            "$k $m1 & $m2 – Full Tutorial",
            "Best $k Tricks for Fast Results ($y)",
            "$k Made Easy – Watch This First!",
            "$k in $y: What Really Works",
            "Beginner to Pro: $k Masterclass",
            "Why Your $k Isn't Working (And How to Fix It)",
            "$k Hacks Everyone Should Know",
            "$k: Everything You Need to Know",
            "$k – Do This Before You Start",
            "5 Easy $k Ideas for Beginners",
            "$k in Under 5 Minutes",
            "The Right Way to Do $k",
            "$k Tips the Pros Use",
            "$k – Simple $m1 That Works",
        )
        if (urduish(lang)) {
            templates.add(2, "$k Kaise Karein? Sab Se Asaan Tareeqa ($y)")
            templates.add(6, "$k Seekhein Sirf 10 Minute Mein | Urdu/Hindi")
        }
        val suffix = listOf("Full Guide", "Step by Step", "$y", "Tips & Tricks", "Explained", "Tutorial")
        // Real searched phrases make the strongest titles; keep the short, generic ones.
        top.filter { it.split(" ").size <= keyword.split(" ").size + 2 }
            .forEachIndexed { i, s -> templates.add(1 + i * 2, "$s | ${suffix[i % 6]}") }
        // Real questions people search ("how to make chicken biryani") become question titles.
        val questions = questionTitles(relevant, keyword)
        templates.addAll(0, questions)
        val special = questions + nicheTitles(niche, k, d, y, urduish(lang))
        if (niche == Niche.General) return rotate(templates, 20, 70, seed, k, keyword, boost = questions.toSet())
        // A known niche: its own titles plus real search phrases lead; only a few safe general ones are added.
        val phrases = top.filter { it.split(" ").size <= keyword.split(" ").size + 2 }.mapIndexed { i, s -> "$s | ${suffix[i % 6]}" }
        val safe = listOf(
            "$k: Everything You Need to Know", "10 $d Tips You Must Know in $y", "$k – Watch This First!",
            "$k in $y: What Really Works", "Stop Making These $d Mistakes!",
        )
        return rotate(special + phrases + safe, 20, 70, seed, k, keyword, boost = (special + phrases).toSet())
    }

    private val questionStarts = listOf("how to ", "how ", "what ", "why ", "which ", "can ", "is ", "kaise ", "kya ")

    /** Up to 3 titles made from real searched questions: "How to Make Chicken Biryani? (Step by Step)". */
    fun questionTitles(relevant: List<String>, keyword: String): List<String> {
        val ends = listOf("(Step by Step)", "– Easy Answer", "(Explained Simply)")
        return relevant.filter { q -> questionStarts.any { q.startsWith(it) } && q.split(" ").size in 3..9 }
            .take(3).mapIndexed { i, q -> "${titleCase(q).trimEnd('?')}? ${ends[i % ends.size]}" }
    }

    /** Short scroll-stopping first lines for TikTok, Instagram and Facebook. */
    fun hooks(platform: Platform, keyword: String, relevant: List<String>, mods: List<String>, lang: String, seed: Int, niche: Niche = Niche.General): List<String> {
        val k = titleCase(keyword)
        // Keyword as typed, but with fixed brand spellings ("iphone" -> "iPhone").
        val kwd = keyword.split(" ").joinToString(" ") { fixedCase[it.lowercase()] ?: it }
        val m1 = mods.getOrNull(0) ?: "tips"
        val y = year
        val templates = mutableListOf(
            "POV: you finally learned $kwd the right way 😮",
            "Nobody tells you this about $kwd 🤫",
            "$k in 30 seconds ⏱️ Save this!",
            "Stop scrolling if you love $kwd 👀",
            "3 $kwd $m1 you need to try in $y 🔥",
            "This $kwd hack changed everything ✨",
            "Wait for the end… $kwd like you've never seen 😍",
            "Rate this $kwd from 1–10 👇",
            "Things I wish I knew before $kwd 💡",
            "Easy $kwd anyone can do ✅",
            "Don't make this $kwd mistake ❌",
            "Save this for your next $kwd 📌",
            "The $kwd trick you'll wish you knew sooner 😱",
            "$k but make it easy ✨",
            "Try this $kwd idea today 👇",
            "Watch this before your next $kwd 🎯",
            "$k level: expert 🔥",
            "Don't skip this $kwd tip ⏭️",
        )
        if (platform == Platform.Facebook) {
            templates.add(0, "$k: the complete guide everyone is sharing")
            templates.add(3, "Tag a friend who needs to see this $kwd 👇")
        }
        if (platform == Platform.Instagram) templates.add(1, "Your sign to try $kwd today ✨")
        if (urduish(lang)) {
            templates.add(1, "$k ka sab se asaan tareeqa 😍")
            templates.add(4, "Yeh $kwd trick koi nahi batata 🤫")
        }
        relevant.take(4).forEachIndexed { i, s -> templates.add(2 + i * 3, "${titleCase(s)} 🔥 (save this)") }
        val special = nicheHooks(niche, k, subject(keyword))
        templates.addAll(0, special)
        return rotate(templates, 15, platform.headlineMax, seed, k, keyword, boost = special.toSet())
    }

    /** "Tips Tips" -> "Tips" when the keyword already ends with the template word. */
    private fun tidy(t: String) = t.replace(Regex("\\s+"), " ").trim().replace(Regex("(?i)\\b(\\w+) \\1\\b"), "$1")

    /**
     * Cleans, de-duplicates and ranks headlines by [titleScore]; headlines in [boost] (made for the
     * detected niche or taken from real searches) get extra points. [seed] rotates the list.
     */
    private fun rotate(
        templates: List<String>, min: Int, max: Int, seed: Int, fallback: String, keyword: String,
        boost: Set<String> = emptySet(),
    ): List<String> {
        val boosted = boost.map { tidy(it) }.toSet()
        val cleaned = templates.map { tidy(it) }.filter { it.length in min..max }.distinct()
        // Drop near-duplicates: titles that use (almost) the same words as one already kept.
        val pool = mutableListOf<String>()
        val seen = mutableListOf<Set<String>>()
        for (t in cleaned) {
            val w = t.lowercase().split(Regex("[^\\p{L}\\p{N}]+")).filter { it.length > 1 }.toSet()
            if (seen.any { o -> o.isNotEmpty() && (w intersect o).size * 10 >= maxOf(w.size, o.size) * 8 }) continue
            pool += t; seen += w
        }
        if (pool.isEmpty()) return listOf(fallback.take(max))
        // Best estimated click-through first (stable, so equal scores keep their order).
        val ranked = pool.withIndex().sortedWith(
            compareByDescending<IndexedValue<String>> { titleScore(it.value, keyword, max) + if (it.value in boosted) 15 else 0 }
                .thenBy { it.index },
        ).map { it.value }
        val start = (seed * 7) % ranked.size
        return (ranked.drop(start) + ranked.take(start)).take(12)
    }

    /** YouTube tags box: fits in 500 characters. */
    fun tags(kw: String, relevant: List<String>, mods: List<String>, niche: Niche = Niche.General): List<String> {
        // Order: exact keyword, real search phrases, keyword + modifier, then broad niche tags.
        val cands = mutableListOf(kw)
        cands += relevant.take(25)
        cands += mods.filter { it !in weakWords }.take(6).map { "$kw $it" }
        cands += "$kw $year"
        if (niche == Niche.General || niche == Niche.Education) cands += listOf("$kw tutorial", "how to $kw")
        cands += kw.split(" ").filter { it.length > 3 && it !in stopWords && it !in weakWords }
        cands += niche.broad.take(4).map { spaced(it) }
        cands += mods.filter { it.length > 3 && it !in weakWords }.take(6)
        val out = mutableListOf<String>()
        var chars = 0
        for (c in cands.map { it.trim() }.distinct()) {
            if (c.length !in 2..60 || c.contains(",") || out.any { it.equals(c, true) }) continue
            val add = c.length + if (out.isEmpty()) 0 else 2
            if (chars + add > 490) continue
            out += c
            chars += add
        }
        return out
    }

    /** TikTok/Instagram/Facebook search keywords: say them in the video, on-screen text and caption. */
    fun keywords(kw: String, relevant: List<String>, mods: List<String>, niche: Niche = Niche.General): List<String> {
        val cands = mutableListOf(kw) + relevant.take(20) + mods.take(5).map { "$kw $it" } + niche.broad.take(3).map { spaced(it) }
        return cands.map { it.trim() }.filter { it.length in 2..50 }.distinctBy { it.lowercase() }.take(20)
    }

    /** "HomeCooking" -> "home cooking". */
    private fun spaced(tag: String): String = tag.replace(Regex("(?<=[a-z])(?=[A-Z])"), " ").lowercase()

    /**
     * Hashtags mixed in three levels: specific (the keyword and real search phrases), niche
     * (keyword + modifiers) and broad niche tags. The first 3 – shown above a YouTube title –
     * are the keyword, the top search phrase and one broad tag. No empty "#Viral"/"#FYP" tags.
     */
    fun hashtags(platform: Platform, kw: String, relevant: List<String>, mods: List<String>, niche: Niche = Niche.General): List<String> {
        val specific = (listOf(camel(kw)) + relevant.take(8).map { camel(it) }).toMutableList()
        val broad = niche.broad.toMutableList()
        val cands = mutableListOf<String>()
        cands += specific.removeAt(0)
        specific.removeFirstOrNull()?.let { cands += it }
        broad.removeFirstOrNull()?.let { cands += it }
        specific.removeFirstOrNull()?.let { cands += it }
        broad.removeFirstOrNull()?.let { cands += it }
        if (platform == Platform.YouTube && kw.contains("short")) cands.add(1, "Shorts")
        cands += specific
        cands += kw.split(" ").filter { it.length > 4 && it !in stopWords && it !in weakWords }.map { camel(it) }
        cands += mods.filter { it.length > 3 && it !in weakWords }.take(8).map { camel("$kw $it") }
        cands += broad
        cands += relevant.drop(8).take(20).map { camel(it) }
        cands += listOf(camel("$kw $year"), camel("$kw tips"), camel("$kw ideas"))
        return cands.filter { it.length in 2..24 }.distinctBy { it.lowercase() }.take(platform.maxHashtags).map { "#$it" }
    }

    fun description(keyword: String, title: String, relevant: List<String>, hashtags: List<String>, lang: String, niche: Niche = Niche.General): String {
        val k = titleCase(keyword)
        val s = relevant.take(20)
        val learn = s.take(8).joinToString("\n") { "✅ ${titleCase(it)}" }
        // A short, natural list – long keyword lists in descriptions look like spam to YouTube.
        val related = s.take(10).joinToString(", ")
        val also = s.take(3).joinToString(", ").ifBlank { keyword }
        val more = s.drop(3).take(3).joinToString(", ").ifBlank { "$keyword tips" }
        val faq = s.filter { it.startsWith("how ") || it.startsWith("what ") || it.startsWith("why ") || it.startsWith("can ") }
            .take(3).ifEmpty { listOf("how to $keyword", "what is the best way to $keyword", "is $keyword easy for beginners") }
        val urdu = if (urduish(lang)) {
            "\n\nIs video mein hum $keyword ko asaan alfaaz mein step by step samjhenge. Agar aap $also dhoond rahe hain to yeh video aap ke liye hai. Har step ko dhyan se dekhein aur apne sawal comment mein zaroor likhein. Video aakhir tak zaroor dekhein!"
        } else ""
        return buildString {
            append(title).append("\n\n")
            append("In this video you will learn $keyword step by step. Whether you are searching for $also, this video covers everything you need to know about $keyword – from the basics to pro tips that really work in $year.")
            append(" We also cover $more, so beginners and experienced viewers can both follow along easily.")
            append(urdu)
            append("\n\n👉 What you will learn in this video:\n").append(learn)
            append("\n\n💡 Why watch this video?\nMost $keyword videos skip the small details that make the biggest difference. Here you get a clear, simple and complete $keyword guide with real examples, common mistakes to avoid and tips you can use today.")
            append("\n\n⏱️ Timestamps:\n").append(niche.chapters.joinToString("\n").replace("What is it?", "What is $k?"))
            append("\n(Edit the timestamps to match your video)")
            append("\n\n❓ Frequently asked questions:\n")
            faq.forEach { q -> append("• ${titleCase(q).trimEnd('?')}?\n  We answer this step by step in the video – check the timestamps above.\n") }
            append("\n🔔 Subscribe and turn on notifications for more videos about $keyword.\n👍 Like  💬 Comment your questions  🔁 Share with a friend who needs this!")
            append("\n\n📌 Watch next: more $keyword videos on this channel.")
            append("\n\n🔎 Related searches:\n").append(related)
            append("\n\n").append(hashtags.joinToString(" "))
        }
    }

    /** Caption for TikTok / Instagram / Facebook: hook first, keywords in natural sentences, CTA, hashtags. */
    fun caption(platform: Platform, keyword: String, hook: String, relevant: List<String>, hashtags: List<String>, lang: String, niche: Niche = Niche.General): String {
        val s = relevant.take(10)
        val also = s.take(3).joinToString(", ").ifBlank { keyword }
        val urdu = if (urduish(lang)) "\n\nPoori video dekhein aur apni raaye comment mein batayein! 👇" else ""
        val first = keyword.split(" ").first().uppercase()
        val cta = when (platform) {
            Platform.TikTok -> "💬 Comment \"$first\" if you want part 2!\n➕ Follow for more $keyword tips every day.\n🔁 Share this with someone who needs it."
            Platform.Instagram -> "📌 Save this post so you don't lose it.\n📤 Share it with a friend who loves $keyword.\n➕ Follow for more $keyword ideas."
            else -> "👍 Like & share if this helped you!\n💬 Tell us in the comments: what should we post next?\n➕ Follow the page for more $keyword content."
        }
        val points = s.take(if (platform == Platform.Facebook) 7 else 5).joinToString("\n") { "✨ ${titleCase(it)}" }
        return buildString {
            append(hook).append("\n\n")
            append("Everything you need to know about $keyword in one place – $also and more. ")
            append("Simple steps, real results and tips that actually work in $year.")
            append(urdu)
            append("\n\nIn this ${if (platform == Platform.Facebook) "post" else "video"}:\n").append(points)
            append("\n\n❓ Which tip will you try first? Let me know below 👇")
            append("\n\n").append(cta)
            append("\n\n").append(hashtags.joinToString(" "))
        }
    }

    /** The subject shortened for a thumbnail: at most 3 words / 18 characters. */
    private fun shortSubject(keyword: String): String {
        var w = subject(keyword).split(" ")
        while (w.size > 1 && (w.size > 3 || w.joinToString(" ").length > 18)) w = w.dropLast(1)
        return w.joinToString(" ")
    }

    /** 2–4 word, all-caps texts that fit a thumbnail or reel cover, made for the niche. */
    fun thumbnailTexts(r: SeoResult): List<String> {
        val d = shortSubject(r.keyword)
        val list = when (r.niche) {
            Niche.Recipe -> listOf("EASY $d", "RESTAURANT STYLE", "30 MIN $d", "SECRET RECIPE", "NO FAIL $d", "BEST $d EVER")
            Niche.Gaming -> listOf("PRO TRICKS", "$d SECRETS", "BEST SETTINGS", "WIN EVERY MATCH", "NOOB TO PRO", "INSANE $d")
            Niche.Tech -> listOf("WORTH IT?", "HIDDEN FEATURES", "$d REVIEW", "WATCH BEFORE BUYING", "DON'T MISS THIS", "TOP 10 TIPS")
            Niche.Education -> listOf("LEARN IN 10 MIN", "$d MADE EASY", "EASY EXPLAINED", "FULL LESSON", "MUST KNOW", "EXAM TIPS")
            Niche.Fitness -> listOf("30 DAY RESULTS", "NO EQUIPMENT", "DO THIS DAILY", "$d AT HOME", "STOP THIS MISTAKE", "FAST RESULTS")
            Niche.Beauty -> listOf("GLOW UP", "EASY LOOK", "$d SECRETS", "BUDGET ROUTINE", "MUST TRY", "BEFORE & AFTER")
            Niche.Travel -> listOf("MUST VISIT", "BUDGET TRIP", "$d GUIDE", "HIDDEN GEMS", "FULL COST", "TOP PLACES")
            Niche.Islamic -> listOf("MUST WATCH", "$d", "EASY TO LEARN", "SHARE THIS", "BEAUTIFUL $d", "LEARN TODAY")
            Niche.Music -> listOf("EASY TUTORIAL", "$d COVER", "LEARN IN 10 MIN", "BEGINNER FRIENDLY", "LIVE VERSION")
            Niche.Business -> listOf("START TODAY", "STEP BY STEP", "$d PLAN", "BEGINNER GUIDE", "AVOID THESE MISTAKES", "GROW FASTER")
            Niche.Vlog -> listOf("MY DAY", "$d VLOG", "COME WITH ME", "REAL LIFE", "BEHIND THE SCENES")
            Niche.Comedy -> listOf("WAIT FOR END", "TRY NOT TO LAUGH", "SO FUNNY", "$d FAIL", "BEST MOMENTS")
            Niche.General -> listOf("$d GUIDE", "EASY $d", "STOP DOING THIS", "$d SECRETS", "BEGINNER TO PRO", "WATCH FIRST")
        }
        return list.map { it.uppercase().replace(Regex("\\s+"), " ").trim() }
            .filter { it.split(" ").size <= 4 && it.length <= 20 }.distinct().take(6)
    }

    /** Comment to pin (YouTube) or post first (other platforms): starts a conversation and repeats the keyword. */
    /** Keyword as typed, with fixed brand spellings ("iphone 17" -> "iPhone 17"). */
    private fun nice(keyword: String) = keyword.split(" ").joinToString(" ") { fixedCase[it.lowercase()] ?: it }

    fun pinnedComment(r: SeoResult): String {
        val kw = nice(r.keyword)
        val next = r.ideas.drop(1).take(3).joinToString(", ") { it.lowercase() }.ifBlank { "$kw tips" }
        return when (r.platform) {
            Platform.YouTube -> buildString {
                append("📌 Thanks for watching! What should I cover next about $kw?\n")
                append("Vote below 👇\n")
                append("1️⃣ ").append(r.ideas.getOrNull(1) ?: "$kw tips").append("\n")
                append("2️⃣ ").append(r.ideas.getOrNull(2) ?: "$kw for beginners").append("\n")
                append("3️⃣ Something else (tell me!)\n\n")
                append("⏱️ Jump to:\n").append(r.niche.chapters.take(4).joinToString("\n"))
                append("\n\n👍 If this helped, like & subscribe for more videos like this.")
            }
            else -> buildString {
                append("💬 Want part 2 about $kw? Comment \"YES\" 👇\n")
                append("Next ideas: $next – which one first?\n")
                append(if (r.platform == Platform.Instagram) "📌 Save this so you can find it later!" else "🔁 Share with a friend who needs this!")
            }
        }
    }

    /** A simple plan for the first seconds and the rest of the video. */
    fun script(r: SeoResult): List<String> {
        val kw = nice(r.keyword)
        val top = r.ideas.take(2).joinToString(" and ") { it.lowercase() }.ifBlank { kw }
        val first = r.titles.firstOrNull() ?: kw
        return if (r.platform == Platform.YouTube) listOf(
            "0–5 sec (hook): Show the final result first and say: \"$first – watch till the end!\"",
            "5–15 sec: Say your keyword out loud: \"Today: $kw. I'll also cover $top.\"",
            "15–30 sec: Tell viewers what they will get and ask them to subscribe.",
            "Main part: Follow the timestamps in the description, one step per chapter.",
            "Middle: Mention one common mistake – it keeps people watching.",
            "Last 20 sec: Ask a question for the comments and show your next video.",
        ) else listOf(
            "0–2 sec: Put this text on screen: \"${first.take(60)}\"",
            "2–5 sec: Show the result or the most surprising part first.",
            "Say \"$kw\" out loud – ${r.platform.label} search reads speech and on-screen text.",
            "Keep it fast: one idea per 2–3 seconds, no long intro.",
            "End: Ask a question or say \"follow for part 2\" so people comment and follow.",
            "Loop: End on a frame that matches the start so it replays.",
        )
    }
}
