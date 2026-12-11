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

    fun testDiagnosisReusesTheSharedAnalysisCache() {
        val editor = configureBlockEditor()
        activate(editor)
        try {
            val cache = service.analysisCacheFor(editor)
            assertNotNull("The editor must expose its shared analysis cache", cache)
            val buildsBefore = cache!!.analysisBuilds
            assertTrue("The feature should have built an analysis", buildsBefore >= 1)

            val diagnosis = GuideDiagnostics.diagnose(editor)

            assertNotNull("The diagnostic should still resolve the guide", diagnosis.guide)
            assertEquals(
                "The diagnostic must reuse the analysis built by the features",
                buildsBefore,
                cache.analysisBuilds,
            )
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testDiagnosisReportsTextualProviderAndFallback() {
        val editor = configureBlockEditor()
        activate(editor)
        try {
            val diagnosis = GuideDiagnostics.diagnose(editor)
            val provider = requireNotNull(diagnosis.provider) { "The diagnosis must include provider information" }

            assertEquals(ScopeSource.TEXTUAL, provider.source)
            assertEquals(ScopeQuality.HEURISTIC, provider.quality)
            assertTrue(provider.capabilities.ancestors)
            assertTrue(provider.capabilities.children)
            assertFalse(provider.capabilities.classification)
            assertFalse(provider.capabilities.siblings)
            assertFalse(provider.capabilities.editableRanges)

            val report = ExplainIndentScopeGuideAction.format(diagnosis)
            val heuristic = IndentScopeBundle.message("diagnostics.provider.quality.heuristic")
            assertTrue(
                report.contains(
                    IndentScopeBundle.message("diagnostics.provider.textual", heuristic),
                ),
            )
            assertTrue(
                report.contains(IndentScopeBundle.message("diagnostics.provider.fallback")),
            )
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

    fun testDiagnosisReportsScopeHighlightState() {
        val editor = configureBlockEditor()
        activate(editor)
        try {
            val disabled = GuideDiagnostics.diagnose(editor)
            assertEquals(ScopeHighlightState.DISABLED, disabled.highlightState)

            updateSettings {
                showScopeHighlight = true
                scopeHighlightOpacityPercent = 12
            }
            val enabled = GuideDiagnostics.diagnose(editor)
            assertEquals(ScopeHighlightState.VISIBLE, enabled.highlightState)
            assertEquals(12, enabled.highlightOpacityPercent)

            val report = ExplainIndentScopeGuideAction.format(enabled)
            assertTrue(
                report.contains(
                    IndentScopeBundle.message("diagnostics.highlight.visible", 12),
                ),
            )
        } finally {
            updateSettings { showScopeHighlight = false }
            service.editorReleased(editor)
        }
    }

    fun testDiagnosticFormatListsChecksAndEnvironment() {
        val editor = configureBlockEditor()
        activate(editor)
        try {
            val diagnosis = GuideDiagnostics.diagnose(editor)
            val report = ExplainIndentScopeGuideAction.format(diagnosis)
            val environment = requireNotNull(diagnosis.environment) {
                "The diagnostic must collect the environment for the copied report"
            }
            val unknown = IndentScopeBundle.message("diagnostics.environment.unknown")

            assertTrue(report.contains(IndentScopeBundle.message("diagnostics.title.visible")))
            assertTrue(report.contains(IndentScopeBundle.message("diagnostics.check.plugin.pass")))
            assertTrue(report.contains(IndentScopeBundle.message("diagnostics.check.scope.pass", 2, 4)))
            assertTrue(report.contains(IndentScopeBundle.message("diagnostics.caretLine", 3)))
            assertTrue(report.contains(IndentScopeBundle.message("diagnostics.settings.inherited")))
            assertTrue(
                report.contains(
                    IndentScopeBundle.message(
                        "diagnostics.environment.ide",
                        environment.ideName,
                        environment.ideBuild,
                    ),
                ),
            )
            assertTrue(
                report.contains(
                    IndentScopeBundle.message(
                        "diagnostics.environment.plugin",
                        environment.pluginVersion.ifBlank { unknown },
                    ),
                ),
            )
            assertTrue(
                report.contains(
                    IndentScopeBundle.message(
                        "diagnostics.environment.file",
                        environment.fileName,
                        environment.language.ifBlank { unknown },
                    ),
                ),
            )
            assertTrue("The IDE name must be reported", environment.ideName.isNotBlank())
            assertTrue("The IDE build must be reported", environment.ideBuild.isNotBlank())
            assertEquals(
                "The report must carry the build version",
                INDENTSCOPE_VERSION,
                environment.pluginVersion,
            )
            assertTrue("The file name must be reported", environment.fileName.isNotBlank())
            assertFalse("The report must be plain text so it can be copied", report.contains("<html>"))
        } finally {
            service.editorReleased(editor)
        }
    }
}
