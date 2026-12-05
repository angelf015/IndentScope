package com.access

import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.openapi.actionSystem.ActionUiKind
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.DataContext

class IndentScopeStatusBarTest : IndentScopePlatformTestBase() {

    fun testStatusBarWidgetIsCreated() {
        val factory = IndentScopeStatusBarWidgetFactory()
        val widget = factory.createWidget(project)
        try {
            assertEquals(IndentScopeStatusBarWidgetFactory.WIDGET_ID, widget.ID())
            assertTrue(widget.getPresentation() is com.intellij.openapi.wm.StatusBarWidget.TextPresentation)
        } finally {
            widget.dispose()
        }
    }

    fun testStatusBarWidgetReflectsAndTogglesState() {
        val global = IndentScopeSettings.getInstance()
        global.enabled = true
        val widget = IndentScopeStatusBarWidgetFactory().createWidget(project)
        try {
            val presentation = widget.getPresentation()
            assertSame("The widget is its own presentation", widget, presentation)
            val text = presentation as com.intellij.openapi.wm.StatusBarWidget.TextPresentation
            assertEquals(IndentScopeBundle.message("statusBar.enabled"), text.getText())
            assertEquals(java.awt.Component.CENTER_ALIGNMENT, text.getAlignment(), 0f)
            assertEquals(IndentScopeBundle.message("statusBar.tooltip.enabled"), text.getTooltipText())

            val click = text.getClickConsumer()
            assertNotNull("The widget must expose a click consumer", click)
            click!!.consume(
                java.awt.event.MouseEvent(
                    javax.swing.JPanel(),
                    java.awt.event.MouseEvent.MOUSE_CLICKED,
                    System.currentTimeMillis(),
                    0,
                    0,
                    0,
                    1,
                    false,
                ),
            )

            assertFalse("Clicking the widget toggles the guide", global.enabled)
            assertEquals(IndentScopeBundle.message("statusBar.disabled"), text.getText())
            assertEquals(IndentScopeBundle.message("statusBar.tooltip.disabled"), text.getTooltipText())
        } finally {
            widget.dispose()
            global.enabled = true
        }
    }

    fun testActionIdIsRegisteredForIdeaVim() {
        val action = ActionManager.getInstance().getAction("IndentScope.ToggleGuide")
        assertNotNull("The action ID is part of the public IdeaVim mapping", action)
        assertTrue(action is ToggleIndentScopeGuideAction)
    }

    fun testToggleActionCyclesBothWays() {
        val editor = configureBlockEditor()
        activate(editor)
        try {
            val action = ToggleIndentScopeGuideAction()
            val event = AnActionEvent.createEvent(
                action,
                DataContext.EMPTY_CONTEXT,
                null,
                "IndentScopeTest",
                ActionUiKind.NONE,
                null,
            )

            action.actionPerformed(event)
            assertFalse("First invocation should disable the guide", service.enabled)
            assertFalse("Guide should be hidden after disabling", hasCustomGuide(editor))
            assertTrue("Native guides should be back after disabling", editor.settings.isIndentGuidesShown)

            action.actionPerformed(event)
            assertTrue("Second invocation should enable the guide", service.enabled)
            assertTrue("Guide should be visible after enabling again", hasCustomGuide(editor))
            assertFalse("Native guides should be hidden after enabling again", editor.settings.isIndentGuidesShown)
        } finally {
            service.editorReleased(editor)
        }
    }
}
