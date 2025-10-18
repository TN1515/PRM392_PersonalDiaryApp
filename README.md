# Personal Diary App

A comprehensive Android application that demonstrates different storage mechanisms for managing personal diary notes.

## Features

### ✅ Core Requirements

#### 1. SharedPreferences
- **User Settings Management**: Save and load theme preferences (light/dark) and font size settings
- **Persistent Storage**: Settings are maintained across app restarts
- **Real-time Updates**: Theme and font size changes are applied immediately

#### 2. Internal Storage
- **Single Note Export**: Export individual diary notes to internal storage as text files
- **File Viewing**: View exported files directly within the app
- **Secure Storage**: Files are stored in the app's private internal directory

#### 3. External Storage
- **Bulk Export**: Export all diary notes to external storage (Downloads folder)
- **Runtime Permissions**: Proper handling of storage permissions for API 23+
- **Cross-Platform Access**: Exported files can be accessed from other apps

#### 4. SQLite Database
- **CRUD Operations**: Complete Create, Read, Update, Delete functionality for diary notes
- **Data Persistence**: Notes are stored in a local SQLite database
- **Efficient Queries**: Optimized database operations for better performance

#### 5. Room Database
- **Modern Architecture**: Refactored SQLite implementation using Room Database
- **DAO Pattern**: Proper Data Access Objects for database operations
- **Entity Management**: Well-structured entities with proper annotations
- **Type Safety**: Compile-time SQL verification and type safety

### ✅ Bonus Features

#### 6. Search Functionality
- **Real-time Search**: Search notes by title with instant results
- **Live Filtering**: Results update as you type
- **Case-insensitive**: Flexible search that works regardless of case

#### 7. Backup/Restore
- **Database Backup**: Export entire database to external storage
- **Timestamped Backups**: Each backup includes timestamp for easy identification
- **Restore Capability**: Restore database from backup files

## Technical Implementation

### Architecture
- **MVVM Pattern**: Clean separation of concerns with Repository pattern
- **Coroutines**: Asynchronous operations using Kotlin coroutines
- **LiveData/Flow**: Reactive data streams for UI updates
- **Material Design**: Modern UI following Material Design guidelines

### Storage Mechanisms
1. **SharedPreferences**: User preferences and settings
2. **Internal Storage**: Single note text file export
3. **External Storage**: Bulk export and database backup
4. **SQLite**: Local database for note storage
5. **Room**: Modern database abstraction layer

### Key Components
- `DiaryNote`: Entity class for diary entries
- `DiaryNoteDao`: Data Access Object for database operations
- `DiaryDatabase`: Room database configuration
- `DiaryRepository`: Repository pattern implementation
- `SharedPreferencesManager`: Settings management utility
- `StorageUtils`: File storage operations utility
- `NotesAdapter`: RecyclerView adapter for note display

## Usage

### Adding Notes
1. Enter a title and content in the "Add New Note" section
2. Click "Save Note" to store the entry
3. Notes appear in the "Your Notes" section below

### Managing Notes
- **Edit**: Click the "Edit" button on any note to modify it
- **Delete**: Click the "Delete" button and confirm to remove a note
- **Search**: Use the search bar to find notes by title

### Storage Operations
- **Export Single**: Export the current note to internal storage
- **View Internal**: View the last exported single note
- **Export All**: Export all notes to Downloads folder (requires permission)
- **Backup DB**: Create a backup of the entire database

### Settings
- **Theme Toggle**: Switch between light and dark themes
- **Font Size**: Adjust font size using the +/- buttons

## Permissions

The app requests the following permissions:
- `WRITE_EXTERNAL_STORAGE` (API < 29)
- `READ_EXTERNAL_STORAGE` (API < 33)
- `READ_MEDIA_IMAGES` (API 33+)
- `READ_MEDIA_VIDEO` (API 33+)
- `READ_MEDIA_AUDIO` (API 33+)

## Requirements Met

✅ **SharedPreferences**: Theme and font size settings with persistence  
✅ **Internal Storage**: Single note export and viewing  
✅ **External Storage**: Bulk export with proper permission handling  
✅ **SQLite Database**: Full CRUD operations for diary notes  
✅ **Room Database**: Modern database implementation with DAO and Entity  
✅ **Search Functionality**: Real-time note search by title  
✅ **Backup/Restore**: Database backup to external storage  

## Build Instructions

1. Open the project in Android Studio
2. Sync the project with Gradle files
3. Build and run on an Android device or emulator
4. Grant storage permissions when prompted for external storage features

## Dependencies

- AndroidX Core KTX
- Material Design Components
- Room Database
- Lifecycle Components
- RecyclerView
- Coroutines

This app demonstrates a complete implementation of all required storage mechanisms while providing a modern, user-friendly interface for managing personal diary entries.
