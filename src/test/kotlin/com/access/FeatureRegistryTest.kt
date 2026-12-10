package com.access

class FeatureRegistryTest : IndentScopePlatformTestBase() {

    fun testRegistryCreatesAvailableFeatures() {
        val editor = configureBlockEditor()
        val first = FakeFeature("first")
        val second = FakeFeature("second")
        val registry = FeatureRegistry(
            listOf(
                EditorFeatureFactory { first },
                EditorFeatureFactory { second },
            ),
        )

        val set = registry.create(EditorFeatureContext(editor))
        try {
            assertEquals(listOf("first", "second"), set.features.map { it.id })
            assertTrue(set.hasFeature("first"))
            assertTrue(set.hasFeature("second"))
            assertFalse(set.hasFeature("missing"))
        } finally {
            set.dispose()
        }
    }

    fun testUnavailableFeatureIsDisposedAndSkipped() {
        val editor = configureBlockEditor()
        val available = FakeFeature("available")
        val unavailable = FakeFeature("unavailable", available = false)
        val registry = FeatureRegistry(
            listOf(
                EditorFeatureFactory { unavailable },
                EditorFeatureFactory { available },
            ),
        )

        val set = registry.create(EditorFeatureContext(editor))
        try {
            assertEquals(listOf("available"), set.features.map { it.id })
            assertTrue("An unavailable feature must be released", unavailable.disposed)
        } finally {
            set.dispose()
        }
    }

    fun testFactoryFailureDoesNotPreventOtherFeatures() {
        val editor = configureBlockEditor()
        val working = FakeFeature("working")
        val registry = FeatureRegistry(
            listOf(
                EditorFeatureFactory { throw IllegalStateException("simulated factory failure") },
                EditorFeatureFactory { working },
            ),
        )

        val set = registry.create(EditorFeatureContext(editor))
        try {
            assertEquals(listOf("working"), set.features.map { it.id })
        } finally {
            set.dispose()
        }
    }

    fun testFeatureCallbackFailureIsIsolated() {
        val editor = configureBlockEditor()
        val broken = FakeFeature("broken", failOnCreate = true)
        val working = FakeFeature("working")
        val set = FeatureRegistry(
            listOf(
                EditorFeatureFactory { broken },
                EditorFeatureFactory { working },
            ),
        ).create(EditorFeatureContext(editor))
        try {
            // A broken feature must not stop the rest of the set from receiving the
            // same lifecycle notification, and must never throw into the editor loop.
            set.onEditorCreated()

            assertTrue("The broken feature was notified", broken.created)
            assertTrue("The working feature was notified after the failure", working.created)
        } finally {
            set.dispose()
        }
    }

    fun testDisposeDisposesEveryFeatureOnce() {
        val editor = configureBlockEditor()
        val first = FakeFeature("first")
        val second = FakeFeature("second", failOnDispose = true)
        val set = FeatureRegistry(
            listOf(
                EditorFeatureFactory { first },
                EditorFeatureFactory { second },
            ),
        ).create(EditorFeatureContext(editor))

        set.dispose()
        set.dispose()

        assertTrue(first.disposed)
        assertTrue("A failing feature still counts as disposed", second.disposed)
        assertEquals("Dispose must be idempotent", 1, first.disposeCalls)
        assertEquals(1, second.disposeCalls)
    }

    fun testActiveScopeIsRegisteredByTheService() {
        val editor = configureBlockEditor()
        service.editorReleased(editor)
        try {
            service.editorCreated(editor)

            assertTrue(
                "The service must register the active-scope feature",
                service.hasController(editor),
            )
        } finally {
            service.editorReleased(editor)
        }
    }

    private class FakeFeature(
        override val id: String,
        private val available: Boolean = true,
        private val failOnCreate: Boolean = false,
        private val failOnDispose: Boolean = false,
    ) : EditorFeature {
        var created = false
        var disposed = false
        var disposeCalls = 0

        override fun isAvailable(context: EditorFeatureContext): Boolean = available

        override fun onEditorCreated(context: EditorFeatureContext) {
            created = true
            if (failOnCreate) throw IllegalStateException("simulated feature failure")
        }

        override fun dispose() {
            disposeCalls++
            disposed = true
            if (failOnDispose) throw IllegalStateException("simulated dispose failure")
        }
    }
}
