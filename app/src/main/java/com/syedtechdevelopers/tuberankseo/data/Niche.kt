package com.syedtechdevelopers.tuberankseo.data

/**
 * The kind of video a keyword is about. Detected from the keyword and the live search phrases,
 * then used to pick titles, hooks, hashtags and timestamps that fit (a recipe gets recipe titles,
 * a game gets gameplay titles, and so on).
 *
 * [words] are matched against single words; [phrases] against the whole text.
 * [broad] are wide hashtags/tags for the niche, best first (no "#").
 * [chapters] are the default YouTube timestamps for this kind of video.
 */
enum class Niche(
    val label: String,
    val words: Set<String>,
    val phrases: List<String>,
    val broad: List<String>,
    val chapters: List<String>,
) {
    Recipe(
        "Recipe & Food",
        setOf(
            "recipe", "recipes", "cooking", "cook", "food", "biryani", "karahi", "cake", "chicken", "masala", "pizza",
            "kitchen", "bake", "baking", "dish", "curry", "nihari", "haleem", "pulao", "roti", "paratha", "dessert",
            "chai", "tea", "coffee", "salad", "soup", "kabab", "kebab", "burger", "pasta", "breakfast", "dinner",
            "lunch", "snack", "snacks", "iftar", "sehri", "korma", "qorma", "keema", "daal", "dal", "sabzi", "halwa",
            "kheer", "samosa", "pakora", "pakoray", "sandwich", "fries", "shawarma", "tikka", "mutton", "beef", "fish",
        ),
        listOf("street food", "how to make"),
        listOf("Cooking", "Recipe", "FoodLover", "HomeCooking", "EasyRecipe", "Foodie"),
        listOf("00:00 Intro", "00:20 Ingredients", "01:30 Preparation", "03:00 Cooking step by step", "07:00 Tips for a perfect result", "08:30 Serving & tasting"),
    ),
    Gaming(
        "Gaming",
        setOf(
            "game", "games", "gaming", "gameplay", "pubg", "freefire", "minecraft", "gta", "fortnite", "roblox", "cod",
            "valorant", "bgmi", "walkthrough", "esports", "montage", "clutch", "headshot", "sensitivity", "rank",
            "ranked", "noob", "gamer", "efootball", "fifa", "ludo", "clash",
        ),
        listOf("free fire", "call of duty", "clash of clans"),
        listOf("Gaming", "Gameplay", "Gamer", "MobileGaming", "GamingCommunity", "GamingVideos"),
        listOf("00:00 Intro", "00:30 Settings & setup", "01:30 Gameplay", "05:00 Best moments", "07:00 Pro tips", "08:30 Outro"),
    ),
    Tech(
        "Tech & Gadgets",
        setOf(
            "phone", "mobile", "iphone", "samsung", "android", "laptop", "pc", "review", "unboxing", "camera", "tech",
            "gadget", "gadgets", "app", "apps", "settings", "wifi", "battery", "charger", "earbuds", "smartwatch", "ai",
            "chatgpt", "software", "computer", "xiaomi", "redmi", "infinix", "tecno", "oppo", "vivo", "realme", "pixel",
            "windows", "ios", "macbook", "tablet", "ipad", "router",
        ),
        listOf("hidden features"),
        listOf("Tech", "TechReview", "Gadgets", "Smartphone", "TechTips", "Technology"),
        listOf("00:00 Intro", "00:30 Overview", "01:30 Design & build", "03:00 Features", "05:00 Performance", "07:00 Pros & cons", "08:30 Final verdict"),
    ),
    Education(
        "Education",
        setOf(
            "tutorial", "learn", "learning", "course", "class", "lecture", "exam", "study", "math", "maths", "english",
            "physics", "chemistry", "biology", "coding", "programming", "python", "java", "excel", "mdcat", "ecat",
            "css", "matric", "grammar", "lesson", "ielts", "science", "history", "notes", "quiz", "board", "university",
        ),
        listOf("step by step", "for beginners"),
        listOf("Education", "Learning", "StudyTips", "Tutorial", "LearnOnline", "Students"),
        listOf("00:00 Intro", "00:30 What you will learn", "01:30 Basics", "03:00 Step by step explanation", "06:00 Examples", "08:00 Common mistakes", "09:00 Summary"),
    ),
    Fitness(
        "Fitness & Health",
        setOf(
            "workout", "gym", "exercise", "exercises", "fitness", "yoga", "weight", "fat", "abs", "muscle", "diet",
            "cardio", "pushup", "pushups", "running", "health", "healthy", "stretching", "belly", "loss", "gain",
        ),
        listOf("weight loss", "home workout"),
        listOf("Fitness", "Workout", "HealthyLifestyle", "HomeWorkout", "FitnessMotivation", "Health"),
        listOf("00:00 Intro", "00:30 Warm-up", "02:00 Workout", "07:00 Cool-down", "08:00 Tips & mistakes to avoid"),
    ),
    Beauty(
        "Beauty & Fashion",
        setOf(
            "makeup", "skincare", "hair", "hairstyle", "hairstyles", "mehndi", "henna", "nail", "nails", "fashion",
            "outfit", "outfits", "dress", "beauty", "glow", "facial", "lipstick", "bridal", "eyeliner", "skin",
        ),
        listOf("glow up"),
        listOf("Beauty", "Makeup", "Skincare", "Fashion", "BeautyTips", "Style"),
        listOf("00:00 Intro", "00:30 What you need", "01:30 Step by step", "06:00 Final look", "07:00 Tips & mistakes to avoid"),
    ),
    Travel(
        "Travel",
        setOf(
            "travel", "tour", "trip", "hunza", "swat", "murree", "naran", "skardu", "beach", "hotel", "flight", "visa",
            "places", "tourism", "kashmir", "dubai", "istanbul", "lahore", "karachi", "islamabad", "mountains", "lake",
        ),
        listOf("places to visit", "road trip"),
        listOf("Travel", "TravelVlog", "Explore", "TravelGuide", "Wanderlust", "Tourism"),
        listOf("00:00 Intro", "00:30 How to get there", "02:00 Best places to visit", "05:00 Food & stay", "07:00 Budget & tips", "08:30 Final thoughts"),
    ),
    Islamic(
        "Islamic",
        setOf(
            "quran", "naat", "islamic", "islam", "dua", "namaz", "salah", "ramadan", "ramzan", "hadees", "hadith",
            "tilawat", "surah", "eid", "umrah", "hajj", "bayan", "durood", "allah", "kalma", "wazifa", "azan", "muharram",
        ),
        listOf("surah yaseen", "ayatul kursi"),
        listOf("Islam", "Quran", "IslamicVideo", "Deen", "Muslim", "Islamic"),
        listOf("00:00 Intro", "00:30 Introduction & importance", "02:00 Main part", "06:00 Explanation", "08:00 Dua & conclusion"),
    ),
    Music(
        "Music",
        setOf(
            "song", "songs", "music", "cover", "guitar", "piano", "singing", "lyrics", "beat", "beats", "rap",
            "remix", "qawwali", "ghazal", "karaoke", "instrumental", "violin", "flute", "tabla", "drums",
        ),
        listOf("slowed reverb"),
        listOf("Music", "Cover", "Singing", "NewMusic", "MusicLover", "Musician"),
        listOf("00:00 Intro", "00:20 Performance", "04:00 Behind the music", "05:30 Outro"),
    ),
    Business(
        "Business & Money",
        setOf(
            "business", "freelancing", "fiverr", "upwork", "marketing", "seo", "investment", "invest", "dropshipping",
            "startup", "ecommerce", "shopify", "daraz", "sales", "income", "salary", "career", "job", "jobs", "resume",
            "affiliate", "branding",
        ),
        listOf("online earning", "online business", "digital marketing"),
        listOf("Business", "Freelancing", "OnlineBusiness", "Marketing", "SmallBusiness", "Entrepreneur"),
        listOf("00:00 Intro", "00:30 What it is", "02:00 How to start", "04:00 Step by step plan", "07:00 Mistakes to avoid", "08:30 Final tips"),
    ),
    Vlog(
        "Vlog & Lifestyle",
        setOf("vlog", "vlogs", "daily", "routine", "family", "life", "wedding", "shopping", "lifestyle", "home", "morning", "night"),
        listOf("day in my life", "a day in"),
        listOf("Vlog", "DailyVlog", "DayInMyLife", "Lifestyle", "FamilyVlog", "VlogLife"),
        listOf("00:00 Intro", "00:30 Morning", "03:00 The main event", "06:00 Best moments", "08:00 Wrap-up"),
    ),
    Comedy(
        "Comedy",
        setOf("funny", "comedy", "prank", "pranks", "meme", "memes", "joke", "jokes", "fun", "roast", "parody", "laugh"),
        listOf("try not to laugh"),
        listOf("Comedy", "Funny", "Entertainment", "FunnyVideo", "Laugh", "Fun"),
        listOf("00:00 Intro", "00:20 Part 1", "03:00 Part 2", "06:00 Best moment", "07:30 Outro"),
    ),
    General(
        "General",
        emptySet(),
        emptyList(),
        listOf("HowTo", "Tips", "Guide", "LearnSomethingNew", "Ideas", "Explained"),
        listOf("00:00 Intro", "00:30 What is it?", "01:30 What you need", "02:30 Step by step", "05:00 Pro tips", "07:00 Common mistakes", "08:30 Final result & conclusion"),
    ),
    ;

    companion object {
        /**
         * Picks the niche whose words appear most in the keyword (counted ×3) and the
         * top search phrases (×1). Returns [General] when nothing matches.
         */
        fun detect(keyword: String, phrases: List<String>): Niche {
            val kw = keyword.lowercase()
            val kwWords = kw.split(Regex("[^\\p{L}\\p{N}]+")).filter { it.isNotBlank() }.toSet()
            val top = phrases.take(20).map { it.lowercase() }
            var best = General
            var bestScore = 0
            for (n in entries) {
                if (n == General) continue
                var s = kwWords.count { it in n.words } * 3 + n.phrases.count { it in kw } * 3
                for (p in top) {
                    val w = p.split(" ").toSet()
                    s += w.count { it !in kwWords && it in n.words } + n.phrases.count { it in p && it !in kw }
                }
                if (s > bestScore) {
                    best = n; bestScore = s
                }
            }
            return best
        }
    }
}
