package com.access

import com.intellij.openapi.actionSystem.ActionManager

class IndentScopeDiagnosticsTest : IndentScopePlatformTestBase() {

    fun testDiagnosisFindsVisibleGuide() {
        val editor = configureBlockEditor()
        activate(editor)
        try {
            val diagnosis = GuideDiagnostics.diagnose(editor)

            assertTrue("The guide should be visible", diagnosis.visible)
            val guide = requireNotNull(diagnosis.guide) { "A guide should be resolved" }
            assertEquals(1, guide.anchorLine)
            assertEquals(3, guide.endLine)
            assertTrue("Every check should pass", diagnosis.lines.all { it.passed })
            assertEquals(GuideSettingsSource.PROJECT_INHERITED, diagnosis.settingsSource)
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testDiagnosisExplainsColumnZeroOptIn() {
        updateSettings { showColumnZeroGuide = false }
        val editor = configureTopLevelDtoEditor()
        activate(editor)
        try {
            val diagnosis = GuideDiagnostics.diagnose(editor)
            val columnZero = diagnosis.lines.single { it.check == GuideDiagnosticCheck.COLUMN_ZERO }

            assertFalse("The column-0 guide is opt-in", diagnosis.visible)
            assertFalse("The diagnostic should point at the column-0 setting", columnZero.passed)
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testDiagnosisExplainsDisabledPlugin() {
        val editor = configureBlockEditor()
        activate(editor)
        try {
            IndentScopeSettings.getInstance().enabled = false

            val diagnosis = GuideDiagnostics.diagnose(editor)
            val plugin = diagnosis.lines.single { it.check == GuideDiagnosticCheck.PLUGIN_ENABLED }

            assertFalse(diagnosis.visible)
            assertFalse(plugin.passed)
        } finally {
            IndentScopeSettings.getInstance().enabled = true
            service.editorReleased(editor)
        }
    }

    fun testDiagnosisExplainsMissingController() {
        val editor = configureBlockEditor()
        service.editorReleased(editor)
        try {
            val diagnosis = GuideDiagnostics.diagnose(editor)
            val controller = diagnosis.lines.single { it.check == GuideDiagnosticCheck.CONTROLLER_REGISTERED }

            assertFalse(diagnosis.visible)
            assertFalse("The editor has no controller", controller.passed)
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testDiagnosisReportsProjectOverride() {
        val projectSettings = IndentScopeProjectSettings.getInstance(project)
        projectSettings.apply(projectSettings.getState().copy(useGlobalSettings = false))

        val editor = configureBlockEditor()
        activate(editor)
        try {
            val diagnosis = GuideDiagnostics.diagnose(editor)

            assertEquals(GuideSettingsSource.PROJECT_OVERRIDE, diagnosis.settingsSource)
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testDiagnosticActionIsRegistered() {
        val action = ActionManager.getInstance().getAction("IndentScope.DiagnoseGuide")

        assertNotNull("The diagnostic action must be registered", action)
        assertTrue(action is ExplainIndentScopeGuideAction)
    }

    fun testDiagnosticFormatListsChecks() {
        val editor = configureBlockEditor()
        activate(editor)
        try {
            val html = ExplainIndentScopeGuideAction.format(GuideDiagnostics.diagnose(editor))

            assertTrue(html.contains(IndentScopeBundle.message("diagnostics.title.visible")))
            assertTrue(html.contains(IndentScopeBundle.message("diagnostics.check.plugin.pass")))
            assertTrue(html.contains(IndentScopeBundle.message("diagnostics.check.scope.pass", 2, 4)))
            assertTrue(html.contains(IndentScopeBundle.message("diagnostics.caretLine", 3)))
            assertTrue(html.contains(IndentScopeBundle.message("diagnostics.settings.inherited")))
        } finally {
            service.editorReleased(editor)
        }
    }
}
