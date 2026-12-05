package com.access

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GuideDiagnosticsTest {

    @Test
    fun testVisibleGuidePassesEveryCheck() {
        val diagnosis = GuideDiagnostics.analyze(context())

        assertTrue("All checks should pass", diagnosis.visible)
        assertEquals(2, diagnosis.caretLine)
        assertEquals(ScopeGuide(anchorLine = 1, endLine = 3), diagnosis.guide)
        assertEquals(10, diagnosis.lines.size)
        assertTrue("Every diagnostic line should pass", diagnosis.lines.all { it.passed })
    }

    @Test
    fun testScopeCheckReportsOneBasedLines() {
        val diagnosis = GuideDiagnostics.analyze(context())
        val scope = diagnosis.lines.single { it.check == GuideDiagnosticCheck.SCOPE_FOUND }

        assertEquals(listOf(2, 4), scope.params)
    }

    @Test
    fun testDisabledPluginIsTheBlocker() {
        assertBlocked(
            context(enabled = false),
            GuideDiagnosticCheck.PLUGIN_ENABLED,
        )
    }

    @Test
    fun testDisposedEditorIsTheBlocker() {
        assertBlocked(
            context(disposed = true),
            GuideDiagnosticCheck.EDITOR_OPEN,
        )
    }

    @Test
    fun testOneLineEditorIsTheBlocker() {
        assertBlocked(
            context(oneLineMode = true),
            GuideDiagnosticCheck.EDITOR_MODE,
        )
    }

    @Test
    fun testExcludedEditorKindIsTheBlocker() {
        assertBlocked(
            context(editorKindEnabled = false),
            GuideDiagnosticCheck.EDITOR_TYPE,
        )
    }

    @Test
    fun testMissingControllerIsTheBlocker() {
        assertBlocked(
            context(controllerRegistered = false),
            GuideDiagnosticCheck.CONTROLLER_REGISTERED,
        )
    }

    @Test
    fun testInactiveEditorIsTheBlockerWhenOnlyActiveEditorIsEnabled() {
        assertBlocked(
            context(onlyActiveEditor = true, activeEditor = false),
            GuideDiagnosticCheck.ACTIVE_EDITOR,
        )
    }

    @Test
    fun testNoEnabledScopeTypesIsTheBlocker() {
        assertBlocked(
            context(allowedOpeners = emptySet()),
            GuideDiagnosticCheck.SCOPE_TYPES,
        )
    }

    @Test
    fun testMissingScopeIsTheBlocker() {
        val diagnosis = assertBlocked(
            context(guides = emptyList()),
            GuideDiagnosticCheck.SCOPE_FOUND,
        )

        assertTrue(
            "Column-0 and fold checks are irrelevant when no scope exists",
            diagnosis.lines.single { it.check == GuideDiagnosticCheck.COLUMN_ZERO }.passed,
        )
        assertTrue(diagnosis.lines.single { it.check == GuideDiagnosticCheck.FOLD_VISIBLE }.passed)
    }

    @Test
    fun testColumnZeroGuideIsTheBlockerWhenOptInIsDisabled() {
        val diagnosis = assertBlocked(
            context(
                guides = listOf(ScopeGuide(anchorLine = 0, endLine = 3, columnZero = true)),
                showColumnZeroGuide = false,
            ),
            GuideDiagnosticCheck.COLUMN_ZERO,
        )

        assertTrue(
            "A fold is not the reason when the guide is column-zero only",
            diagnosis.lines.single { it.check == GuideDiagnosticCheck.FOLD_VISIBLE }.passed,
        )
    }

    @Test
    fun testColumnZeroRemainsTheBlockerWhenTheOnlyOtherGuideIsFolded() {
        assertBlocked(
            context(
                guides = listOf(
                    ScopeGuide(anchorLine = 0, endLine = 1, columnZero = true),
                    ScopeGuide(anchorLine = 1, endLine = 5),
                ),
                folds = listOf(FoldedLineRange(startLine = 4, endLine = 5)),
                showColumnZeroGuide = false,
            ),
            GuideDiagnosticCheck.COLUMN_ZERO,
        )
    }

    @Test
    fun testFoldIsTheBlockerWhenBothEndsAreHidden() {
        assertBlocked(
            context(
                guides = listOf(ScopeGuide(anchorLine = 0, endLine = 3)),
                folds = listOf(FoldedLineRange(startLine = 0, endLine = 3)),
            ),
            GuideDiagnosticCheck.FOLD_VISIBLE,
        )
    }

    @Test
    fun testFoldInsideScopeKeepsGuideVisible() {
        val diagnosis = GuideDiagnostics.analyze(
            context(
                guides = listOf(ScopeGuide(anchorLine = 0, endLine = 5)),
                folds = listOf(FoldedLineRange(startLine = 2, endLine = 3)),
            ),
        )

        assertTrue("A fold inside the scope must not hide the guide", diagnosis.visible)
    }

    @Test
    fun testSettingsSourceAndNativeGuidesAreReported() {
        val diagnosis = GuideDiagnostics.analyze(
            context(
                settingsSource = GuideSettingsSource.PROJECT_OVERRIDE,
                nativeGuidesVisible = false,
            ),
        )

        assertEquals(GuideSettingsSource.PROJECT_OVERRIDE, diagnosis.settingsSource)
        assertTrue("The diagnostic must warn when native guides are also hidden", diagnosis.nativeGuidesHidden)
    }

    @Test
    fun testVisibleNativeGuidesAreReported() {
        val diagnosis = GuideDiagnostics.analyze(context(nativeGuidesVisible = true))

        assertFalse(diagnosis.nativeGuidesHidden)
    }

    @Test
    fun testFailedCheckHasAFailureMessageKey() {
        val diagnosis = GuideDiagnostics.analyze(context(enabled = false))
        val plugin = diagnosis.lines.single { it.check == GuideDiagnosticCheck.PLUGIN_ENABLED }

        assertFalse(plugin.passed)
        assertEquals("diagnostics.check.plugin.fail", plugin.messageKey)
        assertNotNull(plugin.messageKey)
    }

    private fun assertBlocked(
        context: GuideDiagnosticContext,
        check: GuideDiagnosticCheck,
    ): GuideDiagnosis {
        val diagnosis = GuideDiagnostics.analyze(context)
        val line = diagnosis.lines.single { it.check == check }

        assertFalse("$check should fail", line.passed)
        assertFalse("The guide should be hidden", diagnosis.visible)
        return diagnosis
    }

    private fun context(
        caretLine: Int = 2,
        enabled: Boolean = true,
        disposed: Boolean = false,
        oneLineMode: Boolean = false,
        editorKindEnabled: Boolean = true,
        controllerRegistered: Boolean = true,
        onlyActiveEditor: Boolean = false,
        activeEditor: Boolean = true,
        allowedOpeners: Set<Char> = setOf('{', '(', '['),
        showColumnZeroGuide: Boolean = true,
        guides: List<ScopeGuide> = listOf(ScopeGuide(anchorLine = 1, endLine = 3)),
        folds: List<FoldedLineRange> = emptyList(),
        settingsSource: GuideSettingsSource = GuideSettingsSource.PROJECT_INHERITED,
        nativeGuidesVisible: Boolean = false,
    ): GuideDiagnosticContext = GuideDiagnosticContext(
        caretLine = caretLine,
        enabled = enabled,
        disposed = disposed,
        oneLineMode = oneLineMode,
        editorKindEnabled = editorKindEnabled,
        controllerRegistered = controllerRegistered,
        onlyActiveEditor = onlyActiveEditor,
        activeEditor = activeEditor,
        allowedOpeners = allowedOpeners,
        showColumnZeroGuide = showColumnZeroGuide,
        guides = guides,
        folds = folds,
        settingsSource = settingsSource,
        nativeGuidesVisible = nativeGuidesVisible,
    )
}
