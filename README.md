# ZenCode

**English** · [Español](README.es.md)

[![Build](https://github.com/angelf015/IndentScope/actions/workflows/build.yml/badge.svg)](https://github.com/angelf015/IndentScope/actions/workflows/build.yml)
[![JetBrains Marketplace](https://img.shields.io/jetbrains/plugin/v/35438.svg)](https://plugins.jetbrains.com/plugin/35438)
[![Downloads](https://img.shields.io/jetbrains/plugin/d/35438.svg)](https://plugins.jetbrains.com/plugin/35438)
[![License: Apache 2.0](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)

IntelliJ Platform plugin that highlights the indent guide of the **current scope** with a rounded bracket and hides the
native indent guides while it is active.

ZenCode 2.0 is the new name of IndentScope. The plugin ID, settings files and action IDs keep their original names, so
existing installations upgrade in place and existing IdeaVim mappings continue to work.

The guide starts on the line that opens the scope and ends at its closing bracket, so it works with blocks, multi-line
parentheses and multi-line brackets:

```kotlin
fun main() {
    someFunction(          // guide starts here
        firstArgument,
        secondArgument,
    )                      // guide ends here
}
```

## Demo

![ZenCode demo: the rounded guide follows the caret through nested scopes](docs/images/demo.gif)

The demo moves the caret through the scopes of a `TicketResponse create(...)` method. The rounded guide follows the
innermost enabled scope that contains the caret, and native indent guides stay hidden while the custom guide is active.

## Screenshots

<p align="center">
  <img src="docs/images/method-scope.png" alt="Rounded guide around a method body" width="700">
  <br>
  <em>Method scope: the guide runs from the declaration to the closing brace.</em>
</p>

<p align="center">
  <img src="docs/images/nested-scopes.png" alt="Rounded guide around a method with nested while, if and else blocks" width="700">
  <br>
  <em>Nested blocks: the selected scope keeps its guide while inner blocks retain their indentation.</em>
</p>

<p align="center">
  <img src="docs/images/lambda-scope.png" alt="Rounded guide around a multi-line lambda inside a buildList call" width="666">
  <br>
  <em>Multi-line lambda: the guide follows a lambda argument inside a <code>buildList</code> call.</em>
</p>

<p align="center">
  <img src="docs/images/scope-highlight.png" alt="Scope Highlight enabled: a subtle full-width background marks the current if block" width="700">
  <br>
  <em>Scope Highlight (optional): a subtle background marks the current scope without covering the guide, selection or diagnostics.</em>
</p>

## Features

- Rounded indent guide for the scope containing the caret.
- Optional guides for every enclosing scope, with a configurable limit and progressive attenuation.
- Optional short fade when the current scope changes.
- Supports scopes closed by `}`, `)` and `]`.
- Shows the class-level guide for DTOs and other classes without methods. Guides for scopes that start at column 0 are
  opt-in.
- Works with nested blocks and multi-line calls/conditions.
- Shows top-level unbraced scopes, such as Python `def` and `class` blocks.
- Shows multi-line empty blocks; single-line blocks intentionally draw no vertical guide.
- Ignores brackets inside strings, comments, template literals and raw strings.
- Anchors Allman-style declarations and multi-line signatures to the declaration line instead of the `{` or continuation
  line.
- Keeps the approved look: accent color, rounded corners, no horizontal arms on body lines.
- Hides native indent guides only while the custom guide is active.
- Restores the native indent-guide setting of each editor when disabled, including changes made through the IDE while
  the plugin is active.
- Optional unbraced scopes end at their last body line; they never borrow the closing bracket of an outer block.
- Handles collapsed folds, soft-wrapped lines, multiple carets and HiDPI consistently.
- Reuses the scope analysis and highlighter while the document and scope are unchanged, keeping large files responsive.
- Console, diff and preview editors are supported as opt-in surfaces.
- Settings panel in **Settings → Editor → ZenCode** for behavior and appearance.
- Optional **Scope Highlight**: a subtle background over the scope that contains the caret, using the guide color at a
  configurable opacity.
- Appearance presets (Default, Compact, High contrast) and an adjustable guide opacity.
- Optional per-project settings with inheritance from the global configuration.
- Theme-aware guide color, also customizable per color scheme.
- Status-bar widget for a quick on/off toggle.
- Scope navigation actions in **Find Action** and Keymap, with stable `ZenCode.*` IDs and no default shortcuts:
  start, end, parent, previous/next sibling and first child. In Java files with the Java plugin, optional PSI navigation
  also reaches the enclosing method/class, the previous/next method and the previous/next semantic sibling.
- Built-in diagnostic under **Tools → Why Is the ZenCode Guide Not Shown?** that lists the settings, editor type,
  scope, fold and project-inheritance checks behind the current state, with a copyable report for issues.
- English and Spanish UI.

## Installation

From the IDE:

1. Open **Settings → Plugins → Marketplace**.
2. Search for **ZenCode** and click **Install**.
3. Restart the IDE when prompted. The restart is required for the plugin to activate.

You can also open the [Marketplace page](https://plugins.jetbrains.com/plugin/35438) directly.

From a downloaded ZIP:

1. Download `ZenCode-<version>-signed.zip` from the
   [Marketplace versions page](https://plugins.jetbrains.com/plugin/35438/versions) or from the
   [latest GitHub release](https://github.com/angelf015/IndentScope/releases/latest), and verify its SHA-256 when the
   release publishes one.
2. Open **Settings → Plugins**, click the gear icon → **Install Plugin from Disk...**, and select the ZIP.
3. Restart the IDE when prompted. The restart is required for the plugin to activate.

## Toggle the guide

The feature can be disabled globally, for example while presenting code:

| Action | macOS | Windows / Linux |
| --- | --- | --- |
| Toggle ZenCode guide | `Cmd+Option+G` | `Ctrl+Alt+G` |

It is also available in **View → Appearance → ZenCode Guide** and in **Find Action** (`Cmd+Shift+A` /
`Ctrl+Shift+A`).

- The global state is persisted across IDE restarts.
- Toggling applies immediately to every open editor. In a project that inherits the global settings it changes the global
  state; in a project with its own settings it changes only that project.
- New editors respect the effective state of their project.
- While disabled, no scope scanning is performed.
- Shortcuts can be reassigned in **Settings → Keymap**.

The status bar also shows a **ZenCode** widget: click it to toggle the guide, or hide it from the status-bar
settings like any other widget.

## Settings

Open **Settings → Editor → ZenCode** to customize the plugin:

| Setting | Default | Description |
| --- | --- | --- |
| Enable ZenCode guide | On | Global toggle, equivalent to the action and the status-bar widget. |
| Keep native indent guides visible | Off | Draws the custom guide without hiding the IDE's indentation guides. |
| Show the guide only in the active editor | Off | Useful with split editors: only the pane with keyboard focus shows the custom guide. |
| Show the guide for scopes that start at column 0 | Off | Draws guides for scopes whose opener starts at column 0, such as top-level DTOs. |
| Show enclosing scopes | Off | Draws the guides of the parent scopes around the current one. |
| Maximum number of guides | 3 | Number of nested guides, from 1 to 10, when enclosing scopes are enabled. |
| Highlight the current scope | Off | Adds a subtle background over the scope that contains the caret. It uses the guide color and never covers the selection or diagnostics. |
| Highlight opacity | 12 % | Background opacity from 5 % to 40 %. |
| Blocks `{ }` | On | Enables guides for brace-delimited scopes, including indentation-only Python blocks. |
| Parentheses `( )` | On | Enables guides for multi-line parentheses. |
| Brackets `[ ]` | On | Enables guides for multi-line brackets. |
| Presets | Default / Compact / High contrast | Quick appearance combinations for stroke width, corner radius and opacity. **Default** also restores the theme color. |
| Stroke width | 1.5 px | Guide thickness, from 1.0 to 4.0 px in 0.5 px steps. |
| Corner radius | 4 px | Rounding of the top and bottom corners, from 0 to 12 px. |
| Opacity | 100 % | Guide opacity from 20 % to 100 %. Enclosing scopes still fade relative to the current guide. |
| Use a custom guide color | Off | Overrides the theme color with a color chosen in the settings panel. |
| Animate guide changes | Off | Adds a short 150 ms fade when the current scope changes. |
| Console editors | Off | Draws the guide in console output editors. |
| Diff editors | Off | Draws the guide in diff viewers. |
| Preview editors | Off | Draws the guide in preview editors, such as search results or code-style previews. |

If a scope type is disabled, the guide falls back outward to the nearest enabled enclosing scope instead of
disappearing. At least one scope type must remain enabled. Main editors are always included; auxiliary editor types are
independent and off by default.

**Presets** change the stroke width, corner radius and opacity only, so switching between them never overrides a chosen
custom color. **Default** also returns to the theme color and is the quickest way to restore the approved look.
**High contrast** is the accessibility preset: the guide uses a single hue and distinguishes levels by position and
opacity, so weight and contrast matter more than hue.

### Project settings

Open **Settings → Editor → ZenCode (Project)** to configure a single project:

- **Use global ZenCode settings** is on by default, so the project follows the global panel.
- While the project inherits, the controls show the current global values. That snapshot is not stored as a project
  override yet.
- Turn inheritance off to enable a full project override. The override starts from the values you were seeing, so a stale
  override left by an earlier session can never silently replace the current global settings.
- **Copy global settings** refreshes the override with the current global values. **Reset to global** returns to
  inheritance and discards the visible project-specific values.
- The override is stored in `.idea/indentScopeProject.xml` and can be committed with the project to share it with the
  team. Files outside a project keep using the global settings.
- In a project with an override, the action and the status-bar widget change only that project. A project that inherits
  toggles the global state.

### Enclosing scopes and animation

Enable **Show enclosing scopes** to draw the chain of parent scopes in addition to the current one. Each parent level is
dimmer than the previous one (100 %, 75 %, 50 %, then 25 %), so the innermost guide remains the focus. **Maximum number
of guides** limits the chain from 1 to 10; the default is 3. The configured **Opacity** multiplies this attenuation, so
a 50 % opacity keeps the same relative fade while making the whole guide lighter.

**Animate guide changes** adds a 150 ms fade from the previous guide to the new one. It is off by default, and it settles
immediately when the document or the settings change.

### Visual robustness

- **Collapsed folds:** when the line that opens the scope or its closing line is hidden by a collapsed fold, the guide
  hides. A fold inside the body keeps the outer guide, and expanding the fold restores it immediately.
- **Soft wrap:** the vertical stroke skips continuation rows whose text starts at or to the left of the guide, so it never
  paints over wrapped content. The first and last rows keep the rounded arms.
- **Multi-line signatures:** when the last parameter and the opening brace share a continuation row, the guide starts
  on the declaration line, so the stroke never crosses the parameter or body text.
- **Multiple carets:** the primary caret defines the current scope. Adding or removing carets refreshes the guide.
- **HiDPI:** stroke width and corner radius are logical pixels. The editor already scales its `Graphics2D`, so applying
  the display scale again would double the size.
- **Column 0:** scopes whose opener has no leading whitespace are opt-in through **Show the guide for scopes that start
  at column 0**. When enabled, the guide is a plain vertical line without arms that runs from just below the opener line
  to just above the closing line, so it never crosses the declaration or its brace. For scopes without a closing
  bracket, such as a top-level Python `def`, it covers the last body line instead.
- **External setting changes:** if **Show indent guides** changes in the IDE while the plugin is active, the native-guide
  policy is reapplied and the latest preference is preserved for when the plugin is disabled.

### Guide color

Without a custom color, the guide follows the active color scheme. You can change it in
**Settings → Editor → Color Scheme → ZenCode**, where it follows the current theme and its light/dark variants.
The resolution order is:

1. Custom color from **Settings → Editor → ZenCode**.
2. **ZenCode guide** color from the active color scheme.
3. The scheme's selected indent-guide color.
4. The scheme's normal indent-guide color.

## Localization

The plugin ships with an English base bundle and a Spanish translation. All user-visible strings follow the IDE
language automatically. The full Spanish documentation is in [README.es.md](README.es.md).

## Scope navigation

The plugin exposes twelve navigation actions. They are available from **Find Action** and **Settings → Keymap**; no
default shortcuts are assigned to avoid conflicts with existing keymaps.

### Textual navigation

These actions use the same detector as the guide, honor the enabled scope types and work in every supported editor:

| Action | Action ID | What it does |
| --- | --- | --- |
| Move to Scope Start | `ZenCode.MoveToScopeStart` | Moves the caret to the first character of the current scope. |
| Move to Scope End | `ZenCode.MoveToScopeEnd` | Moves the caret after the closing bracket, or to the end of the last body line for indentation-only scopes. |
| Move to Parent Scope | `ZenCode.MoveToParentScope` | Moves the caret to the start of the enclosing scope. |
| Move to Previous Sibling Scope | `ZenCode.MoveToPreviousSiblingScope` | Moves the caret to the previous scope at the same indentation level. |
| Move to Next Sibling Scope | `ZenCode.MoveToNextSiblingScope` | Moves the caret to the next scope at the same indentation level. |
| Move to Child Scope | `ZenCode.MoveToChildScope` | Moves the caret to the first direct child scope. |

### Semantic navigation (Java PSI)

When the Java plugin is available, six additional actions use Java PSI for exact ranges and hierarchy:

| Action | Action ID | What it does |
| --- | --- | --- |
| Move to Enclosing Method | `ZenCode.MoveToEnclosingMethod` | Moves the caret to the declaration of the method or constructor that contains the caret. |
| Move to Previous Method | `ZenCode.MoveToPreviousMethod` | Moves the caret to the previous method or constructor in the enclosing class. |
| Move to Next Method | `ZenCode.MoveToNextMethod` | Moves the caret to the next method or constructor in the enclosing class. |
| Move to Enclosing Class | `ZenCode.MoveToEnclosingClass` | Moves the caret to the declaration of the nearest enclosing class. |
| Move to Previous Semantic Sibling | `ZenCode.MoveToPreviousSemanticSibling` | Moves the caret to the previous semantic sibling scope under the same parent. |
| Move to Next Semantic Sibling | `ZenCode.MoveToNextSemanticSibling` | Moves the caret to the next semantic sibling scope under the same parent. |

Without Java PSI (including Kotlin files and IDE distributions without the Java plugin), these six actions are
disabled; the textual actions remain available. Kotlin PSI has been verified at runtime, but Kotlin still uses textual
navigation until a Kotlin provider ships. All navigation moves only the primary caret.

## IdeaVim

The action IDs are stable, so they can be mapped directly from `.ideavimrc`. IdeaVim requires `map`/`nmap` for
`<Action>` mappings; `noremap` does not work with IDE actions:

```vim
" Toggle with <leader>ig (leader defaults to \)
nmap <leader>ig <Action>(IndentScope.ToggleGuide)

" Scope navigation
nmap <leader>zs <Action>(ZenCode.MoveToScopeStart)
nmap <leader>ze <Action>(ZenCode.MoveToScopeEnd)
nmap <leader>zp <Action>(ZenCode.MoveToParentScope)
nmap <leader>zc <Action>(ZenCode.MoveToChildScope)
```

The diagnostic action ID is also stable: `IndentScope.DiagnoseGuide`.

To keep the same macOS shortcut inside Vim:

```vim
nmap <D-A-g> <Action>(IndentScope.ToggleGuide)
```

Useful commands while configuring:

```vim
:actionlist ZenCode
:actionlist IndentScope
:action IndentScope.ToggleGuide
:source ~/.ideavimrc
```

## Requirements

- IntelliJ Platform 2025.2+ (build 252+), including 2025.3 and 2026.x.
- The plugin does not depend on a specific language plugin. It uses only IntelliJ Platform APIs, so it is not tied to
  IntelliJ IDEA.
- Java PSI is optional. Java semantic navigation is available only when the Java plugin is present; the guide, Scope
  Highlight and textual navigation work without it. Kotlin currently uses textual navigation.

| IDE | Status |
| --- | --- |
| IntelliJ IDEA 2025.2.6.3 (IC-252) | Verified with `verifyPlugin` and the platform test suite. |
| IntelliJ IDEA 2025.3.6.1 (IU-253) | Verified with `verifyPlugin`. |
| IntelliJ IDEA 2026.1.5 (IU-261) | Verified with `verifyPlugin`. |
| IntelliJ IDEA 2026.2.3 (IU-262) | Verified with `verifyPlugin`. |
| Android Studio 2026.2.1.8 | Verified opt-in with `verifyPlugin -PverifyAndroidStudio`. |
| PyCharm Community 2025.2.6.3 (PC-252) | Manually verified without the Java plugin: the plugin loads and falls back to textual navigation. |
| WebStorm, Rider, GoLand, PhpStorm | Not individually tested. They share the same platform APIs, so the plugin is expected to work; report any incompatibility in the issue tracker. |

The verifier always includes the oldest supported build (2025.2) and the newest target. Run the same matrix before each
release.

## Known limitations

- By default, ZenCode draws one guide at a time: the innermost enabled scope that contains the primary caret. Enable
  **Show enclosing scopes** to draw the parent scopes as well; additional carets still produce only one chain.
- Scopes that start at column 0 are opt-in. Enable **Show the guide for scopes that start at column 0** when top-level
  declarations should show a guide.
- A scope that opens and closes on the same line intentionally draws no vertical guide.
- A project override applies only inside that project. Files opened outside a project, and projects that inherit, use the
  global settings.
- Scope detection uses the language's brace matcher when available. For plain text and languages without a matcher, a
  lexical fallback covers common string and comment syntaxes, but exotic syntaxes may not be recognized.
- Java semantic navigation requires the Java plugin. Kotlin still uses textual navigation until a Kotlin provider ships.
- Console, diff and preview editors are opt-in and disabled by default.
- The plugin declares `require-restart="true"`, so installing, updating or uninstalling it requires an IDE restart.
- Very large generated files may exceed the scan safety limits and skip a guide.

## Troubleshooting

If the guide does not appear:

1. Open **Tools → Why Is the ZenCode Guide Not Shown?**. The diagnostic lists every check that can hide the guide
   and points at the setting or editor state that must be changed. Use **Copy** to put the report, including the IDE
   and plugin versions and the relevant editor settings, on the clipboard for an issue.
2. Check the status-bar widget or **View → Appearance → ZenCode Guide**; the plugin may be disabled for the current
   project.
3. Column-0 scopes are opt-in. Enable **Show the guide for scopes that start at column 0**.
4. Make sure the current scope type is enabled under **Settings → Editor → ZenCode → Scope types**. At least one type
   must stay on.
5. In a project with an override, open **Settings → Editor → ZenCode (Project)** and confirm that **Use global
   ZenCode settings** is not hiding a different project configuration.
6. A collapsed fold that contains the opener or the closing line hides the guide by design; expand the fold.
7. Very large generated files can exceed the scan safety limit and intentionally show no guide.

When reporting a problem, include the IDE and plugin versions, the operating system, a minimal code sample, the steps to
reproduce it and the IDE log. The issue form is at
[github.com/angelf015/IndentScope/issues](https://github.com/angelf015/IndentScope/issues).

## Build

Requirements: JDK 21. The Gradle wrapper downloads the rest, and the build declares a JDK 21 toolchain explicitly.

```bash
./gradlew build buildPlugin verifyPluginStructure
```

The `build` task also runs ktlint through the `check` lifecycle. The installable ZIP is generated as
`build/distributions/ZenCode-<version>.zip`; signing adds the `-signed` suffix, and that signed file is the release
artifact:

```
build/distributions/ZenCode-<version>-signed.zip
```

Install it from **Settings → Plugins → Install Plugin from Disk**.

ZenCode declares `require-restart="true"`, so the IDE always asks for a restart after installing, updating, or
uninstalling it. Restart when prompted: the guide is active immediately afterwards.

To run a sandbox IDE with the plugin installed:

```bash
./gradlew runIde
```

To check binary compatibility against the supported IDEs:

```bash
./gradlew verifyPlugin
```

Android Studio uses a large installer, so it is opt-in for local verification:

```bash
./gradlew verifyPlugin -PverifyAndroidStudio
```

To generate the coverage report:

```bash
./gradlew koverHtmlReport
./gradlew koverVerify
```

The HTML report is written to `build/reports/kover/html/index.html`. `koverVerify` fails the build if line coverage drops
below 80 % or branch coverage below 50 %. Current coverage is **92.1 % of lines** and **68.7 % of branches**.

## Tests

```bash
./gradlew test
```

The platform tests are split by responsibility: renderer and column-0 geometry, scope detection, settings and project
persistence, status bar/action, and the controller/service lifecycle. They cover the global toggle, native-guide
restoration, persistence, multi-line parentheses and brackets, unbraced scopes that must not borrow an outer block's
closing brace, top-level Python scopes, empty and single-line blocks, mixed indentation, strings/comments with bracket-like
content, backticks, triple quotes, nested comments, Allman-style declarations, settings persistence and migration,
scope-type filtering with outward fallback, the settings panel, the color settings page, the status-bar widget, folded
scopes, folds inside the body, multiple carets, auxiliary editor filtering, external indent-guide changes, real
soft-wrapped editors, controller/service disposal, background editor registration, concurrent registration, the opt-in
column-0 guide with its vertical geometry and a pixel-level check that it avoids both boundary lines, project settings
inheritance, seeding, reset and full overrides, enclosing-scope chains with their fading, the animated transition,
appearance presets with opacity composition, and the diagnostic environment and report.

Pure tests cover the scope detector, fold visibility, editor-kind filtering, soft-wrap path segmentation and guide
geometry without starting the IDE. A bundle test checks English/Spanish key parity, placeholders and non-blank values.
The semantic suite covers Java PSI selection and classification, cache invalidation, method/class/semantic-sibling
navigation, cooperative cancellation and a 300-method stress fixture. The suite currently has **261 tests**
(160 platform/integration, 93 pure and 8 resource tests). Large-file benchmarks live in a separate `performanceTest`
source set with **4 tests**:

```bash
./gradlew performanceTest
```

They resolve 100 000-line Kotlin and Python fixtures and a five-level enclosing-guide chain under a 3 s ceiling; the
release-candidate run took **123–364 ms for the large-file fixtures, 102 ms for the nested chain and 237 ms for index
reuse** on a development Mac. Keeping them out of `./gradlew test` keeps the regular suite fast and deterministic.

## CI and quality

Every push to `main`, pull request, weekly schedule and manual run builds, tests, lints and packages the plugin on
Ubuntu, macOS and Windows. The workflow also validates the Gradle wrapper and publishes the plugin ZIP and the coverage
report as artifacts. Compatibility verification runs on every push to `main`, on a weekly schedule and on demand;
release tags are covered by the Release workflow, which runs the same verification (including Android Studio) before
signing and publishing.

```bash
./gradlew ktlintCheck
./gradlew koverHtmlReport
./gradlew verifyPlugin -PverifyAndroidStudio
```

Formatting rules shared by IntelliJ IDEA and ktlint live in `.editorconfig`, and the CI configuration is defined in
`.github/workflows/build.yml`.

## Project structure

```
src/main/kotlin/
├── CurrentScopeIndentGuideFactoryListener.kt  Editor factory listener
├── EditorFeature.kt                           Minimal editor-feature contract and context
├── FeatureRegistry.kt                         Feature creation, isolation and lifecycle
├── ActiveScopeFeature.kt                      The current-scope guide as the first feature
├── ScopeHighlightFeature.kt                   Optional background over the current scope
├── ScopeNavigation.kt                         Scope resolution for textual navigation targets
├── ScopeNavigationActions.kt                  Move to start/end/parent/sibling/child actions
├── SemanticScopeNavigation.kt                 Method, class and semantic-sibling resolution
├── SemanticScopeNavigationActions.kt          Semantic navigation actions
├── CurrentScopeIndentGuideController.kt       Per-editor state, lifecycle and guide updates
├── ActiveIndentGuideRenderer.kt               Highlighter renderer and rounded path geometry
├── ScopeAnalysis.kt                           Detector and bracket index for one document snapshot
├── ScopeAnalysisCache.kt                      Per-editor cache shared by every feature
├── ScopeProviderRegistry.kt                   Optional provider selection and textual fallback
├── JavaScopeProvider.kt                       Optional Java PSI provider and semantic hierarchy
├── SemanticScope.kt                           Semantic scope model and provider contract
├── TextualScopeProvider.kt                    Textual adapter over the existing detector
├── BracketScanner.kt                          Language-aware bracket scanner and plain-text fallback
├── TextBracketIndex.kt                        One-pass lexical and bracket index for the fallback
├── Cancellation.kt                            Cooperative cancellation for long scans
├── ScopeDetector.kt                           Pure scope resolution, line map and guide model
├── GuideRobustness.kt                         Fold, editor-kind and soft-wrap visibility helpers
├── GuideDiagnostics.kt                         Pure checks behind the “why is the guide hidden” dialog
├── ExplainIndentScopeGuideAction.kt            Tools action and formatted diagnostic dialog
├── IndentScopeService.kt                      Application service: per-editor feature sets and refresh
├── IndentScopeSettings.kt                     Persisted settings, normalization and legacy migration
├── IndentScopeConfigurable.kt                 Settings → Editor → ZenCode panel
├── IndentScopeColors.kt                       Color key and theme-aware color resolution
├── IndentScopeColorSettingsPage.kt            Settings → Editor → Color Scheme page
├── IndentScopeStatusBarWidgetFactory.kt       Status-bar widget factory and quick toggle
├── IndentScopeBundle.kt                       Localized message access
└── ToggleIndentScopeGuideAction.kt            Global Show/Hide action

src/main/resources/
├── META-INF/
│   ├── plugin.xml                             Plugin registration
│   ├── zencode-java.xml                       Optional Java provider descriptor
│   ├── pluginIcon.svg                         Plugin icon (light theme)
│   └── pluginIcon_dark.svg                    Plugin icon (dark theme)
└── messages/
    ├── IndentScopeBundle.properties           English strings
    └── IndentScopeBundle_es.properties        Spanish strings

docs/images/
├── demo.gif                                   Animated demo used by both READMEs
├── method-scope.png                           Method-level guide
├── nested-scopes.png                          Nested blocks
└── lambda-scope.png                           Multi-line lambda

src/test/kotlin/com/access/
├── IndentScopePlatformTestBase.kt             Shared platform fixture and assertions
├── IndentScopeRendererTest.kt                 Renderer, column 0 and soft-wrap tests
├── IndentScopeDetectionTest.kt                Scope detection scenarios across languages
├── IndentScopeSettingsTest.kt                 Settings, project inheritance and persistence
├── IndentScopeStatusBarTest.kt                Status-bar widget and action tests
├── IndentScopeControllerTest.kt               Controller/service lifecycle and robustness
├── IndentScopeDiagnosticsTest.kt              Diagnostic action, editor context and formatting
├── IndentScopeGuideGeometryTest.kt            Pure path geometry tests
├── IndentScopeColorsTest.kt                   Pure color-resolution tests
├── GuideDiagnosticsTest.kt                    Pure diagnostic-check tests
├── ScopeDetectorTest.kt                       Pure detector and visibility tests
├── PluginIconTest.kt                          Plugin icon dimensions and glyph checks
├── ScopeHighlightTest.kt                      Scope Highlight range, opacity, caret and overrides
├── ScopeNavigationTest.kt                     Navigation targets, siblings, folds and carets
├── ScopeAnalysisCacheTest.kt                  Shared analysis reuse and invalidation
├── SemanticScopeTest.kt                       Semantic model, provider contract and textual adapter
├── JavaScopeProviderTest.kt                   Java PSI selection, classification and cache
├── SemanticScopeNavigationTest.kt             Semantic navigation, UI enablement and siblings
├── SemanticScopeStressTest.kt                 300-method navigation and cache stress
├── KotlinPsiSpikeTest.kt                      Kotlin PSI runtime spike
├── CancellationTest.kt                        Lexical and detector cancellation
├── TextualScopeProviderCharacterizationTest.kt Provider vs. detector characterization
└── IndentScopeBundleTest.kt                   English/Spanish resource tests

src/performanceTest/kotlin/com/access/
└── ScopePerformanceTest.kt                    Index-reuse, nested-guide and large-file benchmarks
```

## Support and links

- **Marketplace:** [ZenCode](https://plugins.jetbrains.com/plugin/35438)
- **Documentation:** this README and [README.es.md](README.es.md)
- **Bug reports and feature requests:** [GitHub Issues](https://github.com/angelf015/IndentScope/issues)
- **Releases:** [GitHub Releases](https://github.com/angelf015/IndentScope/releases)
- **Changelog:** [CHANGELOG.md](CHANGELOG.md)

Questions are welcome in the issue tracker as well as bug reports. A dedicated forum will be linked here when GitHub
Discussions is enabled.

## Contributing

Issues and pull requests are welcome at
[github.com/angelf015/IndentScope](https://github.com/angelf015/IndentScope).

## License

Released under the [Apache License 2.0](LICENSE).
