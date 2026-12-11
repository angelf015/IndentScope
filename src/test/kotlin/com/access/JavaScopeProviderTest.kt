package com.access

import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.psi.PsiDocumentManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue

class JavaScopeProviderTest : IndentScopePlatformTestBase() {

    fun testJavaFileSelectsThePsiProvider() {
        myFixture.configureByText(
            "Example.java",
            """
            public class Example {
                public void run() {
                    if (ready) {
                        work();
                    }
                }
            }
            """.trimIndent() + "\n",
        )
        val editor = myFixture.editor as EditorEx
        val analysis = ScopeAnalysis.create(editor, tabSize = 4, allowedOpeners = setOf('{', '(', '['))

        assertEquals("Java files must use the PSI provider", ScopeSource.PSI, analysis.provider.source)
        assertNotSame(
            "The selected provider must not be the textual fallback",
            analysis.textualProvider,
            analysis.provider,
        )
    }

    fun testJavaScopeAtClassifiesMethodAndIf() {
        val text = """
            public class Example {
                public void run() {
                    if (ready) {
                        work();
                    }
                }
            }
        """.trimIndent() + "\n"
        myFixture.configureByText("Example.java", text)
        val editor = myFixture.editor as EditorEx
        val provider = ScopeAnalysis.create(editor, tabSize = 4, allowedOpeners = setOf('{', '(', '[')).provider

        val method = requireNotNull(provider.scopeAt(text.indexOf("void run") + 2))
        assertEquals(ScopeKind.METHOD, method.kind)
        assertEquals(ScopeSource.PSI, method.source)
        assertEquals(ScopeQuality.EXACT, method.quality)
        assertTrue("The method must expose its body range", method.bodyRange != null)

        val ifScope = requireNotNull(provider.scopeAt(text.indexOf("if (ready)") + 2))
        assertEquals(ScopeKind.IF, ifScope.kind)
        val ancestors = provider.ancestors(ifScope)
        assertTrue("The method must be an ancestor", ancestors.any { it.kind == ScopeKind.METHOD })
        assertTrue("The class must be an ancestor", ancestors.any { it.kind == ScopeKind.CLASS })
    }

    fun testJavaScopeKindsCoverControlFlowAndBlocks() {
        val text = """
            public class Example {
                public Example() {
                    try {
                        Runnable task = () -> {
                            lambdaWork();
                        };
                        switch (mode) {
                            case 1:
                                break;
                            default:
                                break;
                        }
                        {
                            int local = 1;
                        }
                    } catch (Exception e) {
                        handle();
                    } finally {
                        cleanup();
                    }
                }
            }
        """.trimIndent() + "\n"
        myFixture.configureByText("Example.java", text)
        val editor = myFixture.editor as EditorEx
        val provider = ScopeAnalysis.create(editor, tabSize = 4, allowedOpeners = setOf('{', '(', '[')).provider

        assertKindAt(provider, text, "public class", ScopeKind.CLASS)
        assertKindAt(provider, text, "public Example", ScopeKind.CONSTRUCTOR)
        assertKindAt(provider, text, "Runnable", ScopeKind.TRY)
        assertKindAt(provider, text, "lambdaWork", ScopeKind.LAMBDA)
        assertKindAt(provider, text, "switch", ScopeKind.SWITCH)
        assertKindAt(provider, text, "int local", ScopeKind.BLOCK)
        assertKindAt(provider, text, "handle", ScopeKind.CATCH)
        assertKindAt(provider, text, "cleanup", ScopeKind.FINALLY)
    }

    private fun assertKindAt(provider: ScopeProvider, text: String, marker: String, expected: ScopeKind) {
        val offset = text.indexOf(marker)
        assertTrue("Marker not found: $marker", offset >= 0)
        val scope = requireNotNull(provider.scopeAt(offset + 1)) { "No scope at $marker" }
        assertEquals("Scope kind at $marker", expected, scope.kind)
    }

    fun testJavaAnalysisCacheReusesAndInvalidates() {
        myFixture.configureByText(
            "Example.java",
            """
            public class Example {
                public void run() {
                    work();
                }
            }
            """.trimIndent() + "\n",
        )
        val editor = myFixture.editor as EditorEx
        val cache = ScopeAnalysisCache(editor)
        val openers = setOf('{', '(', '[')

        val first = cache.get(tabSize = 4, openers = openers)
        val second = cache.get(tabSize = 4, openers = openers)
        assertSame("An unchanged Java snapshot must reuse the analysis", first, second)
        assertEquals(1, cache.analysisBuilds)

        val document = editor.document
        WriteCommandAction.runWriteCommandAction(project) {
            document.insertString(0, "// header\n")
        }
        PsiDocumentManager.getInstance(project).commitDocument(document)
        val third = cache.get(tabSize = 4, openers = openers)

        assertNotSame("A modified Java document needs a new analysis", first, third)
        assertEquals(2, cache.analysisBuilds)
        assertEquals(ScopeSource.PSI, third.provider.source)
    }

    fun testUncommittedJavaDocumentFallsBackToTextual() {
        myFixture.configureByText(
            "Example.java",
            """
            public class Example {
                public void run() {
                    work();
                }
            }
            """.trimIndent() + "\n",
        )
        val editor = myFixture.editor as EditorEx
        val document = editor.document
        WriteCommandAction.runWriteCommandAction(project) {
            document.insertString(0, "// header\n")
        }

        val uncommitted = ScopeAnalysis.create(editor, tabSize = 4, allowedOpeners = setOf('{', '(', '['))
        assertEquals(ScopeSource.TEXTUAL, uncommitted.provider.source)

        PsiDocumentManager.getInstance(project).commitDocument(document)
        val committed = ScopeAnalysis.create(editor, tabSize = 4, allowedOpeners = setOf('{', '(', '['))
        assertEquals(ScopeSource.PSI, committed.provider.source)
    }

    fun testJavaChildrenUseTheSemanticProvider() {
        val text = """
            public class Example {
                public void run() {
                    if (ready) {
                        work();
                    }
                }
            }
        """.trimIndent() + "\n"
        myFixture.configureByText("Example.java", text)
        val editor = myFixture.editor as EditorEx
        val provider = ScopeAnalysis.create(editor, tabSize = 4, allowedOpeners = setOf('{', '(', '[')).provider

        val method = requireNotNull(provider.scopeAt(text.indexOf("void run") + 2))
        val children = provider.children(method)

        assertEquals("The method must expose its nested if", 1, children.size)
        assertEquals(ScopeKind.IF, children.first().kind)
        assertEquals(ScopeSource.PSI, children.first().source)
        assertTrue(
            "The child range must start inside the method",
            children.first().fullRange.start > method.fullRange.start,
        )
    }

    fun testRegistryFallsBackWhenJavaIsUnavailable() {
        myFixture.configureByText(
            "Example.java",
            """
            public class Example {
                public void run() {
                    work();
                }
            }
            """.trimIndent() + "\n",
        )
        val editor = myFixture.editor as EditorEx
        val analysis = ScopeAnalysis.create(editor, tabSize = 4, allowedOpeners = setOf('{', '(', '['))
        val context = ScopeProviderContext(editor, editor.document, analysis.textualProvider)

        val fallback = ScopeProviderRegistry.create(context) { false }
        assertSame("Without Java the textual provider is mandatory", analysis.textualProvider, fallback)

        val java = ScopeProviderRegistry.create(context) { true }
        assertEquals(ScopeSource.PSI, java.source)
    }

    fun testNonJavaFileKeepsTheTextualProvider() {
        myFixture.configureByText("Example.txt", "fun main() {\n    work()\n}\n")
        val editor = myFixture.editor as EditorEx
        val analysis = ScopeAnalysis.create(editor, tabSize = 4, allowedOpeners = setOf('{'))

        assertEquals(ScopeSource.TEXTUAL, analysis.provider.source)
        assertSame("Non-Java files keep the textual provider", analysis.textualProvider, analysis.provider)
    }
}
