package com.syedtechdevelopers.tuberankseo.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.syedtechdevelopers.tuberankseo.AppViewModel
import com.syedtechdevelopers.tuberankseo.ads.Ads
import com.syedtechdevelopers.tuberankseo.ads.NativeAdCard
import com.syedtechdevelopers.tuberankseo.data.Platform
import com.syedtechdevelopers.tuberankseo.data.SeoEngine
import com.syedtechdevelopers.tuberankseo.data.SeoResult
import kotlinx.coroutines.delay

fun Context.copy(label: String, text: String) {
    val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(this, "$label copied", Toast.LENGTH_SHORT).show()
}

fun Context.shareText(text: String) {
    Ads.suppressNextReturn()
    val i = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }
    runCatching { startActivity(Intent.createChooser(i, "Share")) }
}


@Composable
fun ResultScreen(vm: AppViewModel) {
    BackHandler { vm.showResult = false }
    val ctx = LocalContext.current
    val r = vm.result
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(C.bg)
                .statusBarsPadding()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { vm.showResult = false }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            androidx.compose.foundation.Image(
                androidx.compose.ui.res.painterResource((r?.platform ?: vm.platform).icon()), null,
                Modifier.padding(end = 10.dp).size(26.dp),
            )
            Column(Modifier.weight(1f)) {
                Text(
                    vm.keyword.ifBlank { r?.keyword.orEmpty() },
                    fontWeight = FontWeight.Bold, fontSize = 18.sp, maxLines = 1,
                )
                // The kind of video we detected – titles, hashtags and timestamps are made for it.
                if (r != null && !vm.loading && r.niche != com.syedtechdevelopers.tuberankseo.data.Niche.General) {
                    Text("🎯 ${r.niche.label}", color = C.muted, fontSize = 12.sp, maxLines = 1)
                }
            }
            if (r != null) {
                IconButton(onClick = { ctx.shareText(allText(if (r.pro || vm.isPro) r else SeoEngine.basic(r))) }) { Icon(Icons.Filled.Share, "Share all") }
            }
        }
        if (r == null || vm.loading) {
            Loading()
        } else {
            Results(vm, r)
        }
    }
}

private fun tips(p: Platform) = when (p) {
    Platform.YouTube -> listOf(
        "Say your main keyword in the first 15 seconds of the video.",
        "Use the keyword in your thumbnail text and file name.",
        "Add chapters (timestamps) – they appear in search results.",
        "Reply to comments in the first hour to boost engagement.",
        "Put the video in a playlist with the keyword in its name.",
    )
    Platform.TikTok -> listOf(
        "Hook viewers in the first 2 seconds – use one of the hooks as on-screen text.",
        "Say your keyword out loud: TikTok reads speech for search.",
        "Use a trending sound that fits your niche.",
        "Keep it short and loopable to raise completion rate.",
        "Reply to comments with video replies.",
    )
    Platform.Instagram -> listOf(
        "Put the keyword in the first line of the caption and in your on-screen text.",
        "Use only your 5 most relevant hashtags.",
        "Add alt text with the keyword when posting a photo or carousel.",
        "Ask people to save and share – saves and shares boost reach.",
        "Post reels with trending audio and a strong cover image.",
    )
    Platform.Facebook -> listOf(
        "Keep the key message in the first 80 characters, before \"See more\".",
        "Upload videos natively instead of posting links.",
        "Ask a question to get comments.",
        "Share to relevant groups (follow their rules).",
        "Post Reels – they get extra reach on Facebook.",
    )
}

private fun allText(r: SeoResult) = buildString {
    append("${r.platform.headlineName.dropLast(1).uppercase()}:\n").append(r.titles.first())
    append("\n\n${r.platform.textName.uppercase()}:\n").append(r.description)
    append("\n\n${r.platform.keywordsName.uppercase()}:\n").append(r.tagsText)
    append("\n\nHASHTAGS:\n").append(r.hashtagsText)
}

@Composable
private fun Loading() {
    val steps = listOf(
        "Reading live search suggestions…",
        "Finding high-ranking keywords…",
        "Writing titles & description…",
        "Building tags & hashtags…",
    )
    var i by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1200); i = (i + 1) % steps.size
        }
    }
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(color = C.red, strokeWidth = 5.dp, modifier = Modifier.size(56.dp))
        Spacer(Modifier.height(20.dp))
        Text(steps[i], color = C.muted)
    }
}

@Composable
private fun Results(vm: AppViewModel, full: SeoResult) {
    val ctx = LocalContext.current
    // Results made during PRO (or while PRO is active) show everything; otherwise the Basic view,
    // with the full PRO version blurred underneath each tab.
    val unlocked = full.pro || vm.isPro
    val r = if (unlocked) full.copy(pro = true) else SeoEngine.basic(full)
    val lockedFull = full.copy(pro = true)
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val p = r.platform
    val tabs = listOf(p.headlineName, p.textName, p.keywordsName, "Hashtags", "Ideas", "SEO Check")
    val scroll = rememberScrollState()

    Column(Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = tab,
            edgePadding = 12.dp,
            containerColor = C.bg,
            contentColor = C.text,
            divider = {},
            indicator = { pos ->
                TabRowDefaults.SecondaryIndicator(Modifier.tabIndicatorOffset(pos[tab]), color = C.red)
            },
        ) {
            tabs.forEachIndexed { i, t ->
                Tab(selected = tab == i, onClick = { tab = i }, text = {
                    Text(t, fontWeight = if (tab == i) FontWeight.Bold else FontWeight.Normal, color = if (tab == i) C.text else C.muted)
                })
            }
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(scroll)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Score + plan scroll away with the results, so locked PRO content shows on the first screen.
            ScoreCard(r)
            if (!r.pro) PlanCard(vm, compact = true)
            when (tab) {
                0 -> {
                    r.titles.forEachIndexed { i, t ->
                        val badge = if (i == 0) "Best" else null
                        CopyRow(t, "${t.length}/${p.headlineMax}", badge, SeoEngine.titleScore(t, r.keyword, p.headlineMax), vm, "Title") { ctx.copy(p.headlineName.dropLast(1), t) }
                        if (i == 3) NativeAdCard(slot = "results")
                    }
                    CopyAllButton { ctx.copy("All SEO", allText(r)) }
                    if (!unlocked) LockedPreview(vm, "${full.titles.size} PRO ${p.headlineName.lowercase()}") {
                        full.titles.drop(3).take(6).forEach { t -> CopyRow(t, "${t.length}/${p.headlineMax}", null) {} }
                    }
                }

                1 -> {
                    Card {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${r.description.length}/${p.textMax} characters", color = C.muted, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            StarButton(vm, p.textName, r.description)
                            Spacer(Modifier.width(6.dp))
                            SmallCopy { ctx.copy(p.textName, r.description) }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(r.description, fontSize = 14.sp, lineHeight = 20.sp)
                    }
                    if (!unlocked) LockedPreview(vm, "Full ${p.textName.lowercase()} (${full.description.length} characters)") {
                        Card { Text(full.description, fontSize = 14.sp, lineHeight = 20.sp, maxLines = 18) }
                    }
                    NativeAdCard(slot = "results")
                }

                2 -> {
                    Card {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                if (p == Platform.YouTube) "${r.tags.size} tags • ${r.tagsChars}/500 characters" else "${r.tags.size} search keywords",
                                color = C.muted, fontSize = 12.sp, modifier = Modifier.weight(1f),
                            )
                            StarButton(vm, p.keywordsName, r.tagsText)
                            Spacer(Modifier.width(6.dp))
                            SmallCopy { ctx.copy(p.keywordsName, r.tagsText) }
                        }
                        Spacer(Modifier.height(10.dp))
                        Chips(r.tags) { ctx.copy("Tag", it) }
                    }
                    if (!unlocked) LockedPreview(vm, if (p == Platform.YouTube) "${full.tags.size} PRO tags (${full.tagsChars}/500)" else "${full.tags.size} PRO keywords") {
                        Card { Chips(full.tags) {} }
                    }
                    Hint(
                        if (p == Platform.YouTube) "Paste all tags in the Tags box of your video. Remove any other channel or brand name that is not in your video."
                        else "${p.label} search reads your caption, on-screen text and what you say. Use these keywords in all three.",
                    )
                    NativeAdCard(slot = "results")
                }

                3 -> {
                    Card {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${r.hashtags.size} hashtags", color = C.muted, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            StarButton(vm, "Hashtags", r.hashtagsText)
                            Spacer(Modifier.width(6.dp))
                            SmallCopy { ctx.copy("Hashtags", r.hashtagsText) }
                        }
                        Spacer(Modifier.height(10.dp))
                        Chips(r.hashtags) { ctx.copy("Hashtag", it) }
                    }
                    if (!unlocked && full.hashtags.size > r.hashtags.size) LockedPreview(vm, "${full.hashtags.size} PRO hashtags") {
                        Card { Chips(full.hashtags) {} }
                    }
                    Hint(
                        when (p) {
                            Platform.YouTube -> "The first 3 hashtags appear above your video title. Never use more than 15."
                            Platform.Instagram -> "Instagram allows only 5 hashtags per post or reel."
                            else -> "3–5 focused hashtags work better than many generic ones."
                        },
                    )
                    NativeAdCard(slot = "results")
                }

                4 -> Ideas(vm, r, full, unlocked)

                5 -> {
                    Card {
                        Text("SEO checklist – ${r.optimization}% done", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        r.checklist().forEach { c ->
                            Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.Top) {
                                Text(if (c.ok) "✅" else "❌")
                                Spacer(Modifier.width(10.dp))
                                Text(c.text, fontSize = 14.sp, color = if (c.ok) C.green else C.red)
                            }
                        }
                    }
                    if (!unlocked) LockedPreview(vm, "PRO checklist – ${lockedFull.optimization}/100") {
                        Card {
                            lockedFull.checklist().forEach { c -> Text("✅ ${c.text}", fontSize = 14.sp, color = C.green, modifier = Modifier.padding(vertical = 4.dp)) }
                        }
                    }
                    Card {
                        Text("Pro tips to rank higher", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        tips(p).forEach { Text("• $it", color = C.muted, fontSize = 14.sp, modifier = Modifier.padding(vertical = 3.dp)) }
                    }
                    NativeAdCard(slot = "results")
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }

}

@Composable
private fun Ideas(vm: AppViewModel, r: SeoResult, full: SeoResult, unlocked: Boolean) {
    val ctx = LocalContext.current
    Extras(vm, full, unlocked)
    Text("💡 Video ideas & long-tail keywords", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp, start = 4.dp))
    if (!unlocked) {
        r.ideas.take(3).forEach { CopyRow(it, null, null) { ctx.copy("Keyword", it) } }
        LockedPreview(vm, "${full.ideas.size} video ideas & long-tail keywords") {
            full.ideas.drop(3).take(8).forEach { CopyRow(it, null, null) {} }
        }
        NativeAdCard(slot = "results")
    } else {
        r.ideas.forEachIndexed { i, s ->
            CopyRow(s, null, null, null, vm, "Idea") { ctx.copy("Keyword", s) }
            if (i == 5) NativeAdCard(slot = "results")
        }
    }
}

/** Thumbnail text, pinned comment and a short video plan (PRO shows all). */
@Composable
private fun Extras(vm: AppViewModel, full: SeoResult, unlocked: Boolean) {
    val ctx = LocalContext.current
    val thumbs = full.thumbnailTexts
    Card {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("🖼️ Thumbnail text", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("Tap to copy", color = C.muted, fontSize = 12.sp)
        }
        Spacer(Modifier.height(10.dp))
        Chips(if (unlocked) thumbs else thumbs.take(2)) { ctx.copy("Thumbnail text", it) }
        Spacer(Modifier.height(8.dp))
        Text("Big, bold, 2–4 words. Don't repeat the title word for word.", color = C.muted, fontSize = 12.sp)
    }
    if (unlocked) {
        Card {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (full.platform == Platform.YouTube) "📌 Pinned comment" else "📌 First comment", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                SmallCopy { ctx.copy("Comment", full.pinnedComment) }
            }
            Spacer(Modifier.height(8.dp))
            Text(full.pinnedComment, fontSize = 14.sp, lineHeight = 20.sp)
        }
        Card {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🎬 Video plan", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                SmallCopy { ctx.copy("Video plan", full.script.joinToString("\n") { "• $it" }) }
            }
            Spacer(Modifier.height(8.dp))
            full.script.forEach { Text("• $it", fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.padding(vertical = 3.dp)) }
        }
    } else {
        LockedPreview(vm, "Pinned comment & video plan") {
            Card {
                Text(full.pinnedComment, fontSize = 14.sp, lineHeight = 20.sp, maxLines = 8)
                Spacer(Modifier.height(8.dp))
                full.script.take(3).forEach { Text("• $it", fontSize = 14.sp) }
            }
        }
    }
}

@Composable
private fun CopyAllButton(onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.horizontalGradient(listOf(C.red, C.red.copy(alpha = 0.75f))))
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp),
        contentAlignment = Alignment.Center,
    ) { Text("📋 Copy all SEO", color = androidx.compose.ui.graphics.Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1) }
}

/** Green with border for the best values, red for the rest. */
@Composable
fun ScorePill(text: String, good: Boolean) {
    val c = if (good) C.green else C.red
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(c.copy(alpha = 0.16f))
            .border(1.dp, c, RoundedCornerShape(50))
            .padding(horizontal = 9.dp, vertical = 3.dp),
    ) { Text(text, color = c, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1) }
}

@Composable
private fun ScoreCard(r: SeoResult) {
    val score = r.optimization
    val anim by animateFloatAsState(score / 100f, tween(900), label = "score")
    val good = score >= 80
    val color = if (good) C.green else C.red
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.22f), C.card, C.card)))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.12f))
                .border(1.5.dp, color.copy(alpha = 0.7f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.fillMaxSize().padding(4.dp)) {
                val sw = 4.dp.toPx()
                val s = Size(size.width - sw, size.height - sw)
                val o = Offset(sw / 2, sw / 2)
                drawArc(C.card2, -90f, 360f, false, o, s, style = Stroke(sw))
                drawArc(color, -90f, 360f * anim, false, o, s, style = Stroke(sw, cap = StrokeCap.Round))
            }
            Text("$score", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = color)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("SEO $score/100", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.width(6.dp))
                ScorePill(if (r.pro) "👑 PRO" else "Basic", r.pro)
            }
            Spacer(Modifier.height(3.dp))
            Text(
                if (!r.online) "Offline – connect for live data"
                else "Search ${r.volume} • Competition ${r.competition}",
                color = C.muted, fontSize = 11.sp, maxLines = 1,
            )
        }
    }
}

@Composable
private fun CopyRow(
    text: String, meta: String?, badge: String?, score: Int? = null,
    vm: AppViewModel? = null, favType: String? = null, onCopy: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(C.card)
            .clickable(onClick = onCopy)
            .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(text, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            if (meta != null || badge != null) {
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    badge?.let { ScorePill(it, true) }
                    score?.let { ScorePill("CTR $it", it >= 75) }
                    meta?.let { Text(it, color = C.muted, fontSize = 12.sp) }
                }
            }
        }
        if (vm != null && favType != null) {
            StarButton(vm, favType, text)
            Spacer(Modifier.width(6.dp))
        }
        SmallCopy(onCopy)
    }
}

@Composable
private fun SmallCopy(onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(C.red.copy(alpha = 0.16f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) { Text("Copy", color = C.red, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Chips(items: List<String>, onTap: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach {
            Box(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(C.card2)
                    .clickable { onTap(it) }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
            ) { Text(it, fontSize = 13.sp) }
        }
    }
}

@Composable
private fun Hint(text: String) {
    Text("💡 $text", color = C.muted, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 4.dp))
}


