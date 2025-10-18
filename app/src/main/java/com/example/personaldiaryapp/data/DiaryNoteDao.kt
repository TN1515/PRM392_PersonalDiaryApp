package com.example.personaldiaryapp.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DiaryNoteDao {
    
    @Query("SELECT * FROM diary_notes ORDER BY date DESC")
    fun getAllNotes(): Flow<List<DiaryNote>>
    
    @Query("SELECT * FROM diary_notes WHERE id = :id")
    suspend fun getNoteById(id: Long): DiaryNote?
    
    @Query("SELECT * FROM diary_notes WHERE title LIKE '%' || :searchQuery || '%' ORDER BY date DESC")
    fun searchNotes(searchQuery: String): Flow<List<DiaryNote>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: DiaryNote): Long
    
    @Update
    suspend fun updateNote(note: DiaryNote)
    
    @Delete
    suspend fun deleteNote(note: DiaryNote)
    
    @Query("DELETE FROM diary_notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)
    
    @Query("SELECT * FROM diary_notes")
    suspend fun getAllNotesSync(): List<DiaryNote>
}
