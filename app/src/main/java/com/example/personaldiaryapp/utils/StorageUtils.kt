package com.example.personaldiaryapp.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.core.content.FileProvider
import com.example.personaldiaryapp.data.DiaryNote
import java.io.File
import java.io.FileWriter
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

class StorageUtils(private val context: Context) {
    
    companion object {
        private const val INTERNAL_FILE_NAME = "single_note.txt"
        private const val EXTERNAL_FILE_NAME = "all_diary_notes.txt"
    }
    
    /**
     * Save a single note to internal storage
     */
    fun saveNoteToInternalStorage(note: DiaryNote): Boolean {
        return try {
            val file = File(context.filesDir, INTERNAL_FILE_NAME)
            val writer = FileWriter(file)
            writer.use {
                it.write("Title: ${note.title}\n")
                it.write("Date: ${formatDate(note.date)}\n")
                it.write("Content:\n${note.content}")
            }
            true
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * Read the single note from internal storage
     */
    fun readNoteFromInternalStorage(): String? {
        return try {
            val file = File(context.filesDir, INTERNAL_FILE_NAME)
            if (file.exists()) {
                file.readText()
            } else {
                null
            }
        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * Save all notes to external storage (Downloads folder)
     */
    fun saveAllNotesToExternalStorage(notes: List<DiaryNote>): Boolean {
        return try {
            val file = createExternalFile(EXTERNAL_FILE_NAME)
            if (file == null) {
                return false
            }
            
            val writer = FileWriter(file)
            writer.use {
                it.write("Personal Diary - All Notes Export\n")
                it.write("Generated on: ${formatDate(System.currentTimeMillis())}\n")
                it.write("=" * 50 + "\n\n")
                
                notes.forEachIndexed { index, note ->
                    it.write("Note ${index + 1}:\n")
                    it.write("Title: ${note.title}\n")
                    it.write("Date: ${formatDate(note.date)}\n")
                    it.write("Content:\n${note.content}\n")
                    it.write("-" * 30 + "\n\n")
                }
            }
            true
        } catch (e: IOException) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * Backup database to external storage
     */
    fun backupDatabaseToExternalStorage(): Boolean {
        return try {
            val sourceDb = File(context.getDatabasePath("diary_database").absolutePath)
            val backupFile = createExternalFile("diary_database_backup_${System.currentTimeMillis()}.db")
            
            if (backupFile == null) {
                return false
            }
            
            sourceDb.copyTo(backupFile, overwrite = true)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * Restore database from external storage
     */
    fun restoreDatabaseFromExternalStorage(backupFilePath: String): Boolean {
        return try {
            val sourceFile = File(backupFilePath)
            val targetDb = File(context.getDatabasePath("diary_database").absolutePath)
            
            sourceFile.copyTo(targetDb, overwrite = true)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
    
    /**
     * Create external file using appropriate method based on Android version
     */
    private fun createExternalFile(fileName: String): File? {
        return try {
            // Try to use public Downloads directory first (more accessible)
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (downloadsDir.exists() || downloadsDir.mkdirs()) {
                return File(downloadsDir, fileName)
            }
            
            // Fallback to app-specific external directory if public Downloads fails
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val externalDir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "")
                if (!externalDir.exists()) {
                    externalDir.mkdirs()
                }
                File(externalDir, fileName)
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    private fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
    
    private operator fun String.times(n: Int): String = this.repeat(n)
}
