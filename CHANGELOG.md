<!-- Keep a Changelog guide -> https://keepachangelog.com -->

# ZenCode Changelog

## [2.1.1] - 2026-12-21

### Changed

- On large files the guide waits longer after typing before it rebuilds the scope analysis. The base delay (20 ms for the
  guide, 30 ms for Scope Highlight) grows with the document size, up to 200 ms from 100 000 lines, and Scope Highlight
  uses the same delay. While it waits, the painted guide follows the lines it covers.
- Bracket indexing is faster on large files.
- Moving the caret inside a long block whose scope is set by indentation, such as a Python function, no longer walks the
  block to its end again on every move. Walking back up to the line that opens the block still takes time in proportion
  to the distance.
- Performance coverage now includes seven benchmarks: repeated caret moves inside one block do not repeat the walk to its
  end, and edited documents rebuild their analysis and keep their guides.

### Notes

- The plugin ID, settings files, action IDs and `sinceBuild=252` are unchanged.

## [2.1.0] - 2026-12-11

### Added

- **Semantic scope engine** with a language-neutral `SemanticScope` / `ScopeProvider` contract, a textual adapter and
  `Move to Child Scope`. The existing guide, Scope Highlight and settings keep their behavior.
- Optional **Java PSI provider** for exact class, method, constructor, lambda, control-flow and block scopes. It is
  loaded only when the Java plugin is available, exposes semantic children/siblings and falls back to the textual
  provider when PSI is unavailable or the document is not committed.
- Semantic navigation actions for Java files: **Move to Enclosing Method**, **Previous/Next Method**, **Move to
  Enclosing Class** and **Previous/Next Semantic Sibling**. They use stable `ZenCode.*` IDs, have no default shortcuts and
  are disabled without Java PSI.
- Diagnostics now show the effective provider, quality and capabilities, including when the textual fallback is active.
- Cooperative cancellation for long lexical and detector scans. Cancellation no longer restores native guides, opens a
  diagnostic error or publishes a partial analysis to the cache.
- Java PSI cache invalidation with `PsiModificationTracker`, a nested-enclosing-guide benchmark and a 300-method stress
  fixture.

### Changed

- Scope navigation now exposes twelve actions: the six textual actions (including child) and six semantic actions for
  Java PSI.
- Action localization uses the platform’s `action.<action-id>.text` / `.description` keys, so Find Action and Keymap show
  translated labels instead of raw keys.
- The scope analysis cache keeps document, file and PSI invalidation, and no longer caches an analysis whose creation was
  cancelled.
- Performance coverage now includes four benchmarks; the new nested-guide benchmark stays well below the 3 s ceiling.

### Fixed

- Action labels no longer display `%action.*` placeholders in the IDE on clean installations.
- `ProcessCanceledException` is propagated through editor features, the guide controller, diagnostics and the bracket
  scanner instead of being reported as a feature failure.

### Notes

- Kotlin PSI was verified at runtime (`KtFile`, `KtClass`, `KtNamedFunction`, `KtIfExpression`, modification tracker), but
  a Kotlin provider is not included in 2.1.0; Kotlin keeps the textual provider.
- The plugin ID, storage files, action IDs and `sinceBuild=252` are unchanged. Java PSI is an optional dependency and the
  plugin still starts in IDE distributions without Java.

## [2.0.0] - 2026-12-10

### Added

- Internal `EditorFeature` / `FeatureRegistry` architecture with a scope-analysis cache shared by editor features. The
  existing guide is now the first feature and keeps the same behavior.
- Optional **Scope Highlight** that adds a subtle background over the scope containing the caret. It is off by default,
  uses the guide color at a configurable opacity and shares the scope analysis with the guide.
- Scope navigation actions for the current scope: start, end, parent and previous/next sibling. They use stable
  `ZenCode.*` action IDs, appear in Find Action and Keymap, and have no default shortcuts.

### Fixed

- The bottom corner of the guide no longer leaves a vertical stub below the closing arm. The vertical stroke now stops
  where the rounded curve starts instead of running to the closing line center and backtracking.
- Scope Highlight now blends its background to an opaque colour. Text fragments no longer leave thin vertical seams
  inside the highlighted scope.

### Changed

- The plugin is now **ZenCode** (formerly IndentScope). The plugin ID `com.access.IndentScope`, the settings files, the
  action IDs and the status-bar widget ID are unchanged, so existing installations upgrade in place.
- Settings moved to **Settings → Editor → ZenCode** and **Settings → Editor → ZenCode (Project)**.
- New `{Z}` plugin icon with light and dark variants.

## [1.5.0] - 2026-12-07

### Added

- Appearance presets (Default, Compact, High contrast) and a guide opacity setting. Presets adjust stroke width,
  corner radius and opacity; Default also restores the theme color.
- **Copy** in the diagnostics dialog. The copied report includes the IDE and plugin versions, file name, language,
  editor kind, soft wrap state and tab size, without the file path or its contents.

### Changed

- Removed the deprecated API usages reported by the plugin verifier. The status-bar widget no longer generates the
  deprecated `StatusBarWidget.getPresentation(PlatformType)` bridge, and the resource bundle uses the class-based
  `DynamicBundle` constructor.

## [1.4.1] - 2026-12-04

### Added

- **Tools → Why Is the IndentScope Guide Not Shown?** diagnostic with per-check explanations for settings, editor type,
  scope detection, collapsed folds and project inheritance.
- **Reset to global** in the project settings and seeding of project overrides from the visible global values.
- Regression tests for comment-only lines, soft-wrap boundaries, colors, status bar, configurables, actions and
  diagnostics.
- Branch coverage gate (50 %) in addition to the 80 % line gate.

### Fixed

- Comment-only lines no longer break scope detection, including column-0 comments in braced and indentation-based
  languages.
- Soft-wrapped continuation rows that start exactly at the guide column are no longer painted under the stroke.
- A failed highlight update restores native indent guides instead of leaving the editor without any guide.
- Project overrides can no longer hide stale values when inheritance is enabled.

## [1.4.0] - 2026-10-27

### Added

- Per-project settings through **Settings → Tools → IndentScope (Project)**. Projects inherit the global values by
  default; disabling inheritance enables a full override stored in `.idea/indentScopeProject.xml`, with a button to copy
  the current global values.
- Optional enclosing-scope guides. **Show enclosing scopes** is off by default and draws up to 10 nested guides (3 by
  default), fading each parent level to keep the innermost scope prominent.
- Optional **Animate guide changes** setting that adds a short 150 ms fade when the current scope changes. It is off by
  default and settles immediately on document or settings changes.
- Lifecycle regression tests for controller/service disposal and concurrent editor registration.
- Opt-in guides for scopes that start at column 0, such as top-level DTOs and Python modules. The new **Show the guide
  for scopes that start at column 0** setting is off by default and can be enabled in **Settings → Tools →
  IndentScope**.
- CI matrix on Ubuntu, macOS and Windows, Gradle wrapper validation, ktlint and Kover coverage reports.
- Compatibility verification against IntelliJ IDEA 2025.2.6.3, 2025.3.6.1, 2026.1.5, 2026.2.3 and Android Studio
  2026.2.1.8.
- Demo GIF and screenshots in the README, plus a full Spanish README (`README.es.md`).
- Separate light and dark plugin icons (`pluginIcon.svg` and `pluginIcon_dark.svg`).
- Bilingual plugin description with documentation and issue-tracker links.
- Known limitations, support links and a per-version Marketplace checklist.

### Changed

- The action, the status-bar widget and every open editor resolve the effective settings of their project, so a
  project override applies immediately without touching the global configuration.
- The application and project settings panels share the same rows, labels and validation.
- Vendor and organization name updated to **NeoPlus** for future releases.
- The build declares JDK 21 explicitly with `jvmToolchain(21)` and enforces ktlint formatting.
- Status-bar source file renamed to `IndentScopeStatusBarWidgetFactory.kt` to match its public class.

### Performance

- The text fallback now indexes strings, comments and bracket pairs once per document snapshot. Repeated guide
  updates no longer rescan the file from offset 0.
- Scope analysis is cached by document stamp, tab size, enabled scope types and file identity, so caret movements
  reuse the same bracket index.
- The `RangeHighlighter` is reused while the scope range is unchanged, and style changes update its renderer in place.
- Controller bookkeeping is confined to the EDT with a concurrent registry, and disposed editors are pruned.
- Large-file scans have safety limits, and performance regression tests cover index reuse and very large files.

### Fixed

- A multi-line signature now anchors the guide on the declaration line when the opening brace shares a continuation row with
  the last parameter or a declaration suffix such as `throws` (`TicketRepository ticketRepository) {`). Previously the
  guide started on that row and its vertical stroke crossed the parameter and body text.

## [1.3.0] - 2026-10-26

### Added

- Settings panel at **Settings → Tools → IndentScope** with global enable, native-guide policy, active-editor-only
  mode, scope-type filters, stroke width, corner radius and an optional custom guide color.
- Theme-aware guide color with a dedicated **IndentScope** page under **Settings → Editor → Color Scheme**.
- Status-bar widget that shows the current state and toggles the guide on click.
- Scope-type filtering for blocks `{ }`, parentheses `( )` and brackets `[ ]`. Disabled types fall back outward to
  the nearest enabled enclosing scope instead of hiding the guide entirely.
- Optional guide in console, diff and preview editors. These auxiliary surfaces are independent and disabled by
  default; main editors are always included.
- English and Spanish interface through localized resource bundles.

### Changed

- Settings now persist through a `PersistentStateComponent` in `indentScope.xml`. The legacy `IndentScope.enabled`
  value from `PropertiesComponent` is migrated automatically on first load.
- The guide appearance is configurable: stroke width from 1.0 to 4.0 px and corner radius from 0 to 12 px.
- Native indent guides can be kept visible while the custom guide is active, and the guide can be limited to the
  editor that currently has keyboard focus.
- The plugin now declares `require-restart="true"`, so installation, update, and uninstallation require an IDE
  restart. This guarantees the guide is active immediately after a first install instead of waiting for the next
  manual restart.
- Scope detection now uses the language brace matcher when available and falls back to a text scanner for plain
  files and unsupported editors.
- With multiple carets, only the primary caret defines the current scope. Adding or removing carets refreshes the guide.
- Soft-wrapped scopes skip the continuation rows whose text starts to the left of the guide, so the vertical stroke no
  longer paints over wrapped content. The rounded arms remain on the first and last rows.
- HiDPI rendering keeps stroke width and corner radius in logical pixels. The editor already scales its `Graphics2D`,
  so the guide is no longer at risk of being scaled twice.
- Changes to the IDE's **Show indent guides** option are reapplied while the plugin is active, and the latest user
  preference is preserved for restoration when the plugin is disabled.

### Fixed

- The guide now reaches the closing `}` of a method or constructor whose declaration spans multiple lines, instead of
  stopping at the last body line.
- Classes without methods, such as Lombok DTOs, now show their class-level guide.
- Column-0 guides no longer draw the tiny one-pixel end arms, which looked like stray dots. They are now plain vertical
  lines that start just below the opener line and end just above the closing line, so they never overlap the
  declaration or its brace. Unbraced scopes, such as a top-level Python `def`, cover their last body line.
- Brackets inside strings, comments, backtick template literals, triple-quoted/raw strings and C# verbatim strings no
  longer end the current scope early.
- Allman-style declarations now start the guide at the declaration line instead of the `{` line.
- Top-level unbraced scopes, such as Python `def` and `class` blocks, now show their guide.
- Multi-line empty blocks now show their guide; blocks that open and close on the same line intentionally show none.
- A collapsed fold that hides the scope opener or its closing line now hides the guide instead of leaving a stale
  vertical stroke. Folds inside the scope body keep the outer guide, and expanding the fold restores it immediately.

## [1.2.1] - 2026-10-26

### Changed

- Minimum supported build is now 252 (IntelliJ Platform 2025.2), and the plugin is verified with IntelliJ IDEA 2025.2.6.3
  and 2026.2.3.

### Fixed

- The guide now also appears when the plugin is installed or updated while the IDE is already running: editors that
  were open before the plugin loaded are registered immediately instead of waiting for the editor to be reopened.

## [1.2.0]

### Added

- Rounded indent guide for the current scope, anchored to the scope opener.
- Support for scopes closed by `}`, `)`, and `]`, including nested and multi-line brackets.
- Global toggle action with `Ctrl+Alt+G` / `Cmd+Option+G`, also available from View → Appearance and Find Action.
- Persistent enabled state across IDE restarts.
- IdeaVim support through `<Action>(IndentScope.ToggleGuide)`.

### Changed

- Native indent guides are hidden only while the custom guide is active and restored per editor when disabled.
