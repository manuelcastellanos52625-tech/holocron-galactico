package com.mpepe.holocron.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable

/** Estructura común: barra con título y botón "Volver". */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaConVolver(
    titulo: String,
    onVolver: () -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titulo) },
                navigationIcon = { TextButton(onClick = onVolver) { Text("Volver") } }
            )
        },
        content = content
    )
}
