# RealTalk Android

Jetpack Compose phone app. The hub `AGENTS.md` (`../../AGENTS.md` from this repo root, or https://github.com/Realtalk-RE/realtalk) is the master copy of the engineering rules, production warnings and design canvas link. Read it first. This file holds only what is specific to this repo.

## Layout

- `:app` (`app/`) is the phone app.
- `:design` (`design/`) is the Compose design module. Every Kotlin file under `design/src/main/kotlin/com/realtalk/design/` is a symlink into the `systems/design` submodule (`Realtalk-RE/design`). Change a component in the design repo, then bump the submodule; never edit through the symlinks here.
- `:coetmap` is COET's map library, built from source at the path `settings.gradle.kts` names and `README.md` explains.

## Tokens

`systems/design/tokens/android/Tokens.kt` is the only definition of the tokens. Use `RTColorLight.*` and `RTColorDark.*`, `RTType.*`, `RTRadius.*`, `RTElevation.*` and `RTState.*`. Never write `Color(0x...)`, a custom `FontFamily(...)`, a literal `RoundedCornerShape(...)` or a literal `.shadow(...dp)`. `systems/design/README.md` lists the components.

A shared component that does not exist yet is added to the design repo as a `.svelte`, `.swift` and `.kt` triplet, then imported here.

## Hooks

`.claude/hooks/enforce-design-tokens.cjs` blocks raw colors, fonts, radii and shadows under any `src/` folder. `.claude/hooks/ban-code-comments.cjs` blocks comments in new writes.

## Build

Run `./gradlew :app:assembleDebug :app:testDebugUnitTest` before calling work done. `README.md` lists what it needs. There is no automated release.
