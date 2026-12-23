package me.rerere.rikkahub.data.sync.s3

import org.junit.Assert.assertEquals
import org.junit.Test

class S3ConfigPathTest {
    @Test
    fun backupPrefixNormalizesSeparators() {
        assertEquals("archives/2026/", S3Config(path = "/archives//2026/").backupPrefix())
    }

    @Test
    fun blankPathTargetsBucketRoot() {
        assertEquals("", S3Config(path = " / ").backupPrefix())
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsParentTraversal() {
        S3Config(path = "archives/../outside").backupPrefix()
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsBackslash() {
        S3Config(path = "archives\\outside").backupPrefix()
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsControlCharacters() {
        S3Config(path = "archives/\nbackup").backupPrefix()
    }
}
