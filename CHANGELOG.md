# Changelog

## 1.0.14
- New Tools tab: Title checker (score + tips + better titles), Video tags finder (paste a YouTube link), Trending topics (Google Trends by region + fresh searches per niche; tap to generate)
- Favorites: star titles, ideas, description, tags and hashtags; see them in History → Saved
- Interstitial also on each tool action (same 15 s gap)

## 1.0.13
- Question titles from real searches ("How to Make Chicken Biryani? (Step by Step)")
- Estimated CTR score shown on every title / hook
- New in the Ideas tab: thumbnail text ideas, pinned (first) comment and a video plan for the first seconds
- "Copy all SEO" button on the Titles tab
- Home: example topics to try, updated "How it works"; result score card restyled

## 1.0.12
- Banner ads at the top and bottom of every screen
- Interstitial on every Generate tap (15 s minimum gap between full-screen ads)

## 1.0.11
- Moved to the new AdMob account (pub-7604050653942088): new app ID and ad units

## 1.0.10
- Smarter SEO engine: detects the kind of video (Recipe, Gaming, Tech, Education, Fitness, Beauty, Travel, Islamic, Music, Business, Vlog, Comedy) and writes titles, hooks, hashtags and timestamps for it
- Titles and hooks are ranked by an estimated click-through score; near-duplicate titles removed; brand spellings fixed (iPhone, PUBG, AI…)
- Hashtags mix specific, niche and broad tags; empty tags like #Viral, #Trending, #FYP removed
- Shorter "Related searches" list in YouTube descriptions (avoids keyword stuffing)
- Detected niche shown on the result screen
- Our own platform icons instead of the YouTube/TikTok/Instagram/Facebook logos
- Fewer ads: interstitial on every 3rd Generate (was every Generate)
- Removed Diamonds, Diamond history and Shop

## 1.0.9
- New: Diamonds — watch 1 ad = +1 💎 (Settings → Earn Diamonds)
- New: Diamond history with date and time of every diamond
- New: Shop (coming soon)

## 1.0.8
- Unity Ads added through AdMob mediation (banner, interstitial, rewarded)
- Google Mobile Ads SDK updated to 25.4.0, Kotlin 2.2.20

## 1.0.7
- Fix: "Watch 5 ads • Unlock FREE" button in locked sections now opens PRO (taps were going to the hidden list behind it)

## 1.0.6
- Removed the "More titles / More hooks" button and its ad (rewarded interstitial no longer used)

## 1.0.5
- Fix "isn't responding" (ANR): launch splash waits at most 3 s for the app open ad (was 7 s)
- AdMob starts on a background thread; Google's OPTIMIZE_INITIALIZATION / OPTIMIZE_AD_LOADING flags on
- Native ads are cached per screen and reused instead of reloading on every tab change

## 1.0.4
- "More titles / hooks" now always adds brand-new titles at the top with a "New" badge and a message
- Reward from the "More titles" ad is applied after the ad closes; a message explains when the ad was closed early

## 1.0.3
- App open ad on launch: logo splash stays up while the ad loads (was dropped after 8 s on slow real-ad loads)

## 1.0.2
- R8 code shrinking and obfuscation for release builds
- Updated androidx.fragment (was 1.1.0 via AdMob)
- Edge-to-edge: removed deprecated status/navigation bar colours from the theme (enableEdgeToEdge handles them)

## 1.0.1
- Targets Android 16 (API 36), required by Google Play

## 1.0.0
- SEO titles/hooks, description/caption, tags/keywords and hashtags for YouTube, TikTok, Instagram and Facebook
- Free: 5 generations a day, Basic SEO (50–60/100)
- PRO free for 5 hours after watching 5 rewarded ads: unlimited generations, 100/100 SEO
- Blurred PRO preview in every result tab
- AdMob: app open, banner, interstitial, rewarded, rewarded interstitial, native

