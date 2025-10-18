package com.example.personaldiaryapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.personaldiaryapp.R
import com.example.personaldiaryapp.data.DiaryNote
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.*

class NotesAdapter(
    private var notes: List<DiaryNote>,
    private val onEditClick: (DiaryNote) -> Unit,
    private val onDeleteClick: (DiaryNote) -> Unit,
    private var fontSize: Int = 16
) : RecyclerView.Adapter<NotesAdapter.NoteViewHolder>() {

    class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvNoteTitle)
        val tvDate: TextView = itemView.findViewById(R.id.tvNoteDate)
        val tvContent: TextView = itemView.findViewById(R.id.tvNoteContent)
        val btnEdit: MaterialButton = itemView.findViewById(R.id.btnEditNote)
        val btnDelete: MaterialButton = itemView.findViewById(R.id.btnDeleteNote)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = notes[position]
        
        holder.tvTitle.text = note.title
        holder.tvContent.text = note.content
        
        // Apply font size to all text elements
        holder.tvTitle.textSize = fontSize.toFloat()
        holder.tvContent.textSize = (fontSize - 2).toFloat() // Slightly smaller for content
        holder.tvDate.textSize = (fontSize - 4).toFloat() // Smaller for date
        holder.btnEdit.textSize = (fontSize - 4).toFloat() // Smaller for buttons
        holder.btnDelete.textSize = (fontSize - 4).toFloat()
        
        // Format date
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        holder.tvDate.text = sdf.format(Date(note.date))
        
        holder.btnEdit.setOnClickListener {
            onEditClick(note)
        }
        
        holder.btnDelete.setOnClickListener {
            onDeleteClick(note)
        }
    }

    override fun getItemCount(): Int = notes.size

    fun updateNotes(newNotes: List<DiaryNote>) {
        notes = newNotes
        notifyDataSetChanged()
    }
    
    fun updateFontSize(newFontSize: Int) {
        fontSize = newFontSize
        notifyDataSetChanged()
    }
}
