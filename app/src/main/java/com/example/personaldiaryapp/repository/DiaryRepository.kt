package com.example.personaldiaryapp.repository

import android.content.Context
import com.example.personaldiaryapp.data.DiaryDatabase
import com.example.personaldiaryapp.data.DiaryNote
import com.example.personaldiaryapp.data.DiaryNoteDao
import kotlinx.coroutines.flow.Flow

class DiaryRepository(context: Context) {
    
    private val diaryNoteDao: DiaryNoteDao = DiaryDatabase.getDatabase(context).diaryNoteDao()
    
    fun getAllNotes(): Flow<List<DiaryNote>> = diaryNoteDao.getAllNotes()
    
    suspend fun getNoteById(id: Long): DiaryNote? = diaryNoteDao.getNoteById(id)
    
    fun searchNotes(query: String): Flow<List<DiaryNote>> = diaryNoteDao.searchNotes(query)
    
    suspend fun insertNote(note: DiaryNote): Long = diaryNoteDao.insertNote(note)
    
    suspend fun updateNote(note: DiaryNote) = diaryNoteDao.updateNote(note)
    
    suspend fun deleteNote(note: DiaryNote) = diaryNoteDao.deleteNote(note)
    
    suspend fun deleteNoteById(id: Long) = diaryNoteDao.deleteNoteById(id)
    
    suspend fun getAllNotesSync(): List<DiaryNote> = diaryNoteDao.getAllNotesSync()
}
