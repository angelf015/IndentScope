package com.access

import com.intellij.openapi.editor.LogicalPosition
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.ui.components.JBCheckBox
import com.intellij.util.xmlb.XmlSerializer

class IndentScopeSettingsTest : IndentScopePlatformTestBase() {

    fun testSettingsDefaultToEnabledAndPersistState() {
        val settings = IndentScopeSettings.getInstance()
        settings.apply(IndentScopeSettings.State())

        assertTrue("The guide is enabled by default", settings.enabled)
        assertFalse(
            "Guides for scopes starting at column 0 are off by default",
            settings.getState().showColumnZeroGuide,
        )
        assertEquals(IndentScopeSettings.State(), settings.getState())

        settings.enabled = false
        assertFalse(settings.enabled)
        assertFalse(
            "The exported PersistentStateComponent state must carry the toggle",
            settings.getState().enabled,
        )

        settings.enabled = true
        assertTrue(settings.getState().enabled)
    }

    fun testOpacityDefaultsToFullAndIsNormalized() {
        assertEquals(
            "The approved look uses the full opacity by default",
            IndentScopeSettings.DEFAULT_OPACITY_PERCENT,
            IndentScopeSettings.State().opacityPercent,
        )

        val tooLow = IndentScopeSettings.normalizeState(
            IndentScopeSettings.State(opacityPercent = 0),
        )
        assertEquals(IndentScopeSettings.MIN_OPACITY_PERCENT, tooLow.opacityPercent)

        val tooHigh = IndentScopeSettings.normalizeState(
            IndentScopeSettings.State(opacityPercent = 150),
        )
        assertEquals(IndentScopeSettings.MAX_OPACITY_PERCENT, tooHigh.opacityPercent)
    }

    fun testScopeHighlightIsOptInAndItsOpacityIsNormalized() {
        val defaults = IndentScopeSettings.State()

        assertFalse("Scope Highlight must be off by default", defaults.showScopeHighlight)
        assertEquals(
            IndentScopeSettings.DEFAULT_SCOPE_HIGHLIGHT_OPACITY_PERCENT,
            defaults.scopeHighlightOpacityPercent,
        )

        val tooLow = IndentScopeSettings.normalizeState(
            IndentScopeSettings.State(scopeHighlightOpacityPercent = 0),
        )
        assertEquals(
            IndentScopeSettings.MIN_SCOPE_HIGHLIGHT_OPACITY_PERCENT,
            tooLow.scopeHighlightOpacityPercent,
        )

        val tooHigh = IndentScopeSettings.normalizeState(
            IndentScopeSettings.State(scopeHighlightOpacityPercent = 90),
        )
        assertEquals(
            IndentScopeSettings.MAX_SCOPE_HIGHLIGHT_OPACITY_PERCENT,
            tooHigh.scopeHighlightOpacityPercent,
        )
    }

    fun testScopeHighlightSurvivesTheDraftCopy() {
        val source = IndentScopeSettings.State(
            showScopeHighlight = true,
            scopeHighlightOpacityPercent = 25,
        )
        val target = IndentScopeSettings.State()

        target.copyFrom(source)

        assertTrue(target.showScopeHighlight)
        assertEquals(25, target.scopeHighlightOpacityPercent)
    }

    fun testAppearancePresetsApplyGeometryAndOpacity() {
        val state = IndentScopeSettings.State(
            customColorEnabled = true,
            customColorRgb = 0x123456,
        )

        IndentScopeAppearancePreset.COMPACT.applyTo(state)
        assertEquals(1.0, state.strokeWidth, 0.001)
        assertEquals(2, state.cornerRadius)
        assertEquals(90, state.opacityPercent)
        assertTrue("Named presets keep the chosen color", state.customColorEnabled)
        assertEquals(0x123456, state.customColorRgb)

        IndentScopeAppearancePreset.HIGH_CONTRAST.applyTo(state)
        assertEquals(2.5, state.strokeWidth, 0.001)
        assertEquals(6, state.cornerRadius)
        assertEquals(100, state.opacityPercent)
        assertTrue("The high-contrast preset keeps the chosen color", state.customColorEnabled)

        IndentScopeAppearancePreset.DEFAULT.applyTo(state)
        assertEquals(IndentScopeSettings.DEFAULT_STROKE_WIDTH, state.strokeWidth, 0.001)
        assertEquals(IndentScopeSettings.DEFAULT_CORNER_RADIUS, state.cornerRadius)
        assertEquals(IndentScopeSettings.DEFAULT_OPACITY_PERCENT, state.opacityPercent)
        assertFalse("The default preset restores the theme color", state.customColorEnabled)
        assertEquals(IndentScopeSettings.DEFAULT_CUSTOM_COLOR_RGB, state.customColorRgb)
    }

    fun testAppearancePresetButtonsUpdateSettings() {
        val settings = IndentScopeSettings.getInstance()
        settings.apply(
            settings.getState().copy(
                strokeWidth = 1.5,
                cornerRadius = 4,
                opacityPercent = 100,
                customColorEnabled = true,
                customColorRgb = 0x123456,
            ),
        )
        val configurable = IndentScopeConfigurable()
        try {
            val component = configurable.createComponent()
            val highContrast = findComponent(component) {
                it is javax.swing.JButton &&
                    it.text == IndentScopeBundle.message("settings.preset.highContrast")
            } as javax.swing.JButton?
            assertNotNull("The panel must expose the high-contrast preset", highContrast)
            highContrast!!.doClick()

            assertTrue("Applying a preset marks the panel as modified", configurable.isModified())
            configurable.apply()

            val applied = settings.getState()
            assertEquals(2.5, applied.strokeWidth, 0.001)
            assertEquals(6, applied.cornerRadius)
            assertEquals(100, applied.opacityPercent)
            assertTrue("Named presets keep the custom color", applied.customColorEnabled)
            assertEquals(0x123456, applied.customColorRgb)

            val default = findComponent(component) {
                it is javax.swing.JButton &&
                    it.text == IndentScopeBundle.message("settings.preset.default")
            } as javax.swing.JButton?
            assertNotNull("The panel must expose the default preset", default)
            default!!.doClick()
            configurable.apply()

            val reset = settings.getState()
            assertEquals(IndentScopeSettings.DEFAULT_STROKE_WIDTH, reset.strokeWidth, 0.001)
            assertEquals(IndentScopeSettings.DEFAULT_CORNER_RADIUS, reset.cornerRadius)
            assertEquals(IndentScopeSettings.DEFAULT_OPACITY_PERCENT, reset.opacityPercent)
            assertFalse("The default preset restores the theme color", reset.customColorEnabled)
            assertEquals(IndentScopeSettings.DEFAULT_CUSTOM_COLOR_RGB, reset.customColorRgb)
        } finally {
            configurable.disposeUIResources()
            settings.apply(IndentScopeSettings.State())
        }
    }

    fun testProjectSettingsInheritGlobalByDefault() {
        val projectSettings = IndentScopeProjectSettings.getInstance(project)
        projectSettings.apply(IndentScopeProjectSettings.State())

        try {
            updateSettings { enabled = false }
            assertTrue(
                "Projects inherit the global settings by default",
                projectSettings.getState().useGlobalSettings,
            )
            assertFalse(
                "An inherited project follows the global toggle",
                IndentScopeSettings.getInstance().isEnabled(project),
            )
            assertFalse(IndentScopeService.getInstance().isEnabled(project))
        } finally {
            updateSettings { enabled = true }
            projectSettings.apply(IndentScopeProjectSettings.State())
        }
    }

    fun testProjectSettingsCanOverrideGlobal() {
        val projectSettings = IndentScopeProjectSettings.getInstance(project)
        val global = IndentScopeSettings.getInstance()

        try {
            projectSettings.apply(
                IndentScopeProjectSettings.State(
                    useGlobalSettings = false,
                    overrides = global.getState().copy(
                        enabled = false,
                        showEnclosingScopes = true,
                        maxEnclosingScopes = 5,
                    ),
                ),
            )

            assertFalse("The project override must win over the global toggle", global.isEnabled(project))
            assertTrue("Global settings must stay unchanged", global.enabled)
            assertTrue(projectSettings.effectiveState().showEnclosingScopes)
            assertEquals(5, projectSettings.effectiveState().maxEnclosingScopes)
        } finally {
            projectSettings.apply(IndentScopeProjectSettings.State())
        }
    }

    fun testProjectOverrideDrivesOpenEditor() {
        val editor = configureBlockEditor()
        val projectSettings = IndentScopeProjectSettings.getInstance(project)
        val global = IndentScopeSettings.getInstance()
        activate(editor)
        try {
            assertTrue("The inherited project shows the global guide", hasCustomGuide(editor))

            projectSettings.apply(
                IndentScopeProjectSettings.State(
                    useGlobalSettings = false,
                    overrides = global.getState().copy(enabled = false),
                ),
            )
            assertFalse("A disabled project override must hide the guide", hasCustomGuide(editor))

            global.enabled = false
            projectSettings.apply(
                IndentScopeProjectSettings.State(
                    useGlobalSettings = false,
                    overrides = global.getState().copy(enabled = true),
                ),
            )
            assertTrue("A project can enable the guide while the global state is off", hasCustomGuide(editor))
            assertFalse("The project override must not change the global state", global.enabled)
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testProjectToggleUsesOverrideWhenPresent() {
        val projectSettings = IndentScopeProjectSettings.getInstance(project)
        val global = IndentScopeSettings.getInstance()
        projectSettings.apply(
            IndentScopeProjectSettings.State(
                useGlobalSettings = false,
                overrides = global.getState().copy(enabled = true),
            ),
        )

        try {
            IndentScopeService.getInstance().setEnabled(project, false)

            assertFalse("The project override must receive the toggle", projectSettings.getState().overrides.enabled)
            assertTrue("The global state must stay untouched", global.enabled)
        } finally {
            projectSettings.apply(IndentScopeProjectSettings.State())
        }
    }

    fun testInheritedProjectToggleUpdatesGlobal() {
        val projectSettings = IndentScopeProjectSettings.getInstance(project)
        val global = IndentScopeSettings.getInstance()
        global.enabled = true
        projectSettings.apply(IndentScopeProjectSettings.State())

        try {
            IndentScopeService.getInstance().setEnabled(project, false)

            assertTrue(projectSettings.getState().useGlobalSettings)
            assertFalse("An inherited project toggles the global state", global.enabled)
        } finally {
            global.enabled = true
            projectSettings.apply(IndentScopeProjectSettings.State())
        }
    }

    fun testApplicationStorageKeepsIndentScopeFile() {
        val annotation = IndentScopeSettings::class.java.getAnnotation(
            com.intellij.openapi.components.State::class.java,
        )
        assertNotNull("Global settings must declare a persistent state", annotation)
        assertEquals("IndentScopeSettings", annotation!!.name)
        assertEquals(
            "The global settings must stay in indentScope.xml for a transparent upgrade",
            listOf("indentScope.xml"),
            annotation.storages.map { it.value },
        )
        assertEquals(
            "Editor settings belong to the CODE Backup & Sync category",
            com.intellij.openapi.components.SettingsCategory.CODE,
            annotation.category,
        )
    }

    fun testProjectStorageTargetsProjectFile() {
        val annotation = IndentScopeProjectSettings::class.java.getAnnotation(
            com.intellij.openapi.components.State::class.java,
        )
        assertNotNull("Project settings must declare a persistent state", annotation)
        assertEquals("IndentScopeProjectSettings", annotation!!.name)
        assertEquals(
            "The project override must live in .idea/indentScopeProject.xml",
            listOf("indentScopeProject.xml"),
            annotation.storages.map { it.value },
        )
    }

    fun testProjectOverridePersistsInProjectFile() {
        val state = IndentScopeProjectSettings.State(
            useGlobalSettings = false,
            overrides = IndentScopeSettings.getInstance().getState().copy(
                enabled = false,
                showEnclosingScopes = true,
                maxEnclosingScopes = 7,
            ),
        )

        val ideaDir = java.io.File(project.basePath, ".idea").apply { mkdirs() }
        val storage = java.io.File(ideaDir, "indentScopeProject.xml")
        storage.writeText(com.intellij.openapi.util.JDOMUtil.write(XmlSerializer.serialize(state)))

        assertTrue("The project override must be written to ${storage.path}", storage.isFile)
        val restored = XmlSerializer.deserialize(
            com.intellij.openapi.util.JDOMUtil.load(storage),
            IndentScopeProjectSettings.State::class.java,
        )
        assertFalse("The stored state must keep the opt-out", restored.useGlobalSettings)
        assertFalse("The nested override must survive the round trip", restored.overrides.enabled)
        assertTrue(restored.overrides.showEnclosingScopes)
        assertEquals(7, restored.overrides.maxEnclosingScopes)
    }

    fun testProjectSettingsStateSerializesNestedOverrides() {
        val state = IndentScopeProjectSettings.State(
            useGlobalSettings = false,
            overrides = IndentScopeSettings.State(
                enabled = false,
                showEnclosingScopes = true,
                maxEnclosingScopes = 5,
                animateScopeChanges = true,
                strokeWidth = 2.5,
                opacityPercent = 55,
            ),
        )

        val element = XmlSerializer.serialize(state)
        val restored = XmlSerializer.deserialize(element, IndentScopeProjectSettings.State::class.java)

        assertFalse(restored.useGlobalSettings)
        assertFalse(restored.overrides.enabled)
        assertTrue(restored.overrides.showEnclosingScopes)
        assertEquals(5, restored.overrides.maxEnclosingScopes)
        assertTrue(restored.overrides.animateScopeChanges)
        assertEquals(2.5, restored.overrides.strokeWidth, 0.001)
        assertEquals(55, restored.overrides.opacityPercent)
    }

    fun testProjectConfigurableCanBeCreated() {
        val configurable = IndentScopeProjectConfigurable(project)
        assertEquals("com.access.IndentScope.projectSettings", configurable.id)
        assertEquals("ZenCode (Project)", configurable.displayName)

        val component = configurable.createComponent()
        assertNotNull(component)
        assertFalse("A freshly reset project panel should not be modified", configurable.isModified())
        configurable.disposeUIResources()
    }

    fun testProjectConfigurableSeedsOverrideFromGlobal() {
        val global = IndentScopeSettings.getInstance()
        val projectSettings = IndentScopeProjectSettings.getInstance(project)
        projectSettings.apply(IndentScopeProjectSettings.State())
        global.apply(
            global.getState().copy(
                enabled = true,
                showEnclosingScopes = false,
                maxEnclosingScopes = 2,
            ),
        )

        val configurable = IndentScopeProjectConfigurable(project)
        try {
            val component = configurable.createComponent()
            val inheritance = findInheritanceCheckBox(component)
            assertTrue("A new project inherits the global settings", inheritance.isSelected)
            assertFalse(configurable.isModified())

            // Change the global state while the project inherits. The panel must
            // show the new values and use them when inheritance is turned off.
            global.apply(
                global.getState().copy(
                    enabled = false,
                    showEnclosingScopes = true,
                    maxEnclosingScopes = 7,
                ),
            )
            configurable.reset()
            inheritance.doClick()

            assertFalse("Unchecking inheritance must keep the checkbox off", inheritance.isSelected)
            assertTrue("The seeded override must mark the panel as modified", configurable.isModified())
            configurable.apply()

            val stored = projectSettings.getState()
            assertFalse(stored.useGlobalSettings)
            assertFalse("The override must start from the current global toggle", stored.overrides.enabled)
            assertTrue(stored.overrides.showEnclosingScopes)
            assertEquals(7, stored.overrides.maxEnclosingScopes)
            assertFalse("Seeding must not change the global state", global.enabled)
        } finally {
            configurable.disposeUIResources()
            projectSettings.apply(IndentScopeProjectSettings.State())
        }
    }

    fun testProjectConfigurableInheritOverrideCycle() {
        val global = IndentScopeSettings.getInstance()
        val projectSettings = IndentScopeProjectSettings.getInstance(project)
        projectSettings.apply(IndentScopeProjectSettings.State())
        global.apply(
            global.getState().copy(
                enabled = true,
                showEnclosingScopes = true,
                maxEnclosingScopes = 2,
            ),
        )

        val configurable = IndentScopeProjectConfigurable(project)
        try {
            val component = configurable.createComponent()
            val inheritance = findInheritanceCheckBox(component)

            // inherit -> override
            inheritance.doClick()
            configurable.apply()
            assertFalse(projectSettings.getState().useGlobalSettings)
            assertEquals(2, projectSettings.getState().overrides.maxEnclosingScopes)

            // The global state changes while the project overrides it: the override
            // keeps its own value and the inherited snapshot is not mixed in.
            global.apply(global.getState().copy(maxEnclosingScopes = 6))
            configurable.reset()
            assertFalse(inheritance.isSelected)
            assertEquals(2, projectSettings.getState().overrides.maxEnclosingScopes)

            // override -> inherit, and applying while inherited must not keep the
            // old hidden override around.
            inheritance.doClick()
            configurable.apply()
            assertTrue(projectSettings.getState().useGlobalSettings)
            assertEquals(6, projectSettings.effectiveState().maxEnclosingScopes)
            assertEquals(
                "An inherited project stores the current global snapshot",
                6,
                projectSettings.getState().overrides.maxEnclosingScopes,
            )

            // inherit -> override again starts from the global value, not from the
            // override used before inheritance was restored.
            configurable.reset()
            assertTrue(inheritance.isSelected)
            inheritance.doClick()
            configurable.apply()
            assertFalse(projectSettings.getState().useGlobalSettings)
            assertEquals(6, projectSettings.getState().overrides.maxEnclosingScopes)
        } finally {
            configurable.disposeUIResources()
            projectSettings.apply(IndentScopeProjectSettings.State())
        }
    }

    fun testProjectAppearancePresetUpdatesOverride() {
        val global = IndentScopeSettings.getInstance()
        val projectSettings = IndentScopeProjectSettings.getInstance(project)
        global.apply(global.getState().copy(enabled = true))
        projectSettings.apply(
            IndentScopeProjectSettings.State(
                useGlobalSettings = false,
                overrides = global.getState().copy(
                    strokeWidth = 1.5,
                    cornerRadius = 4,
                    opacityPercent = 100,
                ),
            ),
        )

        val configurable = IndentScopeProjectConfigurable(project)
        try {
            val component = configurable.createComponent()
            val compact = findComponent(component) {
                it is javax.swing.JButton &&
                    it.text == IndentScopeBundle.message("settings.preset.compact")
            } as javax.swing.JButton?
            assertNotNull("The project panel must expose the presets", compact)
            compact!!.doClick()

            assertTrue("Applying a preset marks the project panel as modified", configurable.isModified())
            configurable.apply()

            val stored = projectSettings.getState()
            assertFalse("The preset must stay in the project override", stored.useGlobalSettings)
            assertEquals(1.0, stored.overrides.strokeWidth, 0.001)
            assertEquals(2, stored.overrides.cornerRadius)
            assertEquals(90, stored.overrides.opacityPercent)
            assertTrue("The global state must stay untouched", global.enabled)
        } finally {
            configurable.disposeUIResources()
            projectSettings.apply(IndentScopeProjectSettings.State())
            global.apply(IndentScopeSettings.State())
        }
    }

    fun testProjectConfigurableResetToGlobalRestoresInheritance() {
        val global = IndentScopeSettings.getInstance()
        val projectSettings = IndentScopeProjectSettings.getInstance(project)
        global.apply(global.getState().copy(enabled = true, maxEnclosingScopes = 3))
        projectSettings.apply(
            IndentScopeProjectSettings.State(
                useGlobalSettings = false,
                overrides = global.getState().copy(maxEnclosingScopes = 8),
            ),
        )

        val configurable = IndentScopeProjectConfigurable(project)
        try {
            val component = configurable.createComponent()
            val inheritance = findInheritanceCheckBox(component)
            assertFalse("The project starts with its own override", inheritance.isSelected)

            val reset = findComponent(component) {
                it is javax.swing.JButton && it.text == IndentScopeBundle.message("settings.resetToGlobal")
            } as javax.swing.JButton?
            assertNotNull("The panel must expose a Reset to global action", reset)
            reset!!.doClick()

            assertTrue("Reset to global must restore inheritance", inheritance.isSelected)
            assertTrue(configurable.isModified())
            configurable.apply()
            assertTrue(projectSettings.getState().useGlobalSettings)
            assertEquals(3, projectSettings.effectiveState().maxEnclosingScopes)
        } finally {
            configurable.disposeUIResources()
            projectSettings.apply(IndentScopeProjectSettings.State())
        }
    }

    fun testLegacySettingsXmlLoadsWithDefaultsForNewFields() {
        val xml = com.intellij.openapi.util.JDOMUtil.load(
            """
            <IndentScopeSettings>
              <option name="enabled" value="false" />
              <option name="showBraceScopes" value="false" />
            </IndentScopeSettings>
            """.trimIndent(),
        )

        val state = XmlSerializer.deserialize(xml, IndentScopeSettings.State::class.java)

        assertFalse("The stored toggle must survive the upgrade", state.enabled)
        assertFalse("The stored scope types must survive the upgrade", state.showBraceScopes)
        assertTrue("Missing fields must keep their defaults", state.showParenScopes)
        assertEquals(
            "Missing fields must keep their defaults",
            IndentScopeSettings.DEFAULT_MAX_ENCLOSING_SCOPES,
            state.maxEnclosingScopes,
        )
        assertFalse("Scope Highlight must stay off when upgrading", state.showScopeHighlight)
        assertEquals(
            "The highlight opacity must default when upgrading",
            IndentScopeSettings.DEFAULT_SCOPE_HIGHLIGHT_OPACITY_PERCENT,
            state.scopeHighlightOpacityPercent,
        )
    }

    fun testLegacyEnabledValueIsMigrated() {
        val properties = com.intellij.ide.util.PropertiesComponent.getInstance()
        val settings = IndentScopeSettings.getInstance()

        properties.setValue(LEGACY_ENABLED_KEY, "false")
        settings.noStateLoaded()

        assertFalse("The old PropertiesComponent toggle must be preserved", settings.enabled)
        assertNull(
            "The legacy key is removed after migration",
            properties.getValue(LEGACY_ENABLED_KEY),
        )
    }

    fun testParenthesesCanBeDisabledAndBlockGuideRemains() {
        myFixture.configureByText(
            "Example.txt",
            """
            fun main() {
                foo(
                    first,
                    second,
                )
            }
            """.trimIndent(),
        )
        updateSettings { showParenScopes = false }

        val editor = myFixture.editor as EditorEx
        editor.caretModel.moveToLogicalPosition(LogicalPosition(2, 8))
        activate(editor)
        try {
            assertGuideSpansLines(editor, startLine = 0, endLine = 5)
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testBlocksCanBeDisabledWhileParenthesesRemain() {
        myFixture.configureByText(
            "Example.txt",
            """
            fun main() {
                foo(
                    first,
                    second,
                )
            }
            """.trimIndent(),
        )
        updateSettings {
            showBraceScopes = false
            showParenScopes = true
        }

        val editor = myFixture.editor as EditorEx
        editor.caretModel.moveToLogicalPosition(LogicalPosition(2, 8))
        activate(editor)
        try {
            assertGuideSpansLines(editor, startLine = 1, endLine = 4)
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testBracketsCanBeDisabledAndBlockGuideRemains() {
        myFixture.configureByText(
            "Example.txt",
            """
            {
              "items": [
                "first",
                "second"
              ]
            }
            """.trimIndent(),
        )
        updateSettings { showBracketScopes = false }

        val editor = myFixture.editor as EditorEx
        editor.caretModel.moveToLogicalPosition(LogicalPosition(2, 6))
        activate(editor)
        try {
            assertGuideSpansLines(editor, startLine = 0, endLine = 5)
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testDisablingAllScopeTypesHidesGuide() {
        val editor = configureBlockEditor()
        updateSettings {
            showBraceScopes = false
            showParenScopes = false
            showBracketScopes = false
        }
        activate(editor)
        try {
            assertNull("No scope type is enabled", customGuide(editor))
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testNativeGuidesCanBeKeptVisible() {
        val editor = configureBlockEditor()
        editor.settings.isIndentGuidesShown = true
        updateSettings { keepNativeGuides = true }
        activate(editor)
        try {
            assertTrue("The custom guide should remain available", hasCustomGuide(editor))
            assertTrue("Native guides must stay visible when requested", editor.settings.isIndentGuidesShown)
        } finally {
            service.editorReleased(editor)
        }
    }

    fun testSettingsConfigurableAppliesScopeHighlight() {
        val settings = IndentScopeSettings.getInstance()
        settings.apply(IndentScopeSettings.State())
        val configurable = IndentScopeConfigurable()
        try {
            val component = configurable.createComponent()
            val highlight = findComponent(component) {
                it is JBCheckBox &&
                    it.text == IndentScopeBundle.message("settings.scopeHighlightEnabled")
            } as JBCheckBox?
            assertNotNull("The panel must expose the Scope Highlight option", highlight)

            highlight!!.isSelected = true
            assertTrue("Toggling the highlight must mark the panel as modified", configurable.isModified())
            configurable.apply()

            assertTrue(
                "Applying the panel must persist the Scope Highlight option",
                settings.getState().showScopeHighlight,
            )
        } finally {
            configurable.disposeUIResources()
        }
    }

    fun testSettingsConfigurableCanBeCreated() {
        val configurable = IndentScopeConfigurable()
        assertEquals("com.access.IndentScope.settings", configurable.id)
        assertEquals("ZenCode", configurable.displayName)

        val component = configurable.createComponent()
        assertNotNull(component)
        assertFalse("A freshly reset panel should not be modified", configurable.isModified())
        configurable.disposeUIResources()
    }

    fun testColorSettingsPageExposesGuideColor() {
        val page = IndentScopeColorSettingsPage()
        assertEquals("ZenCode", page.displayName)
        assertEquals(1, page.attributeDescriptors.size)
        assertTrue(
            "The demo text must use the guide highlighting tag",
            page.additionalHighlightingTagToDescriptorMap.containsKey("guide"),
        )
    }

    fun testSettingsConfigurableAppliesAndResetsChanges() {
        val settings = IndentScopeSettings.getInstance()
        settings.apply(settings.getState().copy(enabled = true))
        val configurable = IndentScopeConfigurable()
        try {
            val component = configurable.createComponent()
            val enabled = findComponent(component) {
                it is JBCheckBox && it.text == IndentScopeBundle.message("settings.enabled")
            } as JBCheckBox?
            assertNotNull("The panel must expose the global toggle", enabled)
            assertTrue(enabled!!.isSelected)
            assertFalse(configurable.isModified())

            enabled.doClick()
            assertFalse(enabled.isSelected)
            assertTrue("Changing a control marks the panel as modified", configurable.isModified())
            configurable.apply()
            assertFalse("Apply must persist the change", settings.enabled)

            // Leave the panel with an unapplied change and reset it: the persisted
            // value must win and the panel must not report modifications afterwards.
            enabled.doClick()
            assertTrue(enabled.isSelected)
            configurable.reset()
            assertFalse("Reset must restore the persisted value", enabled.isSelected)
            assertFalse(configurable.isModified())
        } finally {
            configurable.disposeUIResources()
            settings.apply(settings.getState().copy(enabled = true))
        }
    }

    fun testSettingsConfigurableRejectsDisablingAllScopeTypes() {
        val configurable = IndentScopeConfigurable()
        try {
            val component = configurable.createComponent()
            listOf(
                "settings.scopeBlocks",
                "settings.scopeParentheses",
                "settings.scopeBrackets",
            ).forEach { key ->
                val checkBox = findComponent(component) {
                    it is JBCheckBox && it.text == IndentScopeBundle.message(key)
                } as JBCheckBox?
                assertNotNull("Missing scope type control $key", checkBox)
                if (checkBox!!.isSelected) checkBox.doClick()
            }

            val failure = runCatching { configurable.apply() }.exceptionOrNull()
            assertTrue(
                "Disabling every scope type must be rejected",
                failure is com.intellij.openapi.options.ConfigurationException,
            )
        } finally {
            configurable.disposeUIResources()
        }
    }

    private companion object {
        private const val LEGACY_ENABLED_KEY = "IndentScope.enabled"
    }
}
