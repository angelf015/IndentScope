package com.access

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.editor.EditorFactory
import com.intellij.openapi.editor.EditorKind
import com.intellij.openapi.editor.LogicalPosition
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.openapi.editor.ex.EditorSettingsExternalizable
import com.intellij.testFramework.PlatformTestUtil
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import javax.xml.parsers.DocumentBuilderFactory

class IndentScopeControllerTest : IndentScopePlatformTestBase() {

    fun testPluginDescriptorRequiresRestart() {
        val descriptor = javaClass.getResourceAsStream("/META-INF/plugin.xml")
        assertNotNull("Plugin descriptor should be available in tests", descriptor)
        val document = descriptor!!.use {
            DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(it)
        }
        assertEquals(
            "The plugin must require a restart so it activates right after installation",
            "true",
            document.documentElement.getAttribute("require-restart"),
        )
        assertEquals(
            "The public plugin name must be ZenCode",
            "ZenCode",
            document.getElementsByTagName("name").item(0).textContent,
        )
        assertEquals(
            "The plugin ID must stay stable across the rebranding",
            "com.access.IndentScope",
            document.getElementsByTagName("id").item(0).textContent,
        )
        assertEquals(
            "Settings must be registered under Editor",
            1,
            document.getElementsByTagName("applicationConfigurable").length,
        )
        assertEquals(
            "editor",
            (document.getElementsByTagName("applicationConfigurable").item(0) as org.w3c.dom.Element)
                .getAttribute("parentId"),
        )
        assertEquals(
            "com.access.IndentScope.settings",
            (document.getElementsByTagName("applicationConfigurable").item(0) as org.w3c.dom.Element)
                .getAttribute("id"),
        )
        assertEquals(
            "The project override must be registered under Editor",
            1,
            document.getElementsByTagName("projectConfigurable").length,
        )
        assertEquals(
            "editor",
            (document.getElementsByTagName("projectConfigurable").item(0) as org.w3c.dom.Element)
                .getAttribute("parentId"),
        )
        assertEquals(
            "com.access.IndentScope.projectSettings",
            (document.getElementsByTagName("projectConfigurable").item(0) as org.w3c.dom.Element)
                .getAttribute("id"),
        )
        assertEquals(
            "The color settings page must be registered",
            1,
            document.getElementsByTagName("colorSettingsPage").length,
        )
        assertEquals(
            "The status bar widget must be registered",
            1,
            document.getElementsByTagName("statusBarWidgetFactory").length,
        )
        assertEquals(
            "User-visible strings are loaded from the plugin bundle",
            "messages.IndentScopeBundle",
            document.getElementsByTagName("resource-bundle").item(0).textContent,
        )
    }

    fun testNativeIndentGuideSettingIsPerEditor() {
        myFixture.configureByText("Example.txt", "a\nb\n")
        val first = myFixture.editor as EditorEx
        val second = EditorFactory.getInstance().createEditor(first.document, project) as EditorEx
        try {
            first.settings.isIndentGuidesShown = true
            second.settings.isIndentGuidesShown = true
            first.settings.isIndentGuidesShown = false
            assertTrue(
                "Changing one editor's setting must not affect another editor",
                second.settings.isIndentGuidesShown,
            )
        } finally {
            first.settings.isIndentGuidesShown = true
            second.settings.isIndentGuidesShown = true
            service.editorReleased(first)
            service.editorReleased(second)
            EditorFactory.getInstance().releaseEditor(second)
        }
    }

    fun testReenablingRestoresCustomGuide() {
        val editor = configureBlockEditor()
        activate(editor)
        try {
            assertTrue("Custom guide should be visible when enabled", hasCustomGuide(editor))
            assertFalse("Native guides should be hidden when enabled", editor.settings.isIndentGuidesShown)

            service.enabled = false
            assertFalse("Custom guide should be removed when disabled", hasCustomGuide(editor))
            assertTrue("Native guides should be restored when disabled", editor.settings.isIndentGuidesShown)

            service.enabled = true
            assertTrue("Custom guide should come back when re-enabled", hasCustomGuide(editor))
            assertFalse("Native guides should be hidden again", editor.settings.isIndentGuidesShown)
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testRegisterOpenEditorsCoversExistingEditors() {
        val editor = configureBlockEditor()
        service.editorReleased(editor)
        try {
            assertFalse("Editor should start without a controller", hasCustomGuide(editor))

            service.registerOpenEditors()

            assertTrue("Registering open editors should install the guide", hasCustomGuide(editor))
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testToggleAppliesToAllOpenEditors() {
        val first = configureBlockEditor()
        val second = EditorFactory.getInstance().createEditor(first.document, project) as EditorEx
        second.caretModel.moveToLogicalPosition(LogicalPosition(2, 8))
        activate(first)
        // The listener may have registered the second editor already; recreate its
        // controller so the caret position used for the first update is deterministic.
        service.editorReleased(second)
        service.editorCreated(second)
        try {
            assertTrue("First editor should show the guide", hasCustomGuide(first))
            assertTrue("Second editor should show the guide", hasCustomGuide(second))
            assertFalse(first.settings.isIndentGuidesShown)
            assertFalse(second.settings.isIndentGuidesShown)

            service.enabled = false
            assertFalse("First editor should hide the guide", hasCustomGuide(first))
            assertFalse("Second editor should hide the guide", hasCustomGuide(second))
            assertTrue("First editor should restore native guides", first.settings.isIndentGuidesShown)
            assertTrue("Second editor should restore native guides", second.settings.isIndentGuidesShown)

            service.enabled = true
            assertTrue("First editor should show the guide again", hasCustomGuide(first))
            assertTrue("Second editor should show the guide again", hasCustomGuide(second))
            assertFalse(first.settings.isIndentGuidesShown)
            assertFalse(second.settings.isIndentGuidesShown)
        } finally {
            service.editorReleased(first)
            service.editorReleased(second)
            EditorFactory.getInstance().releaseEditor(second)
        }
    }

    fun testCollapsedScopeHidesGuideUntilExpanded() {
        val editor = configureBlockEditor()
        activate(editor)
        try {
            val region = foldLines(editor, startLine = 0, endLine = 4)
            assertFalse("The fold region should be collapsed", region.isExpanded)
            assertEquals(1, editor.foldingModel.allFoldRegions.size)
            PlatformTestUtil.waitForAlarm(30)

            assertNull(
                "A guide whose opening and closing lines are collapsed has no visible extent",
                customGuide(editor),
            )

            editor.foldingModel.runBatchFoldingOperation { region.isExpanded = true }
            PlatformTestUtil.waitForAlarm(30)

            // Expanding restores the caret to the nested block it came from.
            assertGuideSpansLines(editor, startLine = 1, endLine = 3)
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testFoldInsideScopeKeepsGuide() {
        myFixture.configureByText(
            "Example.txt",
            """
            fun main() {
                val a = 1
                if (true) {
                    doWork()
                }
                val b = 2
            }
            """.trimIndent(),
        )
        val editor = myFixture.editor as EditorEx
        editor.caretModel.moveToLogicalPosition(LogicalPosition(5, 8))
        activate(editor)
        try {
            foldLines(editor, startLine = 2, endLine = 3)
            PlatformTestUtil.waitForAlarm(30)

            assertGuideSpansLines(editor, startLine = 0, endLine = 6)
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testPrimaryCaretDrivesGuideWithMultipleCarets() {
        myFixture.configureByText(
            "Example.txt",
            """
            class Example {
                fun run() {
                    work()
                }
                fun other() {
                    otherWork()
                }
            }
            """.trimIndent(),
        )
        val editor = myFixture.editor as EditorEx
        editor.caretModel.moveToLogicalPosition(LogicalPosition(2, 8))
        activate(editor)
        try {
            assertGuideSpansLines(editor, startLine = 1, endLine = 3)

            val secondary = editor.caretModel.addCaret(LogicalPosition(5, 8), false)
            assertNotNull("The fixture editor should support multiple carets", secondary)
            PlatformTestUtil.waitForAlarm(30)

            assertGuideSpansLines(
                editor,
                startLine = 1,
                endLine = 3,
            )

            val newPrimary = editor.caretModel.addCaret(LogicalPosition(5, 12), true)
            assertNotNull(newPrimary)
            PlatformTestUtil.waitForAlarm(30)

            assertGuideSpansLines(editor, startLine = 4, endLine = 6)
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testEnclosingScopesAreOptInByDefault() {
        val editor = configureDeepBlockEditor()
        activate(editor)
        try {
            assertEquals(
                "Only the innermost guide is shown unless enclosing scopes are enabled",
                1,
                customGuides(editor).size,
            )
            assertGuideSpansLines(editor, startLine = 2, endLine = 4)
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testEnclosingScopesShowNestedGuides() {
        updateSettings { showEnclosingScopes = true }
        val editor = configureDeepBlockEditor()
        activate(editor)
        try {
            assertGuideRanges(
                editor,
                listOf(
                    0 to 6,
                    1 to 5,
                    2 to 4,
                ),
            )
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testEnclosingScopeLimitIsApplied() {
        updateSettings {
            showEnclosingScopes = true
            maxEnclosingScopes = 2
        }
        val editor = configureDeepBlockEditor()
        activate(editor)
        try {
            assertGuideRanges(
                editor,
                listOf(
                    1 to 5,
                    2 to 4,
                ),
            )
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testEnclosingScopesAreAttenuated() {
        updateSettings { showEnclosingScopes = true }
        val editor = configureDeepBlockEditor()
        activate(editor)
        try {
            val document = editor.document
            val renderers = customGuides(editor).associate { highlighter ->
                highlighter.startOffset to (highlighter.customRenderer as ActiveIndentGuideRenderer)
            }

            assertEquals(
                1f,
                renderers.getValue(document.getLineStartOffset(2)).alpha,
            )
            assertEquals(
                "The method guide should be dimmer than the active scope",
                0.75f,
                renderers.getValue(document.getLineStartOffset(1)).alpha,
            )
            assertEquals(
                "The class guide should be dimmer still",
                0.5f,
                renderers.getValue(document.getLineStartOffset(0)).alpha,
            )
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testOpacityMultipliesEnclosingAttenuation() {
        updateSettings {
            showEnclosingScopes = true
            opacityPercent = 50
        }
        val editor = configureDeepBlockEditor()
        activate(editor)
        try {
            val document = editor.document
            val renderers = customGuides(editor).associate { highlighter ->
                highlighter.startOffset to (highlighter.customRenderer as ActiveIndentGuideRenderer)
            }

            assertEquals(
                "The innermost guide must use the configured opacity",
                0.5f,
                renderers.getValue(document.getLineStartOffset(2)).alpha,
            )
            assertEquals(
                "The parent guide must combine opacity and depth attenuation",
                0.375f,
                renderers.getValue(document.getLineStartOffset(1)).alpha,
            )
            assertEquals(
                "The outer guide must combine both factors as well",
                0.25f,
                renderers.getValue(document.getLineStartOffset(0)).alpha,
            )
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testAnimatedScopeChangeSettlesOnNewGuide() {
        updateSettings { animateScopeChanges = true }
        val editor = configureBlockEditor()
        activate(editor)
        try {
            assertGuideSpansLines(editor, startLine = 1, endLine = 3)

            editor.caretModel.moveToLogicalPosition(LogicalPosition(0, 4))
            PlatformTestUtil.waitForAlarm(500)

            assertEquals(
                "The fade must leave only the new guide",
                1,
                customGuides(editor).size,
            )
            assertGuideSpansLines(editor, startLine = 0, endLine = 4)
        } finally {
            updateSettings { animateScopeChanges = false }
            service.editorReleased(editor)
        }
    }

    fun testPreviewEditorIsFilteredByDefaultAndCanBeEnabled() {
        val document = EditorFactory.getInstance().createDocument(
            "fun main() {\n    if (true) {\n        doWork()\n    }\n}\n",
        )
        val editor = EditorFactory.getInstance()
            .createEditor(document, project, EditorKind.PREVIEW) as EditorEx
        editor.settings.isIndentGuidesShown = true
        editor.caretModel.moveToLogicalPosition(LogicalPosition(2, 8))
        service.editorReleased(editor)

        try {
            updateSettings {
                showBraceScopes = true
                showInPreviewEditors = false
            }
            service.editorCreated(editor)

            assertNull(
                "Preview editors are ignored unless explicitly enabled",
                customGuide(editor),
            )
            assertTrue("Native guides must not be hidden in ignored editors", editor.settings.isIndentGuidesShown)

            updateSettings { showInPreviewEditors = true }

            assertGuideSpansLines(editor, startLine = 1, endLine = 3)
            assertFalse("The enabled preview editor follows the native-guide policy", editor.settings.isIndentGuidesShown)
        } finally {
            service.editorReleased(editor)
            EditorFactory.getInstance().releaseEditor(editor)
        }
    }

    fun testExternalShowIndentGuidesChangeReappliesPolicy() {
        val editor = configureBlockEditor()
        val externalSettings = EditorSettingsExternalizable.getInstance()
        val originalExternalValue = externalSettings.isIndentGuidesShown
        activate(editor)
        try {
            assertFalse(editor.settings.isIndentGuidesShown)

            externalSettings.isIndentGuidesShown = true
            PlatformTestUtil.dispatchAllEventsInIdeEventQueue()

            assertFalse(
                "The plugin's native-guide policy must survive an external Show indent guides change",
                editor.settings.isIndentGuidesShown,
            )

            service.enabled = false
            assertTrue(
                "Disabling the plugin restores the user's latest external preference",
                editor.settings.isIndentGuidesShown,
            )
        } finally {
            externalSettings.isIndentGuidesShown = originalExternalValue
            service.editorReleased(editor)
        }
    }

    fun testHighlighterIsReusedAndRendererRefreshedWhenSettingsChange() {
        val editor = configureBlockEditor()
        activate(editor)
        try {
            val highlighter = customGuide(editor)
            assertNotNull("Custom guide should be visible", highlighter)
            val initialRenderer = highlighter!!.customRenderer as ActiveIndentGuideRenderer
            assertNull("No custom color is configured initially", initialRenderer.customColor)

            updateSettings {
                customColorEnabled = true
                customColorRgb = 0xFF0000
                strokeWidth = 3.0
            }

            val updated = customGuide(editor)
            assertSame(
                "The same scope should keep and reuse its RangeHighlighter",
                highlighter,
                updated,
            )
            val updatedRenderer = updated!!.customRenderer as ActiveIndentGuideRenderer
            assertEquals(
                "Changing settings must refresh the renderer on the reused highlighter",
                java.awt.Color(0xFF0000),
                updatedRenderer.customColor,
            )
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testDocumentEditInvalidatesCachedScope() {
        val editor = configureBlockEditor()
        activate(editor)
        try {
            assertGuideSpansLines(editor, startLine = 1, endLine = 3)

            val document = editor.document
            com.intellij.openapi.command.WriteCommandAction.runWriteCommandAction(project) {
                document.insertString(document.getLineEndOffset(2), "\n        val y = 2")
            }
            PlatformTestUtil.waitForAlarm(50)

            assertGuideSpansLines(editor, startLine = 1, endLine = 4)
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testPaintedGuideFollowsLinesInsertedAboveBeforeTheUpdate() {
        val editor = configureBlockEditor()
        activate(editor)
        try {
            com.intellij.openapi.command.WriteCommandAction.runWriteCommandAction(project) {
                editor.document.insertString(0, "\n\n")
            }

            val renderer = customGuide(editor)!!.customRenderer as ActiveIndentGuideRenderer
            assertEquals("The painted guide must move with its scope", 3, renderer.anchorLine)
            assertEquals(5, renderer.endLine)
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testTypingBurstOnLargeDocumentRebuildsOnceAfterThePause() {
        IndentScopeSettings.getInstance().enabled = true
        myFixture.configureByText("Example.txt", "line\n".repeat(100_000))
        val editor = myFixture.editor as EditorEx
        service.editorReleased(editor)
        val cache = ScopeAnalysisCache(editor)
        val controller = CurrentScopeIndentGuideController(editor, cache)
        try {
            controller.onSettingsChanged()
            val builds = cache.analysisBuilds

            repeat(5) {
                com.intellij.openapi.command.WriteCommandAction.runWriteCommandAction(project) {
                    editor.document.insertString(0, "x")
                }
                PlatformTestUtil.waitForAlarm(50)
            }
            assertEquals("Keystrokes closer than the rebuild delay must not rebuild", builds, cache.analysisBuilds)

            PlatformTestUtil.waitForAlarm(400)
            assertEquals("The pause rebuilds once for the whole burst", builds + 1, cache.analysisBuilds)
        } finally {
            controller.dispose()
        }
    }

    fun testReleasedEditorIsRemovedFromService() {
        myFixture.configureByText(
            "Example.txt",
            "fun main() {\n    work()\n}\n",
        )
        val editor = myFixture.editor as EditorEx
        editor.caretModel.moveToLogicalPosition(LogicalPosition(1, 4))
        service.editorCreated(editor)
        val before = service.registeredControllerCount()
        assertTrue("The fixture editor should have a controller", before > 0)

        service.editorReleased(editor)

        assertEquals(
            "Releasing an editor must remove its controller from the service map",
            before - 1,
            service.registeredControllerCount(),
        )
    }

    fun testControllerDisposeRestoresNativeGuides() {
        val editor = configureBlockEditor()
        // Detach the application-level controller so this test owns the editor lifecycle.
        service.editorReleased(editor)
        editor.settings.isIndentGuidesShown = true

        val controller = CurrentScopeIndentGuideController(editor)
        try {
            controller.onSettingsChanged()
            assertTrue("The controller should paint the custom guide", hasCustomGuide(editor))
            assertFalse(
                "The controller should hide native guides while active",
                editor.settings.isIndentGuidesShown,
            )

            controller.dispose()

            assertFalse("Disposing the controller must remove its guide", hasCustomGuide(editor))
            assertTrue(
                "Disposing the controller must restore native guides",
                editor.settings.isIndentGuidesShown,
            )
        } finally {
            controller.dispose()
            service.editorReleased(editor)
        }
    }

    fun testServiceDisposeRemovesAllControllers() {
        val editor = configureBlockEditor()
        service.editorReleased(editor)

        val localService = IndentScopeService()
        try {
            localService.editorCreated(editor)
            assertTrue("The service should register the editor", localService.hasController(editor))
            assertEquals(1, localService.registeredControllerCount())

            localService.dispose()

            assertEquals(
                "Disposing the service must clear its controller map",
                0,
                localService.registeredControllerCount(),
            )
            assertFalse("A disposed service must not keep the editor", localService.hasController(editor))
        } finally {
            localService.dispose()
            service.editorReleased(editor)
        }
    }

    fun testBackgroundEditorRegistrationIsDispatchedToEdt() {
        val editor = configureBlockEditor()
        service.editorReleased(editor)
        val registered = CountDownLatch(1)
        try {
            ApplicationManager.getApplication().executeOnPooledThread {
                service.editorCreated(editor)
                registered.countDown()
            }
            assertTrue(
                "Background registration should finish",
                registered.await(5, TimeUnit.SECONDS),
            )

            PlatformTestUtil.dispatchAllEventsInIdeEventQueue()

            assertTrue(
                "Background registration must be applied on the EDT",
                service.hasController(editor),
            )
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testConcurrentEditorRegistrationCreatesSingleController() {
        val editor = configureBlockEditor()
        service.editorReleased(editor)
        val threads = 4
        val done = CountDownLatch(threads)
        try {
            repeat(threads) {
                ApplicationManager.getApplication().executeOnPooledThread {
                    service.editorCreated(editor)
                    done.countDown()
                }
            }
            assertTrue(
                "Concurrent registrations should finish",
                done.await(5, TimeUnit.SECONDS),
            )

            PlatformTestUtil.dispatchAllEventsInIdeEventQueue()

            assertTrue("The editor must be registered", service.hasController(editor))
            assertEquals(
                "Concurrent registration must not create duplicate guides",
                1,
                editor.markupModel.allHighlighters.count { it.customRenderer is ActiveIndentGuideRenderer },
            )
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testUpdateFailureRestoresNativeGuides() {
        val editor = configureBlockEditor()
        service.editorReleased(editor)
        val controller = CurrentScopeIndentGuideController(editor)
        try {
            controller.onSettingsChanged()
            assertFalse(
                "An active custom guide hides the native guides",
                editor.settings.isIndentGuidesShown,
            )
            assertTrue("The custom guide should be painted", hasCustomGuide(editor))

            controller.recoverFromUpdateFailure(IllegalStateException("simulated renderer failure"))

            assertTrue(
                "A failed update must never leave the editor without native guides",
                editor.settings.isIndentGuidesShown,
            )
            assertFalse(
                "A failed update must remove the partial custom guide",
                hasCustomGuide(editor),
            )
        } finally {
            controller.dispose()
            editor.settings.isIndentGuidesShown = true
        }
    }
}
