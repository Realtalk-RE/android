# RealTalk Android

- `:app` is the phone app (`com.realtalkrealestate.app`, Android 8+).
- `:design` is the Android side of the design system; its Kotlin files are symlinks into the
  `systems/design` submodule (`Realtalk-RE/design`).

Clone with submodules:

```bash
git clone --recurse-submodules https://github.com/Realtalk-RE/android.git COET/Projects/RealTalk/apps/android
```

The app builds against COET's map library through `../../../../Libraries/COETMap/android/coetmap`,
so keep the repo at `COET/Projects/RealTalk/apps/android` beside `COET/Libraries/COETMap`.

Build and test from the repo root, with JDK 17 or newer and an Android SDK:

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

News reads the public feed at `https://www.realtalkrealestate.com/api/v1/articles`. Podcasts,
Analyze, Map and You link to the website until their screens are built.

Article pictures arrive with `api.realtalkrealestate.com` links, which do not load, so the app
points them at the website host.
