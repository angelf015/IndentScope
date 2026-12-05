# Roadmap

This roadmap describes the intended direction, not a delivery commitment. Priorities may change based on reports from
the issue tracker.

## 1.4.1 — correctness and release hygiene

- Treat comment-only lines as neutral in scope detection, including column-0 comments in braced and indentation-based
  languages.
- Skip soft-wrap continuation rows whose text starts exactly at the guide column.
- Resolve the guide color through the documented chain without deprecated `TextAttributesKey` overloads.
- Seed project overrides from the visible global values, add **Reset to global** and prevent stale hidden overrides.
- Restore native guides if a highlight update fails.
- Ship signed artifacts with a documented SHA-256, release notes and a reproducible verification matrix.

## 1.5.0 — quality, compatibility and product polish

- Raise branch coverage for the status bar, configurables, action and renderer.
- Keep the platform test suite split by responsibility and the pure suites independent from the IDE.
- Keep large-file benchmarks in `performanceTest` with a meaningful CI budget and document the baseline.
- Verify the compatibility matrix before each release and document which IDEs are tested individually.
- Add release automation for signed builds and GitHub releases.
- Add a visible **Tools → Why Is the IndentScope Guide Not Shown?** diagnostic that lists the setting, editor type,
  scope, fold and project-inheritance checks behind the current state.
- Evaluate product work: high-contrast mode, color-blind-safe presets, per-language profiles and stroke/radius/opacity
  presets.
- Measure demand before expanding the language matrix. The column-0 guide stays opt-in. Demand is tracked from
  `language-request` issues and Marketplace reviews; expand when there are at least five independent requests or a
  clear recurring pattern.

## Later

- Optional diagnostics panel that explains the selected scope, the disabled scope types and the project inheritance
  state without opening the IDE log.
- More screenshots and short recordings for Marketplace and the READMEs.
- Community files, issue forms and a public roadmap kept in sync with releases.

## Decisions

- `TODO.md` is internal release tracking. It is not part of the Marketplace description and does not replace this
  roadmap.
- The 1.4.x line is limited to fixes and documentation. New product behavior waits for 1.5.0.
- Commits, tags, GitHub releases and Marketplace uploads require explicit maintainer authorization.
