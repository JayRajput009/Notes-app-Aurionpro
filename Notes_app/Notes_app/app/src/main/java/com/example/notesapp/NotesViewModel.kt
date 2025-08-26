

import NotesRepository
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.notesapp.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class NotesViewModel(application: Application) : AndroidViewModel(application) {

    private val repo: NotesRepository
    private val _notes = MutableStateFlow<List<NotesEntity>>(emptyList())
    val notes: StateFlow<List<NotesEntity>> = _notes

    init {
        val dao = NotesDatabase.getDatabase(application).notesDao()
        repo = NotesRepository(dao)

        viewModelScope.launch {
            repo.getAllNotes().collect {
                _notes.value = it
            }
        }
    }

    fun searchNotes(query: String) {
        viewModelScope.launch {
            repo.searchNotes(query).collect {
                _notes.value = it
            }
        }
    }

    fun insert(note: NotesEntity) = viewModelScope.launch { repo.insert(note) }
    fun update(note: NotesEntity) = viewModelScope.launch { repo.update(note) }
    fun delete(note: NotesEntity) = viewModelScope.launch { repo.delete(note) }
}
