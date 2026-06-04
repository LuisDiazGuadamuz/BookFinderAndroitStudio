package ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import data.model.BookItem
import data.repository.BooksRepository
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed class BooksUiState {
    object Idle : BooksUiState()
    object Loading : BooksUiState()
    data class Success(val books: List<BookItem>) : BooksUiState()
    data class Error(val message: String) : BooksUiState()
}

class BooksViewModel : ViewModel() {

    private val repository = BooksRepository()

    private val _state = MutableLiveData<BooksUiState>(BooksUiState.Idle)
    val state: LiveData<BooksUiState> = _state

    init {
        // Carga libros recomendados al iniciar la app
        loadInitialBooks()
    }

    private fun loadInitialBooks() {
        val defaultQueries = listOf("android development", "kotlin", "programming", "fiction", "science")
        val randomQuery = defaultQueries.random()
        search(randomQuery, isInitial = true)
    }

    fun search(query: String, isInitial: Boolean = false) {
        if (query.isBlank()) {
            _state.value = BooksUiState.Error("Escribe un término")
            return
        }

        _state.value = BooksUiState.Loading

        viewModelScope.launch {
            try {
                val books = repository.searchBooks(query.trim())

                if (books.isEmpty()) {
                    _state.value = BooksUiState.Error("No hay resultados")
                } else {
                    _state.value = BooksUiState.Success(books)
                }

            } catch (e: IOException) {
                _state.value = BooksUiState.Error("Sin internet")
            } catch (e: HttpException) {
                _state.value = BooksUiState.Error("Error HTTP ${e.code()}")
            } catch (e: Exception) {
                _state.value = BooksUiState.Error("Error inesperado")
            }
        }
    }
}
