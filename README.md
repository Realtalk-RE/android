# RealTalk Android

- `:app` is the phone app (`com.realtalkrealestate.app`, Android 8+).
- `:design` is the Android side of `systems/design`; its Kotlin files are symlinks.

Build and test from `apps/android`, with JDK 17 or newer and an Android SDK:

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

News reads the public feed at `https://www.realtalkrealestate.com/api/v1/articles`. Podcasts,
Analyze, Map and You link to the website until their screens are built.

Article pictures arrive with `api.realtalkrealestate.com` links, which do not load, so the app
points them at the website host.
