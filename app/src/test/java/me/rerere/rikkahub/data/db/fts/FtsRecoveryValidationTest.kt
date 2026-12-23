package me.rerere.rikkahub.data.db.fts

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FtsRecoveryValidationTest {
    @Test
    fun `accepts corruption isolated to the message FTS index`() {
        assertTrue(
            isOnlyMessageFtsIndexCorrupt(
                listOf("ok", "malformed inverted index for FTS5 table main.message_fts")
            )
        )
    }

    @Test
    fun `rejects primary database corruption`() {
        assertFalse(isOnlyMessageFtsIndexCorrupt(listOf("database disk image is malformed")))
        assertFalse(
            isOnlyMessageFtsIndexCorrupt(
                listOf(
                    "malformed inverted index for FTS5 table main.message_fts",
                    "database disk image is malformed"
                )
            )
        )
    }

    @Test
    fun `rejects corruption in another virtual table`() {
        assertFalse(
            isOnlyMessageFtsIndexCorrupt(
                listOf("malformed inverted index for FTS5 table main.knowledge_fts")
            )
        )
    }

    @Test
    fun `requires an explicit FTS corruption result`() {
        assertFalse(isOnlyMessageFtsIndexCorrupt(emptyList()))
        assertFalse(isOnlyMessageFtsIndexCorrupt(listOf("ok")))
    }
}
