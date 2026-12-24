package com.syedtechdevelopers.tuberankseo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.syedtechdevelopers.tuberankseo.AppViewModel
import com.syedtechdevelopers.tuberankseo.ads.Ads
import com.syedtechdevelopers.tuberankseo.ads.NativeAdCard
import com.syedtechdevelopers.tuberankseo.data.Niche
import java.text.NumberFormat

/** Title checker, competitor tags and trending topics. */
@Composable
fun ToolsScreen(vm: AppViewModel) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text(
            "Tools", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.statusBarsPadding().padding(start = 20.dp, top = 18.dp, bottom = 4.dp),
        )
        Text("Check titles, see a video's tags and find trending topics", color = C.muted, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 20.dp))
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            TitleCheckerCard(vm)
            CompetitorCard(vm)
            NativeAdCard(slot = "tools")
            TrendsCard(vm)
            Text(
                "Scores are estimates. Not affiliated with YouTube, Google, TikTok or Meta.",
                color = C.muted, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}

@Composable
private fun Field(value: String, onChange: (String) -> Unit, hint: String, onDone: () -> Unit) {
    val focus = LocalFocusManager.current
    OutlinedTextField(
        value = value,
        onValueChange = { if (it.length <= 150) onChange(it) },
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(hint, maxLines = 1) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { focus.clearFocus(); onDone() }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = C.red, unfocusedBorderColor = C.line,
            focusedContainerColor = C.card2, unfocusedContainerColor = C.card2,
        ),
    )
}

@Composable
private fun Header(emoji: String, title: String, sub: String) {
    Text("$emoji $title", fontWeight = FontWeight.Bold, fontSize = 17.sp)
    Text(sub, color = C.muted, fontSize = 13.sp)
    Spacer(Modifier.height(10.dp))
}

@Composable
fun StarButton(vm: AppViewModel, type: String, text: String) {
    val ctx = LocalContext.current
    val saved = vm.isFavorite(text)
    Box(
        Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (saved) C.yellow.copy(alpha = 0.2f) else C.card2)
            .clickable {
                val now = vm.toggleFavorite(type, text)
                android.widget.Toast.makeText(ctx, if (now) "Saved ⭐" else "Removed", android.widget.Toast.LENGTH_SHORT).show()
            }
            .padding(horizontal = 10.dp, vertical = 7.dp),
    ) { Text(if (saved) "★" else "☆", color = if (saved) C.yellow else C.muted, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
}

@Composable
private fun TitleCheckerCard(vm: AppViewModel) {
    val ctx = LocalContext.current
    val focus = LocalFocusManager.current
    val run = {
        focus.clearFocus()
        if (vm.checkTitle.isNotBlank()) {
            vm.runTitleCheck()
            Ads.onGenerate(ctx.findActivity()) { }
        }
    }
    Card {
        Header("✍️", "Title checker", "Paste your title – get a score and tips (for ${vm.platform.label})")
        Field(vm.checkTitle, { vm.checkTitle = it }, "Your video title", run)
        Spacer(Modifier.height(8.dp))
        Field(vm.checkKeyword, { vm.checkKeyword = it }, "Main keyword (optional)", run)
        Spacer(Modifier.height(12.dp))
        GradientButton("✅ Check title", enabled = vm.checkTitle.isNotBlank(), onClick = run)
        vm.titleReport?.let { r ->
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val color = if (r.score >= 85) C.green else if (r.score >= 60) C.yellow else C.red
                Box(
                    Modifier.size(54.dp).clip(CircleShape).background(color.copy(alpha = 0.15f)).border(2.dp, color, CircleShape),
                    contentAlignment = Alignment.Center,
                ) { Text("${r.score}", color = color, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        when {
                            r.score >= 85 -> "Great title!"
                            r.score >= 60 -> "Good – a few fixes will help"
                            else -> "Needs work"
                        },
                        fontWeight = FontWeight.Bold,
                    )
                    Text("${r.checks.count { it.ok }}/${r.checks.size} checks passed", color = C.muted, fontSize = 12.sp)
                }
                StarButton(vm, "Title", r.title)
            }
            Spacer(Modifier.height(8.dp))
            r.checks.forEach { c ->
                Row(Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.Top) {
                    Text(if (c.ok) "✅" else "❌", fontSize = 13.sp)
                    Spacer(Modifier.width(8.dp))
                    Text(c.text, fontSize = 13.sp, color = if (c.ok) C.green else C.red)
                }
            }
            if (r.better.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text("💡 Try these instead", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                r.better.forEach { t ->
                    Row(
                        Modifier.fillMaxWidth().padding(top = 6.dp).clip(RoundedCornerShape(12.dp)).background(C.card2)
                            .clickable { ctx.copy("Title", t) }.padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(t, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        StarButton(vm, "Title", t)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompetitorCard(vm: AppViewModel) {
    val ctx = LocalContext.current
    val focus = LocalFocusManager.current
    val run = {
        focus.clearFocus()
        if (vm.videoLink.isNotBlank()) {
            vm.loadVideoTags()
            Ads.onGenerate(ctx.findActivity()) { }
        }
    }
    Card {
        Header("🔍", "Video tags finder", "Paste any YouTube video link to see its tags")
        Field(vm.videoLink, { vm.videoLink = it }, "https://youtu.be/…", run)
        Spacer(Modifier.height(12.dp))
        GradientButton(if (vm.videoLoading) "Loading…" else "🏷️ Get tags", enabled = vm.videoLink.isNotBlank() && !vm.videoLoading, onClick = run)
        if (vm.videoLoading) {
            Spacer(Modifier.height(12.dp))
            CircularProgressIndicator(color = C.red, modifier = Modifier.size(28.dp).align(Alignment.CenterHorizontally))
        }
        vm.videoError?.let {
            Spacer(Modifier.height(10.dp))
            Text("⚠️ $it", color = C.red, fontSize = 13.sp)
        }
        vm.video?.let { v ->
            Spacer(Modifier.height(12.dp))
            Text(v.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(
                "${v.channel} • ${NumberFormat.getIntegerInstance().format(v.views)} views",
                color = C.muted, fontSize = 12.sp,
            )
            Spacer(Modifier.height(10.dp))
            if (v.tags.isEmpty()) {
                Text("This video has no public tags. Use its title words as keywords instead.", color = C.muted, fontSize = 13.sp)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${v.tags.size} tags • ${v.tags.joinToString(", ").length} characters", color = C.muted, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    StarButton(vm, "Tags", v.tags.joinToString(", "))
                    Spacer(Modifier.width(6.dp))
                    Box(
                        Modifier.clip(RoundedCornerShape(10.dp)).background(C.red.copy(alpha = 0.16f))
                            .clickable { ctx.copy("Tags", v.tags.joinToString(", ")) }.padding(horizontal = 12.dp, vertical = 7.dp),
                    ) { Text("Copy all", color = C.red, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                }
                Spacer(Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    v.tags.forEach { t ->
                        Box(
                            Modifier.clip(RoundedCornerShape(50)).background(C.card2).clickable { ctx.copy("Tag", t) }
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                        ) { Text(t, fontSize = 13.sp) }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("💡 Use only the tags that match YOUR video. Never copy another channel's name.", color = C.muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun TrendsCard(vm: AppViewModel) {
    val ctx = LocalContext.current
    fun pick(n: Niche?) {
        vm.loadTrends(n)
        Ads.onGenerate(ctx.findActivity()) { }
    }
    Card {
        Header("🔥", "Trending topics", "Tap a topic to make SEO for it")
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val all = listOf<Niche?>(null) + Niche.entries.filter { it != Niche.General }
            all.forEach { n ->
                val sel = vm.trendsLoaded && vm.trendNiche == n
                Box(
                    Modifier.clip(RoundedCornerShape(50)).background(if (sel) C.red else C.card2).clickable { pick(n) }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                ) { Text(n?.label ?: "📈 Today in ${REGIONS.firstOrNull { it.first == vm.country }?.second ?: "your region"}", fontSize = 13.sp, maxLines = 1) }
            }
        }
        Spacer(Modifier.height(12.dp))
        when {
            vm.trendsLoading -> CircularProgressIndicator(color = C.red, modifier = Modifier.size(28.dp).align(Alignment.CenterHorizontally))
            !vm.trendsLoaded -> GradientButton("🔥 Show trending now", onClick = { pick(null) })
            else -> {
                val items: List<Pair<String, String>> =
                    if (vm.trendNiche == null) vm.dailyTrends.map { it.title to it.traffic } else vm.nicheTrends.map { it to "" }
                if (items.isEmpty()) {
                    Text("Nothing found. Check your internet and try again.", color = C.muted, fontSize = 13.sp)
                } else {
                    items.take(20).forEachIndexed { i, (t, traffic) ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(12.dp)).background(C.card2)
                                .clickable { vm.useTopic(t) }.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("${i + 1}", color = C.red, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.width(26.dp))
                            Text(t, fontSize = 14.sp, modifier = Modifier.weight(1f), maxLines = 2)
                            if (traffic.isNotEmpty()) Text(traffic, color = C.muted, fontSize = 11.sp)
                            Text("  ›", color = C.muted)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (vm.trendNiche == null) "Source: Google Trends – today's top searches." else "Fresh video searches for ${vm.trendNiche?.label}.",
                        color = C.muted, fontSize = 11.sp,
                    )
                }
            }
        }
    }
}
