package com.access

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SemanticScopeTest {

    @Test
    fun textualProviderResolvesTheInnermostScope() {
        val text = """
            fun main() {
                if (true) {
                    work()
                }
            }
        """.trimIndent() + "\n"
        val lines = TextLineMap(text)
        val provider = provider(text)
        val scope = provider.scopeAt(text.indexOf("work()") + 2)

        assertNotNull(scope)
        assertEquals(ScopeKind.UNKNOWN, scope!!.kind)
        assertEquals(ScopeSource.TEXTUAL, scope.source)
        assertEquals(ScopeQuality.HEURISTIC, scope.quality)
        assertFalse("Textual ranges are not safe for destructive edits", scope.editableBody)
        assertEquals(text.indexOf("if"), scope.fullRange.start)
        assertEquals(lines.lineEndOffset(3), scope.fullRange.endExclusive)
        assertNull(scope.bodyRange)
        assertNull(scope.declarationRange)
    }

    @Test
    fun ancestorsAndParentWalkOutwards() {
        val text = """
            fun main() {
                if (true) {
                    work()
                }
            }
        """.trimIndent() + "\n"
        val provider = provider(text)
        val inner = requireNotNull(provider.scopeAt(text.indexOf("work()")))
        val ancestors = provider.ancestors(inner)

        assertEquals("The function is the only ancestor", 1, ancestors.size)
        assertEquals(0, ancestors.single().fullRange.start)
        assertEquals(ancestors.single(), provider.parent(inner))
        assertNull("The top-level function has no parent", provider.parent(ancestors.single()))
    }

    @Test
    fun topLevelScopeHasNoParent() {
        val text = """
            fun main() {
                work()
            }
        """.trimIndent() + "\n"
        val provider = provider(text)
        val function = requireNotNull(provider.scopeAt(text.indexOf("fun")))

        assertNull(provider.parent(function))
        assertTrue(provider.ancestors(function).isEmpty())
    }

    @Test
    fun multilineParenthesisScopeIsResolved() {
        val text = """
            val result = someFunction(
                firstArgument,
                secondArgument,
            )
        """.trimIndent() + "\n"
        val provider = provider(text)
        val scope = requireNotNull(provider.scopeAt(text.indexOf("firstArgument") + 2))

        assertEquals(text.indexOf("val"), scope.fullRange.start)
        assertEquals(text.indexOf(")") + 1, scope.fullRange.endExclusive)
        assertNull(provider.parent(scope))
    }

    @Test
    fun pythonIndentationScopeAndParentAreResolved() {
        val text = """
            def greet():
                if ready:
                    work()
                return
        """.trimIndent() + "\n"
        val provider = provider(text, fileName = "Example.py")
        val inner = requireNotNull(provider.scopeAt(text.indexOf("work()")))

        assertEquals(text.indexOf("if"), inner.fullRange.start)
        assertEquals(text.indexOf("work()") + "work()".length, inner.fullRange.endExclusive)
        val parent = requireNotNull(provider.parent(inner))
        assertEquals(text.indexOf("def"), parent.fullRange.start)
        assertNull(provider.parent(parent))
    }

    @Test
    fun blankLineInsideBlockResolvesTheEnclosingScope() {
        val text = """
            fun main() {
                if (true) {

                    work()
                }
            }
        """.trimIndent() + "\n"
        val provider = provider(text)
        val blankLineOffset = text.indexOf("\n\n") + 1
        val scope = requireNotNull(provider.scopeAt(blankLineOffset))

        assertEquals(text.indexOf("if"), scope.fullRange.start)
    }

    @Test
    fun textualProviderReportsUnsupportedCapabilities() {
        val text = """
            fun main() {
                work()
            }
        """.trimIndent() + "\n"
        val provider = provider(text)
        val scope = requireNotNull(provider.scopeAt(text.indexOf("work()")))

        assertFalse(provider.capabilities.classification)
        assertTrue(provider.capabilities.ancestors)
        assertTrue(provider.capabilities.children)
        assertFalse(provider.capabilities.siblings)
        assertFalse(provider.capabilities.editableRanges)
        assertTrue(provider.children(scope).isEmpty())
        assertNull(provider.previousSibling(scope))
        assertNull(provider.nextSibling(scope))
    }

    @Test
    fun textualProviderFindsDirectChildrenInDocumentOrder() {
        val text = """
            fun main() {
                if (first) {
                    work()
                }
                if (second) {
                    other()
                }
            }
        """.trimIndent() + "\n"
        val lines = TextLineMap(text)
        val provider = provider(text)
        val function = requireNotNull(provider.scopeAt(lines.lineStartOffset(0)))

        val children = provider.children(function)
        assertEquals(2, children.size)
        assertEquals(lines.lineStartOffset(1) + 4, children[0].fullRange.start)
        assertEquals(lines.lineStartOffset(4) + 4, children[1].fullRange.start)
        assertEquals(children[0], provider.firstChild(function))
        assertTrue(provider.children(children[0]).isEmpty())
    }

    @Test
    fun nestedChildIsNotReportedAsDirectChild() {
        val text = """
            fun main() {
                if (outer) {
                    if (inner) {
                        work()
                    }
                }
            }
        """.trimIndent() + "\n"
        val lines = TextLineMap(text)
        val provider = provider(text)
        val function = requireNotNull(provider.scopeAt(lines.lineStartOffset(0)))

        val outer = provider.children(function).single()
        assertEquals(lines.lineStartOffset(1) + 4, outer.fullRange.start)
        val inner = provider.children(outer).single()
        assertEquals(lines.lineStartOffset(2) + 8, inner.fullRange.start)
        assertTrue(provider.children(inner).isEmpty())
    }

    @Test
    fun pythonChildScopeIsResolved() {
        val text = """
            def greet():
                if ready:
                    work()
                return
        """.trimIndent() + "\n"
        val lines = TextLineMap(text)
        val provider = provider(text, fileName = "Example.py")
        val function = requireNotNull(provider.scopeAt(lines.lineStartOffset(0)))

        val child = requireNotNull(provider.firstChild(function))
        assertEquals(lines.lineStartOffset(1) + 4, child.fullRange.start)
        assertTrue(provider.children(child).isEmpty())
    }

    @Test
    fun scopeWithoutNestedScopesHasNoChildren() {
        val text = """
            fun main() {
                work()
            }
        """.trimIndent() + "\n"
        val lines = TextLineMap(text)
        val provider = provider(text)
        val function = requireNotNull(provider.scopeAt(lines.lineStartOffset(0)))

        assertTrue(provider.children(function).isEmpty())
        assertNull(provider.firstChild(function))
    }

    @Test
    fun emptyDocumentHasNoScope() {
        assertNull(provider("").scopeAt(0))
    }

    @Test
    fun offsetRangeIsHalfOpen() {
        val range = OffsetRange(2, 5)

        assertEquals(3, range.length)
        assertTrue(range.contains(2))
        assertTrue(range.contains(4))
        assertFalse(range.contains(5))
        assertFalse(range.isEmpty())
        assertTrue(OffsetRange(4, 4).isEmpty())
    }

    private fun provider(text: String, fileName: String = "Example.kt"): TextualScopeProvider {
        val lines = TextLineMap(text)
        val brackets = TextBracketScanner(lines, text, TextSyntax.forFileName(fileName))
        val detector = ScopeDetector(text, lines, brackets, tabSize = 4)
        return TextualScopeProvider(detector, text, lines, tabSize = 4)
    }
}
