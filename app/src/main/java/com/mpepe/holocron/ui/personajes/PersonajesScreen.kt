package com.mpepe.holocron.ui.personajes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mpepe.holocron.data.model.Personaje
import com.mpepe.holocron.ui.components.EmptyView
import com.mpepe.holocron.ui.components.ErrorView
import com.mpepe.holocron.ui.components.LoadingView
import com.mpepe.holocron.ui.components.PantallaConVolver
import com.mpepe.holocron.ui.components.textoGenero

@Composable
fun PersonajesScreen(
    onVolver: () -> Unit,
    onPersonaje: (Int) -> Unit,
    viewModel: PersonajesViewModel = viewModel(factory = PersonajesViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    PantallaConVolver(titulo = "Personajes", onVolver = onVolver) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            BarraBusqueda(onBuscar = viewModel::buscar)

            when (val actual = state) {
                PersonajesUiState.Loading -> LoadingView()
                is PersonajesUiState.Success -> ListaPersonajes(actual, onPersonaje, viewModel::cargarMas)
                is PersonajesUiState.Empty ->
                    EmptyView("Ningún registro del Holocrón coincide con «${actual.consulta}»")
                is PersonajesUiState.Error -> ErrorView(actual.mensaje, viewModel::reintentar)
            }
        }
    }
}

@Composable
private fun BarraBusqueda(onBuscar: (String) -> Unit) {
    var texto by rememberSaveable { mutableStateOf("") }
    val foco = LocalFocusManager.current
    val enviar = {
        foco.clearFocus()
        onBuscar(texto)
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = texto,
            onValueChange = { texto = it },
            label = { Text("Buscar por nombre") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { enviar() }),
            modifier = Modifier.weight(1f)
        )
        Button(onClick = enviar) { Text("Buscar") }
    }
}

@Composable
private fun ListaPersonajes(
    state: PersonajesUiState.Success,
    onPersonaje: (Int) -> Unit,
    onCargarMas: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(state.personajes, key = { it.id }) { personaje ->
            FilaPersonaje(personaje, onClick = { onPersonaje(personaje.id) })
        }
        if (state.hayMas) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    state.errorPaginacion?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                    if (state.cargandoMas) {
                        CircularProgressIndicator(Modifier.size(24.dp))
                    } else {
                        Button(onClick = onCargarMas) { Text("Cargar más") }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilaPersonaje(personaje: Personaje, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(16.dp)) {
            Text(personaje.nombre, style = MaterialTheme.typography.titleMedium)
            Text(textoGenero(personaje.genero), style = MaterialTheme.typography.bodyMedium)
        }
    }
}
