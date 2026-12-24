package com.syedtechdevelopers.tuberankseo

import com.syedtechdevelopers.tuberankseo.data.TitleChecker
import com.syedtechdevelopers.tuberankseo.data.Trends
import com.syedtechdevelopers.tuberankseo.data.VideoTags
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Title checker, video tags parser and Google Trends feed parser. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ToolsTest {
    companion object {
        const val SAMPLE_HTML = """<html><script>var ytInitialPlayerResponse = {"playabilityStatus":{"status":"OK"},"videoDetails":{"videoId":"dQw4w9WgXcQ","title":"Easy Chicken Biryani {Restaurant Style}","lengthSeconds":"600","keywords":["chicken biryani","biryani recipe","easy biryani","dum biryani"],"channelId":"UC1","shortDescription":"Line \"one\"\nLine two","viewCount":"1234567","author":"Cooking Channel"},"other":1};</script></html>"""
        const val SAMPLE_RSS = """<?xml version="1.0"?><rss><channel><title>Daily Search Trends</title><item><title>Pakistan vs Australia</title><ht:approx_traffic>200K+</ht:approx_traffic></item><item><title><![CDATA[Eid &amp; Holidays]]></title><ht:approx_traffic>50K+</ht:approx_traffic></item><item><title>iPhone 18</title><ht:approx_traffic>20K+</ht:approx_traffic></item></channel></rss>"""
    }

    @Test
    fun titleChecker() {
        val good = TitleChecker.check("How to Make Chicken Biryani at Home (Easy Recipe 2026)", "chicken biryani")
        val bad = TitleChecker.check("BIRYANI BEST RECIPE 100% GUARANTEED!!!", "")
        val short = TitleChecker.check("my vlog", "vlog")
        assertTrue("good ${good.score}", good.score >= 90)
        assertTrue("bad ${bad.score}", bad.score < 60)
        assertTrue("short ${short.score}", short.score < 50)
        assertTrue("better ideas", short.better.isNotEmpty())
    }

    @Test
    fun videoIdAndTags() {
        for (l in listOf("https://youtu.be/dQw4w9WgXcQ?si=x", "https://www.youtube.com/watch?v=dQw4w9WgXcQ&t=1", "https://youtube.com/shorts/dQw4w9WgXcQ", "dQw4w9WgXcQ")) {
            assertTrue(l, VideoTags.videoId(l) == "dQw4w9WgXcQ")
        }
        assertTrue(VideoTags.videoId("hello") == null)
        val v = VideoTags.parse(SAMPLE_HTML)!!
        assertTrue(v.title, v.title == "Easy Chicken Biryani {Restaurant Style}")
        assertTrue(v.tags.size == 4 && v.views == 1234567L && v.channel == "Cooking Channel")
    }

    @Test
    fun trendsFeed() {
        val t = Trends.parseRss(SAMPLE_RSS)
        assertTrue("$t", t.size == 3 && t[0].title == "Pakistan vs Australia" && t[0].traffic == "200K+" && t[1].title == "Eid & Holidays")
    }
}
