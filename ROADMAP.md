# Roadmap

This roadmap describes the intended direction, not a delivery commitment. Priorities may change based on reports from
the issue tracker.

## 1.4.1 — correctness and release hygiene (released 2026-12-04)

- Treat comment-only lines as neutral in scope detection, including column-0 comments in braced and indentation-based
  languages.
- Skip soft-wrap continuation rows whose text starts exactly at the guide column.
- Resolve the guide color through the documented chain without deprecated `TextAttributesKey` overloads.
- Seed project overrides from the visible global values, add **Reset to global** and prevent stale hidden overrides.
- Restore native guides if a highlight update fails.
- Ship signed artifacts with a documented SHA-256, release notes and a reproducible verification matrix.

## 1.5.0 — quality, compatibility and product polish (released 2026-12-07)

- Raise branch coverage for the status bar, configurables, action and renderer.
- Keep the platform test suite split by responsibility and the pure suites independent from the IDE.
- Keep large-file benchmarks in `performanceTest` with a meaningful CI budget and document the baseline.
- Verify the compatibility matrix before each release and document which IDEs are tested individually.
- Add release automation for signed builds and GitHub releases.
- Add a visible **Tools → Why Is the IndentScope Guide Not Shown?** diagnostic that lists the setting, editor type,
  scope, fold and project-inheritance checks behind the current state, with a copyable report that includes the IDE and
  plugin versions, file type, language, editor kind, soft wrap and tab size.
- Ship appearance presets (Default, Compact, High contrast) and an opacity setting. Presets change stroke width, corner
  radius and opacity; Default also restores the theme color.
- Defer per-language profiles until there is a demand signal: they require a separate override model for each language
  and a larger settings UI.
- Measure demand before expanding the language matrix. The column-0 guide stays opt-in. Demand is tracked from
  `language-request` issues and Marketplace reviews; expand when there are at least five independent requests or a
  clear recurring pattern.

## 2.0.0 — ZenCode (released 2026-12-10)

- Rename the visible plugin to **ZenCode** with a new `{Z}` icon while keeping the plugin ID, settings files and action
  IDs stable, so existing installations and IdeaVim mappings keep working.
- Move the settings to **Settings → Editor → ZenCode** and **Settings → Editor → ZenCode (Project)**.
- Introduce the internal editor-feature architecture and share one scope analysis between features.
- Add **Scope Highlight** as an opt-in background over the current scope.
- Add **Scope Navigation** actions (start, end, parent, previous/next sibling) with stable `ZenCode.*` IDs, available
  from Find Action and Keymap without default shortcuts.
- Semantic features such as Method Focus and Context Highlight remain future work. They require optional PSI
  providers per language and are not part of 2.0.0. The next stage is under evaluation; no version or date is
  committed here.

## 2.1.0 — Semantic Scope Engine (released 2026-12-11)

- Add a language-neutral semantic scope contract and textual provider while preserving the guide and Scope Highlight.
- Add `Move to Child Scope` and show the effective provider, quality and fallback in the diagnostics dialog.
- Add an optional Java PSI provider with exact class, method, constructor, lambda and control-flow scopes, semantic
  children/siblings and cache invalidation through the PSI modification tracker.
- Add semantic navigation to the enclosing method/class, previous/next method and previous/next semantic sibling for
  Java files. These actions are disabled without Java PSI; the textual actions remain available.
- Add cooperative cancellation, a nested-guide benchmark and a 300-method stress fixture.
- Verify Kotlin PSI at runtime. A Kotlin provider remains future work; Kotlin keeps textual navigation for now.
- Keep the plugin ID, settings storage, action IDs and `sinceBuild=252` unchanged. Java PSI is an optional dependency.

## Later

- More screenshots and short recordings for Marketplace and the READMEs.
- Community files, issue forms and a public roadmap kept in sync with releases.

## Decisions

- 1.5.0 ships appearance presets and a copyable diagnostic report. Per-language profiles are deferred until there is a
  demand signal; the guide is a single visual aid and the settings model is already shared by the global and project
  scopes.
- Color-blind-safe presets are not a separate feature. The guide uses a single hue and distinguishes levels by position
  and opacity, so the High contrast preset covers the accessibility need and contrast is the real requirement.
- `TODO.md` is internal release tracking. It is not part of the Marketplace description and does not replace this
  roadmap.
- The 1.4.x line is limited to fixes and documentation. New product behavior waits for 1.5.0.
- Commits, tags, GitHub releases and Marketplace uploads require explicit maintainer authorization.
