# apps/android — design system rule

See `/CLAUDE.md` (repo root) for the full rule: all UI here must be built by importing
components and tokens from `systems/design/` via the `:design` Gradle module (`design/src/
main/kotlin/com/realtalk/design/`, symlinked in) — never hand-rolled `Color(0x...)`, a custom
`FontFamily(...)`, a literal `RoundedCornerShape(...)`, or a literal `.shadow(...dp)`. Use
`RTColorLight.*`/`RTColorDark.*`, `RTType.*`, `RTRadius.*`, `RTElevation.*` instead. A
`PreToolUse` hook in this directory's `.claude/settings.json` mechanically blocks the
raw-value cases; see `systems/design/README.md` for the component list.
