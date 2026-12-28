package com.example

import com.example.data.exam.ExamRepository
import com.example.domain.model.ExamDraft
import com.example.domain.model.ExamMode
import com.example.domain.model.ExamReadingLevelBand
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class ExamRepositoryTest {

    private fun resolveAssetsDir(): File {
        val candidates = listOf(
            File("src/main/assets"),
            File("app/src/main/assets")
        )
        return candidates.first { it.isDirectory }
    }

    @Test
    fun parsesEmptyManifestCleanlyInEnglishEdition() = runBlocking {
        val assetsDir = resolveAssetsDir()
        val tempDir = Files.createTempDirectory("exam_repo_test").toFile()
        try {
            val stateFile = File(tempDir, "exam_state.json")
            val repo = ExamRepository(
                readAssetText = { path -> File(assetsDir, path).readText(Charsets.UTF_8) },
                stateFile = stateFile,
                ioDispatcher = Dispatchers.Unconfined
            )

            val manifest = repo.loadManifest()
            assertTrue(manifest.isEmpty())
            assertNull(repo.loadExam("topik2_91_reading"))
            assertEquals(ExamReadingLevelBand.LEVEL_4, ExamReadingLevelBand.fromReadingScore(50, 100))
            assertEquals(ExamReadingLevelBand.LEVEL_6, ExamReadingLevelBand.fromReadingScore(82, 100))
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun handlesMissingExamStateGracefully() = runBlocking {
        val assetsDir = resolveAssetsDir()
        val tempDir = Files.createTempDirectory("exam_repo_persist").toFile()
        try {
            val stateFile = File(tempDir, "exam_state.json")
            val repo = ExamRepository(
                readAssetText = { path -> File(assetsDir, path).readText(Charsets.UTF_8) },
                stateFile = stateFile,
                ioDispatcher = Dispatchers.Unconfined
            )
            val state = repo.ensurePersistenceLoaded()
            assertTrue(state.draftsByExamId.isEmpty())
            assertNull(state.bestAttempt("topik2_91_reading"))
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
