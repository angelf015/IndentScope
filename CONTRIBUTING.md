# Contributing to IndentScope

Thanks for helping improve IndentScope. Bug reports, feature requests and pull requests are welcome.

## Before you start

- Open an issue for behavior changes or larger features so the approach can be discussed first.
- Keep changes focused. A pull request should solve one problem and include tests for the changed behavior.
- Do not commit certificates, private keys, `local.properties`, IDE configuration or generated `build/` output.
- Keep the vendor/organization `NeoPlus`, `sinceBuild=252`, `require-restart="true"` and the opt-in column-0 guide unless
  the change is explicitly about them.

## Development setup

Requirements: JDK 21. The Gradle wrapper downloads the rest.

```bash
./gradlew test
./gradlew ktlintCheck
./gradlew verifyPluginStructure
```

To try the plugin in a sandbox IDE:

```bash
./gradlew runIde
```

Large-file benchmarks live in a separate source set:

```bash
./gradlew performanceTest
```

## Tests

- Pure tests stay independent from the IDE and live in `ScopeDetectorTest`, `IndentScopeColorsTest` and
  `IndentScopeGuideGeometryTest`.
- Platform tests extend `IndentScopePlatformTestBase` and are grouped by responsibility: renderer, detection, settings,
  status bar/action and controller lifecycle.
- New behavior needs a regression test. A bug fix should fail before the fix and pass afterwards.
- Run the full `./gradlew test ktlintCheck` before opening a pull request.

## Style

The project uses the Kotlin style shared by IntelliJ IDEA and ktlint. Rules live in `.editorconfig`; run
`./gradlew ktlintFormat` to apply them.

## Pull requests

Include:

- a short description of the problem and the fix;
- the linked issue, when one exists;
- the tests you ran;
- screenshots or a short recording for visual changes;
- any compatibility or migration note.

By contributing you agree that your contribution is licensed under the Apache License 2.0.
