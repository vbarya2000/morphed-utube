# Search Only Patches

An unofficial, modified version of [Morphe patches](https://github.com/MorpheApp/morphe-patches)
(version 2.8.0, modified 28 December 2026). Not made or endorsed by Morphe.
License: GPLv3, see `LICENSE` and `NOTICE`.

## What is different

- The app opens to a single search bar. The Home, Subscriptions, Shorts and Explore feeds are replaced by it.
- The bottom navigation bar and the toolbar buttons are hidden.
- Shorts are hidden in search results and on channels. A Short that is opened from a link uses the normal player.
- Related videos, end screen suggestions and autoplay of suggested videos are off.
- Ads are hidden, as in the original.
- A **Watch history** button is below the search bar. Sign in to see your history.
- Videos start in 480p on Wi-Fi and mobile data.
- In a fullscreen video, swipe up or down on the left or right side to change the volume.

Tap the search bar to search. **Tap and hold it to open the settings.**

## Build

1. Create a GitHub account and fork https://github.com/MorpheApp/morphe-patches (keep the `main` branch).
2. In your fork: **Add file > Upload files**. Unzip `search-only-changed-files.zip`, drag everything in it
   into the page, and press **Commit changes**.
   If the hidden `.github` folder was not uploaded, use **Add file > Create new file**, name it
   `.github/workflows/build_search_only.yml`, and paste the text of that file.
3. Open the **Actions** tab, enable workflows, choose **Build search only**, then **Run workflow**.
4. When it is done, open the run, download `search-only-patches` and unzip it. The `.mpp` file is your patches file.

On a computer with JDK 21, JDK 17 and the Android SDK, this does the same: `./gradlew :patches:buildAndroid`

## Install

1. Install Morphe Manager from https://morphe.software
2. Add the `.mpp` file as a local patch source, and turn off the original Morphe patches source.
3. Choose YouTube, use a version that the Manager recommends, and keep the default patches selected.
4. Patch and install. If you had a patched YouTube before, uninstall it first, or your old settings stay.

## Where the changes are

| File | Change |
|---|---|
| `extensions/youtube/.../patches/SearchOnlyHome.java` | New: the search bar screen |
| `patches/.../youtube/misc/searchonly/SearchOnlyPatch.kt` | New: adds the screen to YouTube |
| `extensions/youtube/.../settings/Settings.java` | Different default settings |
| `extensions/shared-youtube/.../settings/SharedYouTubeSettings.java` | Default video quality of 480p |
| `patches/build.gradle.kts` | Different name of the patches |
| `.github/workflows/build_search_only.yml` | New: builds the patches on GitHub |
