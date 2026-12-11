package com.access

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Characterization of the textual provider against the detector that has been
 * shipping since 2.0. The provider must not change the scope that the guide
 * resolves for the same line and snapshot.
 */
class TextualScopeProviderCharacterizationTest {

    @Test
    fun textualProviderMatchesTheDetectorAcrossCurrentFixtures() {
        fixtures().forEach { fixture ->
            val lines = TextLineMap(fixture.text)
            val brackets = TextBracketScanner(lines, fixture.text, TextSyntax.forFileName(fixture.fileName))
            val detector = ScopeDetector(fixture.text, lines, brackets, tabSize = 4)
            val provider = TextualScopeProvider(detector, fixture.text, lines, tabSize = 4)
            val expected = detector.findGuides(fixture.caretLine, 64)
            val actual = provider.scopeAt(lines.lineStartOffset(fixture.caretLine))

            if (expected.isEmpty()) {
                assertNull("${fixture.name}: the detector has no scope", actual)
                return@forEach
            }

            assertNotNull("${fixture.name}: the provider must resolve a scope", actual)
            val scope = actual!!
            assertEquals(
                "${fixture.name}: start line",
                expected.first().anchorLine,
                lines.lineNumber(scope.fullRange.start),
            )
            assertEquals(
                "${fixture.name}: end line",
                expected.first().endLine,
                lines.lineNumber(scope.fullRange.endExclusive - 1),
            )

            val expectedAncestors = expected.drop(1).map { it.anchorLine to it.endLine }
            val actualAncestors = provider.ancestors(scope).map {
                lines.lineNumber(it.fullRange.start) to lines.lineNumber(it.fullRange.endExclusive - 1)
            }
            assertEquals("${fixture.name}: ancestor chain", expectedAncestors, actualAncestors)
        }
    }

    private fun fixtures(): List<Fixture> = listOf(
        Fixture(
            name = "kotlin nested if",
            text = """
                fun main() {
                    if (true) {
                        work()
                    }
                }
            """.trimIndent() + "\n",
            fileName = "Example.kt",
            caretLine = 2,
        ),
        Fixture(
            name = "java class and method",
            text = """
                public class Example {
                    public void run() {
                        work();
                    }
                }
            """.trimIndent() + "\n",
            fileName = "Example.java",
            caretLine = 2,
        ),
        Fixture(
            name = "python indentation",
            text = """
                def greet():
                    if ready:
                        work()
                    return
            """.trimIndent() + "\n",
            fileName = "Example.py",
            caretLine = 2,
        ),
        Fixture(
            name = "multiline parentheses",
            text = """
                val result = someFunction(
                    firstArgument,
                    secondArgument,
                )
            """.trimIndent() + "\n",
            fileName = "Example.kt",
            caretLine = 1,
        ),
        Fixture(
            name = "multiline brackets",
            text = """
                val values = listOf(
                    first,
                    second,
                )
            """.trimIndent() + "\n",
            fileName = "Example.kt",
            caretLine = 1,
        ),
        Fixture(
            name = "strings and comments",
            text = """
                fun main() {
                    val text = "{ not a scope }"
                    // } comment
                    work()
                }
            """.trimIndent() + "\n",
            fileName = "Example.kt",
            caretLine = 3,
        ),
        Fixture(
            name = "allman style",
            text = """
                public class Example
                {
                    public void run()
                    {
                        work();
                    }
                }
            """.trimIndent() + "\n",
            fileName = "Example.java",
            caretLine = 4,
        ),
        Fixture(
            name = "multiline signature",
            text = """
                fun create(
                    title: String,
                    priority: Int,
                ): Ticket {
                    return Ticket()
                }
            """.trimIndent() + "\n",
            fileName = "Example.kt",
            caretLine = 4,
        ),
        Fixture(
            name = "plain text fallback",
            text = """
                fun main() {
                    work()
                }
            """.trimIndent() + "\n",
            fileName = "Example.txt",
            caretLine = 1,
        ),
        Fixture(
            name = "blank line inside a block",
            text = """
                fun main() {
                    if (true) {

                        work()
                    }
                }
            """.trimIndent() + "\n",
            fileName = "Example.kt",
            caretLine = 2,
        ),
        Fixture(
            name = "single-line scope",
            text = "fun main() { work() }\n",
            fileName = "Example.kt",
            caretLine = 0,
        ),
    )

    private data class Fixture(
        val name: String,
        val text: String,
        val fileName: String,
        val caretLine: Int,
    )
}
