package com.mpepe.holocron.ui.personajes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mpepe.holocron.HolocronApp
import com.mpepe.holocron.data.repository.StarWarsRepository
import com.mpepe.holocron.ui.aMensajeUsuario
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PersonajesViewModel(private val repository: StarWarsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<PersonajesUiState>(PersonajesUiState.Loading)
    val uiState: StateFlow<PersonajesUiState> = _uiState.asStateFlow()

    private var paginaActual = 1
    private var ultimaConsulta = ""

    /** Carga en curso. Se cancela antes de empezar otra para que una respuesta vieja no pise a la nueva. */
    private var cargaActual: Job? = null

    init { cargarPrimeraPagina() }

    private fun cargarPrimeraPagina() {
        cargaActual?.cancel()
        cargaActual = viewModelScope.launch {
            _uiState.value = PersonajesUiState.Loading
            paginaActual = 1
            _uiState.value = repository.obtenerPersonajes(paginaActual).fold(
                onSuccess = { PersonajesUiState.Success(it.personajes, it.hayMas) },
                onFailure = { PersonajesUiState.Error(it.aMensajeUsuario()) }
            )
        }
    }

    fun cargarMas() {
        val actual = _uiState.value as? PersonajesUiState.Success ?: return
        if (!actual.hayMas || actual.cargandoMas) return

        // Se marca antes de lanzar la coroutine: un segundo toque ya ve cargandoMas = true.
        _uiState.value = actual.copy(cargandoMas = true, errorPaginacion = null)
        cargaActual = viewModelScope.launch {
            val siguiente = paginaActual + 1
            _uiState.value = repository.obtenerPersonajes(siguiente).fold(
                onSuccess = {
                    paginaActual = siguiente
                    PersonajesUiState.Success(actual.personajes + it.personajes, it.hayMas)
                },
                onFailure = {
                    actual.copy(cargandoMas = false, errorPaginacion = it.aMensajeUsuario())
                }
            )
        }
    }

    fun buscar(texto: String) {
        ultimaConsulta = texto.trim()
        if (ultimaConsulta.isEmpty()) {
            cargarPrimeraPagina()
        } else {
            ejecutarBusqueda(ultimaConsulta)
        }
    }

    private fun ejecutarBusqueda(consulta: String) {
        cargaActual?.cancel()
        cargaActual = viewModelScope.launch {
            _uiState.value = PersonajesUiState.Loading
            _uiState.value = repository.buscarPersonajes(consulta).fold(
                onSuccess = {
                    if (it.isEmpty()) PersonajesUiState.Empty(consulta)
                    else PersonajesUiState.Success(it, hayMas = false)
                },
                onFailure = { PersonajesUiState.Error(it.aMensajeUsuario()) }
            )
        }
    }

    fun reintentar() {
        if (ultimaConsulta.isEmpty()) cargarPrimeraPagina() else ejecutarBusqueda(ultimaConsulta)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                PersonajesViewModel(app.container.repository)
            }
        }
    }
}
