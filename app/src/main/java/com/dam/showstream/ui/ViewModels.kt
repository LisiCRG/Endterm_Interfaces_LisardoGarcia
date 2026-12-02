package com.dam.showstream.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dam.showstream.data.AuthRepository
import com.dam.showstream.data.ShowsRepository
import com.dam.showstream.domain.Show
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** UiState es la salida observable; no se envían DTO a Compose. */
data class LoginUiState(val loading: Boolean = false, val done: Boolean = false, val error: String? = null)
class LoginViewModel(private val auth: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _state.value = LoginUiState(loading = true)
            try {
                auth.login(email, password)
                _state.value = LoginUiState(done = true)
            } catch (e: CancellationException) { throw e }
              catch (_: Exception) { _state.value = LoginUiState(error = "Credenciales incorrectas o conexión no disponible") }
        }
    }
    companion object {
        fun factory(repo: AuthRepository): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = LoginViewModel(repo) as T
        }
    }
}

data class CatalogUiState(val loading: Boolean = true, val shows: List<Show> = emptyList(), val error: String? = null)
class CatalogViewModel(private val repo: ShowsRepository) : ViewModel() {
    private val _state = MutableStateFlow(CatalogUiState())
    val state: StateFlow<CatalogUiState> = _state.asStateFlow()
    init {
        viewModelScope.launch {
            repo.observeShows().collect { rows -> _state.value = _state.value.copy(shows = rows) }
        }
        refresh()
    }
    fun refresh() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            try { repo.synchronize() }
            catch (e: CancellationException) { throw e }
            catch (_: Exception) { _state.value = _state.value.copy(error = "No se pudo actualizar. Comprueba tu conexión.") }
            finally { _state.value = _state.value.copy(loading = false) }
        }
    }
    companion object {
        fun factory(repo: ShowsRepository): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = CatalogViewModel(repo) as T
        }
    }
}

data class DetailUiState(val loading: Boolean = true, val show: Show? = null) /** La pantalla se construye en función del estado.*/
class DetailViewModel(private val repo: ShowsRepository, private val id: Int) : ViewModel() { /** Este es mi núcleo */
    private val _state = MutableStateFlow(DetailUiState())
    val state: StateFlow<DetailUiState> = _state.asStateFlow()
    init { viewModelScope.launch { repo.observeShow(id).collect { _state.value = DetailUiState(loading = false, show = it) } } }
    companion object {
        fun factory(repo: ShowsRepository, id: Int): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = DetailViewModel(repo, id) as T
        }
    }
}
