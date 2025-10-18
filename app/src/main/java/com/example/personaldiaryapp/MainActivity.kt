package com.example.personaldiaryapp

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.personaldiaryapp.adapter.NotesAdapter
import com.example.personaldiaryapp.data.DiaryNote
import com.example.personaldiaryapp.repository.DiaryRepository
import com.example.personaldiaryapp.utils.SharedPreferencesManager
import com.example.personaldiaryapp.utils.StorageUtils
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    
    private lateinit var repository: DiaryRepository
    private lateinit var sharedPrefsManager: SharedPreferencesManager
    private lateinit var storageUtils: StorageUtils
    private lateinit var notesAdapter: NotesAdapter
    
    // UI Components
    private lateinit var etSearch: TextInputEditText
    private lateinit var etTitle: TextInputEditText
    private lateinit var etContent: TextInputEditText
    private lateinit var btnSaveNote: MaterialButton
    private lateinit var btnClear: MaterialButton
    private lateinit var btnExportSingle: MaterialButton
    private lateinit var btnViewInternal: MaterialButton
    private lateinit var btnExportAll: MaterialButton
    private lateinit var btnBackup: MaterialButton
    private lateinit var btnToggleTheme: MaterialButton
    private lateinit var btnDecreaseFont: MaterialButton
    private lateinit var btnIncreaseFont: MaterialButton
    private lateinit var tvFontSize: TextView
    private lateinit var rvNotes: RecyclerView
    
    private var currentEditingNote: DiaryNote? = null
    
    // Permission launcher for external storage
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            Toast.makeText(this, "Storage permissions granted! You can now export files.", Toast.LENGTH_LONG).show()
        } else {
            val deniedPermissions = permissions.filter { !it.value }.keys
            Toast.makeText(this, "Storage permissions denied. Cannot export to external storage. " +
                    "Please enable permissions in Settings if you want to use this feature.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        initializeComponents()
        setupUI()
        setupRecyclerView()
        setupClickListeners()
        loadUserSettings()
        observeNotes()
    }
    
    private fun initializeComponents() {
        repository = DiaryRepository(this)
        sharedPrefsManager = SharedPreferencesManager(this)
        storageUtils = StorageUtils(this)
    }
    
    private fun setupUI() {
        etSearch = findViewById(R.id.etSearch)
        etTitle = findViewById(R.id.etTitle)
        etContent = findViewById(R.id.etContent)
        btnSaveNote = findViewById(R.id.btnSaveNote)
        btnClear = findViewById(R.id.btnClear)
        btnExportSingle = findViewById(R.id.btnExportSingle)
        btnViewInternal = findViewById(R.id.btnViewInternal)
        btnExportAll = findViewById(R.id.btnExportAll)
        btnBackup = findViewById(R.id.btnBackup)
        btnToggleTheme = findViewById(R.id.btnToggleTheme)
        btnDecreaseFont = findViewById(R.id.btnDecreaseFont)
        btnIncreaseFont = findViewById(R.id.btnIncreaseFont)
        tvFontSize = findViewById(R.id.tvFontSize)
        rvNotes = findViewById(R.id.rvNotes)
    }
    
    private fun setupRecyclerView() {
        val currentFontSize = sharedPrefsManager.getFontSize()
        notesAdapter = NotesAdapter(
            notes = emptyList(),
            onEditClick = { note -> showEditNoteDialog(note) },
            onDeleteClick = { note -> showDeleteConfirmation(note) },
            fontSize = currentFontSize
        )
        rvNotes.layoutManager = LinearLayoutManager(this)
        rvNotes.adapter = notesAdapter
    }
    
    private fun setupClickListeners() {
        btnSaveNote.setOnClickListener { saveNote() }
        btnClear.setOnClickListener { clearFields() }
        btnExportSingle.setOnClickListener { exportSingleNote() }
        btnViewInternal.setOnClickListener { viewInternalFile() }
        btnExportAll.setOnClickListener { exportAllNotes() }
        btnBackup.setOnClickListener { backupDatabase() }
        btnToggleTheme.setOnClickListener { toggleTheme() }
        btnDecreaseFont.setOnClickListener { decreaseFontSize() }
        btnIncreaseFont.setOnClickListener { increaseFontSize() }
        
        // Search functionality
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim()
                if (query.isEmpty()) {
                    observeNotes()
                } else {
                    observeSearchResults(query)
                }
            }
        })
    }
    
    private fun loadUserSettings() {
        val settings = sharedPrefsManager.getUserSettings()
        btnToggleTheme.text = settings.theme.capitalize()
        tvFontSize.text = "${settings.fontSize}sp"
        applyFontSize(settings.fontSize)
        applyTheme(settings.theme)
    }
    
    private fun applyFontSize(fontSize: Int) {
        // Apply font size to all text views and input fields
        etSearch.textSize = fontSize.toFloat()
        etTitle.textSize = fontSize.toFloat()
        etContent.textSize = fontSize.toFloat()
        tvFontSize.text = "${fontSize}sp"
        
        // Apply font size to all buttons
        btnSaveNote.textSize = fontSize.toFloat()
        btnClear.textSize = fontSize.toFloat()
        btnExportSingle.textSize = fontSize.toFloat()
        btnViewInternal.textSize = fontSize.toFloat()
        btnExportAll.textSize = fontSize.toFloat()
        btnBackup.textSize = fontSize.toFloat()
        btnToggleTheme.textSize = fontSize.toFloat()
        btnDecreaseFont.textSize = fontSize.toFloat()
        btnIncreaseFont.textSize = fontSize.toFloat()
        
        // Apply font size to all section titles (excluding main toolbar title)
        applyFontSizeToSectionTitles(fontSize)
        
        // Update adapter font size
        notesAdapter.updateFontSize(fontSize)
    }
    
    private fun applyFontSizeToSectionTitles(fontSize: Int) {
        // Find all TextViews in the main layout and apply font size
        val rootView = findViewById<View>(android.R.id.content)
        applyFontSizeToTextViews(rootView, fontSize)
    }
    
    private fun applyFontSizeToTextViews(view: View, fontSize: Int) {
        if (view is TextView) {
            // Skip the main toolbar title and font size display
            if (view.id != R.id.toolbar && view.id != R.id.tvFontSize) {
                // Check if this is a section title (has emoji and is bold)
                val text = view.text.toString()
                if (text.contains("🔍") || text.contains("✍️") || text.contains("💾") || 
                    text.contains("⚙️") || text.contains("📝") || text.contains("🌓") || 
                    text.contains("🔤")) {
                    // This is a section title, apply font size
                    view.textSize = fontSize.toFloat()
                }
            }
        } else if (view is ViewGroup) {
            // Recursively apply to child views
            for (i in 0 until view.childCount) {
                applyFontSizeToTextViews(view.getChildAt(i), fontSize)
            }
        }
    }
    
    private fun applyTheme(theme: String) {
        if (theme == "dark") {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
    }
    
    private fun observeNotes() {
        lifecycleScope.launch {
            repository.getAllNotes().collect { notes ->
                notesAdapter.updateNotes(notes)
            }
        }
    }
    
    private fun observeSearchResults(query: String) {
        lifecycleScope.launch {
            repository.searchNotes(query).collect { notes ->
                notesAdapter.updateNotes(notes)
            }
        }
    }
    
    private fun saveNote() {
        val title = etTitle.text.toString().trim()
        val content = etContent.text.toString().trim()
        
        if (title.isEmpty() || content.isEmpty()) {
            Toast.makeText(this, "Please fill in both title and content", Toast.LENGTH_SHORT).show()
            return
        }
        
        lifecycleScope.launch {
            try {
                val note = if (currentEditingNote != null) {
                    currentEditingNote!!.copy(
                        title = title,
                        content = content,
                        date = System.currentTimeMillis()
                    )
                } else {
                    DiaryNote(
                        title = title,
                        content = content,
                        date = System.currentTimeMillis()
                    )
                }
                
                if (currentEditingNote != null) {
                    repository.updateNote(note)
                    Toast.makeText(this@MainActivity, "Note updated successfully", Toast.LENGTH_SHORT).show()
                } else {
                    repository.insertNote(note)
                    Toast.makeText(this@MainActivity, "Note saved successfully", Toast.LENGTH_SHORT).show()
                }
                
                clearFields()
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Error saving note: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun clearFields() {
        etTitle.text?.clear()
        etContent.text?.clear()
        currentEditingNote = null
        btnSaveNote.text = "Save Note"
    }
    
    private fun showEditNoteDialog(note: DiaryNote) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_note, null)
        val etEditTitle = dialogView.findViewById<TextInputEditText>(R.id.etEditTitle)
        val etEditContent = dialogView.findViewById<TextInputEditText>(R.id.etEditContent)
        val btnSaveEdit = dialogView.findViewById<MaterialButton>(R.id.btnSaveEdit)
        val btnCancelEdit = dialogView.findViewById<MaterialButton>(R.id.btnCancelEdit)
        
        etEditTitle.setText(note.title)
        etEditContent.setText(note.content)
        
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()
        
        btnSaveEdit.setOnClickListener {
            val newTitle = etEditTitle.text.toString().trim()
            val newContent = etEditContent.text.toString().trim()
            
            if (newTitle.isEmpty() || newContent.isEmpty()) {
                Toast.makeText(this, "Please fill in both title and content", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            lifecycleScope.launch {
                try {
                    val updatedNote = note.copy(
                        title = newTitle,
                        content = newContent,
                        date = System.currentTimeMillis()
                    )
                    repository.updateNote(updatedNote)
                    Toast.makeText(this@MainActivity, "Note updated successfully", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                } catch (e: Exception) {
                    Toast.makeText(this@MainActivity, "Error updating note: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
        
        btnCancelEdit.setOnClickListener {
            dialog.dismiss()
        }
        
        dialog.show()
    }
    
    private fun showDeleteConfirmation(note: DiaryNote) {
        AlertDialog.Builder(this)
            .setTitle("Delete Note")
            .setMessage("Are you sure you want to delete '${note.title}'?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    try {
                        repository.deleteNote(note)
                        Toast.makeText(this@MainActivity, "Note deleted successfully", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(this@MainActivity, "Error deleting note: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun exportSingleNote() {
        // Check if there's a note in the input fields
        val title = etTitle.text.toString().trim()
        val content = etContent.text.toString().trim()
        
        if (title.isNotEmpty() && content.isNotEmpty()) {
            // Export the note from input fields
            val note = DiaryNote(title = title, content = content)
            val success = storageUtils.saveNoteToInternalStorage(note)
            
            if (success) {
                Toast.makeText(this, "Note exported to internal storage", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Failed to export note", Toast.LENGTH_SHORT).show()
            }
        } else {
            // Show dialog to select a note from the list
            showNoteSelectionDialog()
        }
    }
    
    private fun showNoteSelectionDialog() {
        lifecycleScope.launch {
            try {
                val notes = repository.getAllNotesSync()
                if (notes.isEmpty()) {
                    Toast.makeText(this@MainActivity, "No notes available to export", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                
                val noteTitles = notes.map { it.title }.toTypedArray()
                
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Select Note to Export")
                    .setItems(noteTitles) { _, which ->
                        val selectedNote = notes[which]
                        val success = storageUtils.saveNoteToInternalStorage(selectedNote)
                        
                        if (success) {
                            Toast.makeText(this@MainActivity, "Note '${selectedNote.title}' exported to internal storage", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this@MainActivity, "Failed to export note", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Error loading notes: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun viewInternalFile() {
        val content = storageUtils.readNoteFromInternalStorage()
        if (content != null) {
            AlertDialog.Builder(this)
                .setTitle("Internal Storage File")
                .setMessage(content)
                .setPositiveButton("OK", null)
                .show()
        } else {
            Toast.makeText(this, "No file found in internal storage", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun exportAllNotes() {
        if (!checkStoragePermissions()) {
            showStoragePermissionDialog("export all notes")
            return
        }
        
        lifecycleScope.launch {
            try {
                val notes = repository.getAllNotesSync()
                if (notes.isEmpty()) {
                    Toast.makeText(this@MainActivity, "No notes to export", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                
                val success = storageUtils.saveAllNotesToExternalStorage(notes)
                if (success) {
                    showFileLocationDialog("All notes exported successfully!", 
                        "File saved as: all_diary_notes.txt\n\n" +
                        "Location: Downloads folder\n\n" +
                        "To find the file:\n" +
                        "1. Open File Manager app\n" +
                        "2. Go to Downloads folder\n" +
                        "3. Look for 'all_diary_notes.txt'")
                } else {
                    Toast.makeText(this@MainActivity, "Failed to export notes. Check storage permissions.", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Error exporting notes: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun backupDatabase() {
        if (!checkStoragePermissions()) {
            showStoragePermissionDialog("backup database")
            return
        }
        
        lifecycleScope.launch {
            try {
                val success = storageUtils.backupDatabaseToExternalStorage()
                if (success) {
                    showFileLocationDialog("Database backed up successfully!", 
                        "File saved as: diary_database_backup_[timestamp].db\n\n" +
                        "Location: Downloads folder\n\n" +
                        "To find the file:\n" +
                        "1. Open File Manager app\n" +
                        "2. Go to Downloads folder\n" +
                        "3. Look for 'diary_database_backup_*.db'")
                } else {
                    Toast.makeText(this@MainActivity, "Failed to backup database. Check storage permissions.", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Error backing up database: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun toggleTheme() {
        val currentTheme = sharedPrefsManager.getTheme()
        val newTheme = if (currentTheme == "light") "dark" else "light"
        sharedPrefsManager.saveTheme(newTheme)
        btnToggleTheme.text = newTheme.capitalize()
        applyTheme(newTheme)
        Toast.makeText(this, "Theme changed to $newTheme", Toast.LENGTH_SHORT).show()
    }
    
    private fun decreaseFontSize() {
        val currentSize = sharedPrefsManager.getFontSize()
        if (currentSize > 12) {
            val newSize = currentSize - 2
            sharedPrefsManager.saveFontSize(newSize)
            applyFontSize(newSize)
        }
    }
    
    private fun increaseFontSize() {
        val currentSize = sharedPrefsManager.getFontSize()
        if (currentSize < 24) {
            val newSize = currentSize + 2
            sharedPrefsManager.saveFontSize(newSize)
            applyFontSize(newSize)
        }
    }
    
    private fun checkStoragePermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10+ - No permissions needed for app-specific external storage
            true
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        }
    }
    
    private fun showStoragePermissionDialog(action: String) {
        val message = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            "This feature will save files to the app's Downloads folder. " +
            "No additional permissions are required for Android 10+."
        } else {
            "This app needs storage permission to $action. " +
            "Please grant permission in the next dialog to continue."
        }
        
        AlertDialog.Builder(this)
            .setTitle("Storage Information")
            .setMessage(message)
            .setPositiveButton("Continue") { _, _ ->
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                    requestStoragePermissions()
                }
            }
            .setNegativeButton("Cancel") { _, _ ->
                Toast.makeText(this, "Operation cancelled.", Toast.LENGTH_SHORT).show()
            }
            .show()
    }
    
    private fun requestStoragePermissions() {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_AUDIO
            )
        } else {
            arrayOf(
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_EXTERNAL_STORAGE
            )
        }
        
        requestPermissionLauncher.launch(permissions)
    }
    
    private fun showFileLocationDialog(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK") { _, _ ->
                // Optional: Open file manager to Downloads folder
                try {
                    val intent = Intent(Intent.ACTION_VIEW)
                    intent.setDataAndType(
                        android.net.Uri.parse("content://com.android.externalstorage.documents/root/primary/Download"),
                        "resource/folder"
                    )
                    startActivity(intent)
                } catch (e: Exception) {
                    // File manager might not support this intent, that's okay
                }
            }
            .setNegativeButton("Close", null)
            .show()
    }
}