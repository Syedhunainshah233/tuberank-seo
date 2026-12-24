# TubeRank SEO – project guide

Android app by **SyedTechdevelopers** (Syed Muhammad Hunain) that generates SEO metadata for
**YouTube, TikTok, Instagram and Facebook**: titles/hooks, description/caption, tags/keywords,
hashtags, an SEO score out of 100, a checklist and video ideas. Free to use, monetised with ads.

- Repo: https://github.com/Syedhunainshah233/tuberank-seo
- Package name: `com.syedtechdevelopers.tuberankseo`
- Current version: **1.0.14** (versionCode **15**) – see `CHANGELOG.md`
- Play Store (after public launch): https://play.google.com/store/apps/details?id=com.syedtechdevelopers.tuberankseo

## Tech stack

| Item | Value |
|---|---|
| Language / UI | Kotlin 2.2.20 + Jetpack Compose (Material 3, BOM 2024.12.01) |
| Build | Gradle 8.11.1 wrapper, Android Gradle Plugin 8.10.1, JDK 17 |
| SDK levels | minSdk 26, targetSdk 36, compileSdk 36 (Google Play requires target 36) |
| Release build | R8 minify on (`proguard-rules.pro`) |
| Ads | Google Mobile Ads 25.4.0 + UMP 3.1.0 (consent) + Unity Ads 4.20.0 via AdMob mediation adapter 4.20.0.1 |
| Splash | `androidx.core:core-splashscreen` (holds max 3 s for the app-open ad) |
| Storage | SharedPreferences + org.json (everything stays on the phone, no server, no login) |

> Kotlin must stay **≥ 2.2**: play-services-ads 25.x is compiled with Kotlin 2.3 metadata.

## Code map (`app/src/main/java/com/syedtechdevelopers/tuberankseo/`)

| File | What it does |
|---|---|
| `MainActivity.kt` | Splash, starts ads, `App()` shell: tabs (Generate / Tools / History / Settings), result screen, bottom banner |
| `AppViewModel.kt` | All app state: keyword, platform, language/region, results, history, free limit (5/day), PRO timer |
| `data/Suggest.kt` | Fetches real search suggestions from `suggestqueries.google.com` (`ds=yt` for YouTube, web for others), ranks phrases |
| `data/Niche.kt` | Niche detection (Recipe, Gaming, Tech, …) with niche words, broad hashtags and YouTube chapters |
| `data/SeoEngine.kt` | Builds results per `Platform` (limits, titles/hooks incl. question titles, long description/caption, tags/keywords, hashtags, score, checklist, thumbnail texts, pinned comment, video plan). `basic()` = free view |
| `data/Tools.kt` | `TitleChecker` (weighted title score + tips), `VideoTags` (reads `videoDetails` from a YouTube watch page), `Trends` (Google Trends daily RSS + niche suggestions), `Favorite` |
| `data/Store.kt` | SharedPreferences: settings, history (50), free-limit counters, PRO time (old diamond keys are unused since 1.0.10) |
| `ads/Ads.kt` | All ads: consent (UMP), background SDK init, app open, banner, interstitial, rewarded, native (cached per slot) |
| `ui/HomeScreen.kt` | Platform tabs, keyword box, language/region pickers, Generate button, plan card, recent searches |
| `ui/ResultScreen.kt` | Compact SEO score, tabs (Titles, Description, Tags, Hashtags, Ideas, SEO Check), copy/share, locked PRO previews |
| `ui/Pro.kt` | Plan card, daily-limit dialog, FREE PRO dialog (watch 5 ads), `LockedPreview` (blurred PRO content + unlock button) |
| `ui/ToolsScreen.kt` | Tools tab: title checker, video tags finder, trending topics; `StarButton` |
| `ui/OtherScreens.kt` | History tab (Recent / Saved favorites), Settings tab |
| `ui/Theme.kt` | Red/black colours (`C`), theme, languages and regions lists |
| `ui/PlatformIcons.kt` | Platform icon mapping to our own neutral icons (`pf_video`, `pf_shorts`, `pf_photo`, `pf_social`) – never the official logos |

## Product rules (keep these)

- **Free:** 5 generations per day (resets at midnight), Basic SEO ≈ 50–60/100.
- **PRO:** watch 5 rewarded ads → PRO free for 5 hours: unlimited generations, full results, 100/100 checklist. **No payment, ever.** Progress (x/5) is saved.
- Every tap on **Generate** (and each Tools action) shows an interstitial (min 15 s between full-screen ads) – owner's choice in 1.0.12 (1.0.10–1.0.11 used every 3rd tap after OPPO flagged the app as a "risk app"; go back to every 3rd if a store complains).
- **Two banners:** top (under the status bar) and bottom (above the tab bar) on every screen, since 1.0.12.
- Locked tabs show the PRO version **blurred** with "Watch 5 ads • Unlock FREE". The overlay must take all taps (bug fixed in 1.0.7).
- **No Diamonds / Shop / "earn" rewards** (removed in 1.0.10): reward-for-ads features make stores treat the app as an earning/gambling-risk app. Rewarded ads only unlock PRO.
- **No official platform logos** in the app or store screenshots (impersonation risk); use our own icons and plain names.
- Hashtags: YouTube max 15 (more = YouTube ignores all), TikTok/Facebook up to 20, Instagram max 5. Free = 5.
- Never claim guaranteed rankings ("100% rank"); scores are estimates. Not affiliated with YouTube/Google/TikTok/Meta.
- "More titles" button and Google login were **removed on purpose** – don't bring them back unless asked.
- UI must work on 320 px wide phones (tests cover it).

## Ads

AdMob account: publisher `pub-7604050653942088` (new account since 1.0.11, Dec 2026). The old account `pub-8064134362670148` was closed – never use its IDs again.
Debug builds use Google **test** IDs; release builds use the real IDs below (`app/build.gradle.kts`).

| Format | Where | Real ad unit ID |
|---|---|---|
| App ID | – | `ca-app-pub-7604050653942088~9543941691` |
| App open | Launch and return to app | `ca-app-pub-7604050653942088/8701954117` |
| Banner (bottom) | Bottom of every screen (`AD_BANNER`, unit "Banner-bottom-rank") | `ca-app-pub-7604050653942088/1098475464` |
| Banner (top) | Top of every screen (`AD_BANNER_TOP`, unit "Banner-top-rank") | `ca-app-pub-7604050653942088/4208175330` |
| Interstitial | Every Generate tap | `ca-app-pub-7604050653942088/7580444132` |
| Rewarded | FREE PRO (5 ads) | `ca-app-pub-7604050653942088/6929707441` |
| Rewarded interstitial | Not used any more (unit still exists in AdMob) | `ca-app-pub-7604050653942088/3058424397` |
| Native | Home, results, history (cached per slot) | `ca-app-pub-7604050653942088/2328117450` |

**Unity Ads (AdMob mediation, bidding):** Game ID `800456879`, Organization core ID `18968557644569`,
placements `BP_Banner_Android`, `BP_Interstitial_Android`, `BP_Rewarded_Android`.
AdMob mediation groups: TubeRank Banner / Interstitial / Rewarded – Unity.
The Unity Stats API key is a secret – it is **not** stored in this repo.

`app-ads.txt` (on the GitHub Pages site) contains the AdMob line `google.com, pub-7604050653942088, DIRECT, f08c47fec0942fa0`
and Unity's full list from the Unity dashboard (incl. `unity.com, 165733540, DIRECT, 96cabb5fbdde37a7`).
Website pages: privacy + app page updated 24 Dec 2026 for 1.0.14 (Tools: YouTube page + Google Trends fetch, favorites); terms/delete-data 13 Dec 2026.

## Build, test, release

- Every push to `main` runs `.github/workflows/build.yml` on GitHub Actions:
  - **build** job: with secrets `TUBERANK_KEYSTORE_BASE64` + `TUBERANK_KEYSTORE_PASSWORD` it builds a signed
    `TubeRankSEO.apk` (real ads) and `TubeRankSEO-playstore.aab`, published to the `latest` release:
    https://github.com/Syedhunainshah233/tuberank-seo/releases/latest
  - On build failure the error log is pushed to the **`build-log`** branch (`errors.txt`).
  - **screenshots** job: runs unit + Robolectric/Roborazzi tests (retries 3×, Google Maven mirror for
    Robolectric jars) and pushes PNGs + report to the **`screenshots`** branch (`STATUS.txt`).
- Empty commits do not trigger the workflow (paths filter) – change a real file.
- Bump `versionCode` (+1) and `versionName` and add a `CHANGELOG.md` entry for every Play upload.
- Upload key alias `tuberank` (keystore file kept privately by the owner, never in git).
  Upload key SHA-256: `EE:AD:57:24:E8:0A:CA:FD:3C:76:C5:3C:E3:61:B8:BF:0C:D2:A7:4B:8E:8A:4F:DE:E3:09:AC:30:D8:D9:B1:09`.
  `app/debug.keystore` is a fixed public test key (SHA-1 `93:57:C6:A1:82:A0:30:88:BC:49:2A:44:32:65:92:B9:79:11:8D:86`).

## Website & legal pages

GitHub Pages repo `Syedhunainshah233/Syedhunainshah233.github.io`:
- App page: https://syedhunainshah233.github.io/tuberank-seo/
- Privacy policy: https://syedhunainshah233.github.io/tuberank-seo/privacy.html
- Terms: https://syedhunainshah233.github.io/tuberank-seo/terms.html
- Data deletion: https://syedhunainshah233.github.io/tuberank-seo/delete-data.html

Update privacy/terms whenever data use, ads partners or rewards change.

## Google Play status (Dec 2026)

- Personal developer account "SyedTechdevelopers" (owner syedhunainshah778896543@gmail.com, ID 6591178102200489404). Store contact email: syedhunainshah120@gmail.com.
- **Live in production** since 10 Dec 2026 (production access granted after closed testing). 1.0.12 (new AdMob account, two banners) uploaded 13 Dec 2026.
- Production countries: all except EU/EEA, UK, China, Cuba, Iran, Russia (trader status not declared yet – deadline 1 Feb 2027).
- Store listing: category Tools; tags Business, Productivity, Social, Tools, Video editing; content rating 3+; target audience 16+; Data safety filled (ads data via AdMob/Unity).
- Trader status still to declare (non-trader ⇒ exclude EU/EEA/UK countries in production).
- **OPPO App Market:** app ID 38204064, category Tool Apps → Tools, English only, all regions except Europe, Indonesia, China, Iran, Syria, Cuba.
  1.0.9 was rejected on 1 Dec 2026 as a "risk app" (silly tool / gambling risk / disguised app) → 1.0.10 removes Diamonds, real logos and reduces interstitials.
  Upload the GitHub release `TubeRankSEO.apk` (signed with the upload key).
- **Android developer verification:** package registered in Play Console; the upload key `EE:AD:57…` was added there on 1 Dec 2026 so the OPPO/other-store APK verifies (OPPO "Adv Status: Verified").
- **AdMob:** new account app `ca-app-pub-7604050653942088~9543941691`, linked to Google Play. Unity mediation groups must be set up again in the new account.
- AppLovin rejected new publishers (Nov 2026).
- **Google Ads:** App campaign "TubeRank SEO - Play Installs PK" (App installs, Install volume, no target CPI, Pakistan, English, text-only: 5 headlines + 5 descriptions, PKR 50/day) started 13 Dec 2026. App campaigns can't be limited to Google Play only; text-only assets lean towards Search/Play.
