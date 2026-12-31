# RealTalk Android

Jetpack Compose phone app. The hub `AGENTS.md` (`../../AGENTS.md` from this repo root, or https://github.com/Realtalk-RE/realtalk) is the master copy of the engineering rules, production warnings and design canvas link. Read it first. This file holds only what is specific to this repo.

## Layout

- `:app` (`app/`) is the phone app (`com.realtalkrealestate.app`, Android 8+).
- `:design` (`design/`) is the Compose design module. Every Kotlin file under `design/src/main/kotlin/com/realtalk/design/` is a symlink into the `systems/design` submodule (`Realtalk-RE/design`). Change a component in the design repo, then bump the submodule; never edit through the symlinks here.
- `:coetmap` is COET's map library, built from source at `../../../../Libraries/COETMap/android/coetmap`, which `settings.gradle.kts` names, so keep this repo at `COET/Projects/RealTalk/apps/android` beside `COET/Libraries/COETMap`.

## Tokens

`systems/design/tokens/android/Tokens.kt` is the only definition of the tokens. Use `RTColorLight.*` and `RTColorDark.*`, `RTType.*`, `RTRadius.*`, `RTElevation.*` and `RTState.*`. Never write `Color(0x...)`, a custom `FontFamily(...)`, a literal `RoundedCornerShape(...)` or a literal `.shadow(...dp)`. `systems/design/components/` holds the components.

A shared component that does not exist yet is added to the design repo as a `.svelte`, `.swift` and `.kt` triplet, then imported here.

## Hooks

`.claude/hooks/enforce-design-tokens.cjs` blocks raw colors, fonts, radii and shadows under any `src/` folder. `.claude/hooks/ban-code-comments.cjs` blocks comments in new writes.

## Build

Clone with `--recurse-submodules`. Run `./gradlew :app:assembleDebug :app:testDebugUnitTest` from the repo root before calling work done, with JDK 17 or newer and an Android SDK. There is no automated release.

## News

News reads the public feed at `https://www.realtalkrealestate.com/api/v1/articles`. Podcasts, Analyze, Map and You link to the website until their screens are built. Menu shows every section as a tile: Feed, Calculators, Map and Podcasts switch to their tab, and the rest open the website. Article pictures arrive with `api.realtalkrealestate.com` links, which do not load, so the app points them at the website host.
