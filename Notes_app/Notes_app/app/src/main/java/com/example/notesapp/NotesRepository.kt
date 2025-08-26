

import com.example.notesapp.data.NotesDao
import com.example.notesapp.data.NotesEntity
import kotlinx.coroutines.flow.Flow

class NotesRepository(private val dao: NotesDao) {

    fun getAllNotes(): Flow<List<NotesEntity>> = dao.getAllNotes()

    fun searchNotes(query: String): Flow<List<NotesEntity>> = dao.searchNotes(query)

    suspend fun insert(note: NotesEntity) = dao.insertNote(note)

    suspend fun update(note: NotesEntity) = dao.updateNote(note)

    suspend fun delete(note: NotesEntity) = dao.deleteNote(note)
}
