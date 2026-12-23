package me.rerere.workspace

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException

class WorkspaceFileSystemImportTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun importsFileWithinConfiguredLimit() {
        val root = temporaryFolder.newFolder("workspace")
        val fileSystem = WorkspaceFileSystem(WorkspaceConfig(maxImportBytes = 3))

        val entry = fileSystem.importBytes(root, "notes.txt", ByteArrayInputStream(byteArrayOf(1, 2, 3)))

        assertEquals(3L, entry.sizeBytes)
        assertEquals(listOf<Byte>(1, 2, 3), File(root, "notes.txt").readBytes().toList())
    }

    @Test
    fun createsNestedDirectoryWithoutEscapingRoot() {
        val root = temporaryFolder.newFolder("workspace")
        File(root, "notes").mkdir()
        val fileSystem = WorkspaceFileSystem()

        val entry = fileSystem.createDirectory(root, "notes/archive")

        assertEquals("notes/archive", entry.path)
        org.junit.Assert.assertTrue(File(root, "notes/archive").isDirectory)
    }

    @Test
    fun refusesToCreateWorkspaceRoot() {
        val root = temporaryFolder.newFolder("workspace")
        val fileSystem = WorkspaceFileSystem()

        assertThrows(IllegalArgumentException::class.java) {
            fileSystem.createDirectory(root, "..")
        }
    }

    @Test
    fun rejectsDirectoryPathEscapingRoot() {
        val root = temporaryFolder.newFolder("workspace")
        val fileSystem = WorkspaceFileSystem()

        assertThrows(IllegalArgumentException::class.java) {
            fileSystem.createDirectory(root, "../outside")
        }
    }

    @Test
    fun rejectsOversizedImportWithoutLeavingPartialFile() {
        val root = temporaryFolder.newFolder("workspace")
        val fileSystem = WorkspaceFileSystem(WorkspaceConfig(maxImportBytes = 3))

        assertThrows(IOException::class.java) {
            fileSystem.importBytes(root, "large.bin", ByteArrayInputStream(byteArrayOf(1, 2, 3, 4)))
        }

        assertFalse(File(root, "large.bin").exists())
        assertEquals(0, root.listFiles()?.size ?: 0)
    }
}
