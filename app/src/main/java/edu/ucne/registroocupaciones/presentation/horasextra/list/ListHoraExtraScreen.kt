package edu.ucne.registroocupaciones.presentation.horasextra.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import edu.ucne.registroocupaciones.domain.horasextra.model.HoraExtra
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun HoraExtraListScreen(
    onDrawer: () -> Unit,
    goToEdit: (Int) -> Unit,
    goToCreate: () -> Unit,
    viewModel: ListHoraExtraViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    HoraExtraListBody(
        state = state,
        onDrawer = onDrawer,
        onEvent = { event ->
            when (event) {
                is ListHoraExtraUiEvent.Edit -> goToEdit(event.id)
                is ListHoraExtraUiEvent.CreateNew -> goToCreate()
                else -> viewModel.onEvent(event)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HoraExtraListBody(
    state: ListHoraExtraUiState,
    onDrawer: () -> Unit,
    onEvent: (ListHoraExtraUiEvent) -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Registro de Horas Extras") },
                navigationIcon = {
                    IconButton(onClick = onDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menú")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onEvent(ListHoraExtraUiEvent.CreateNew) }) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo Registro")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (state.horasExtras.isEmpty()) {
                Text(
                    "No hay registros de horas extras",
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                items(state.horasExtras) { horaExtra ->
                    HoraExtraCard(
                        horaExtra = horaExtra,
                        onClick = { onEvent(ListHoraExtraUiEvent.Edit(horaExtra.horaExtraId)) },
                        onDelete = { onEvent(ListHoraExtraUiEvent.Delete(horaExtra.horaExtraId)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HoraExtraCard(
    horaExtra: HoraExtra,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = horaExtra.nombreEmpleado,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${horaExtra.fechaDesde.format(formatter)} - ${horaExtra.fechaHasta.format(formatter)}",
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row {
                    Text("Total: ${horaExtra.horasTotales}h", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Noct.: ${horaExtra.horasNocturnas}h", color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.bodyMedium)
                }
                Text(
                    text = "Monto: RD$ ${String.format("%.2f", horaExtra.montoPagado)}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Column {
                IconButton(onClick = onClick) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Red)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HoraExtraListPreview() {
    MaterialTheme {
        HoraExtraListBody(
            state = ListHoraExtraUiState(
                horasExtras = listOf(
                    HoraExtra(
                        horaExtraId = 1,
                        empleadoId = 1,
                        nombreEmpleado = "Juan Pérez",
                        fechaDesde = LocalDate.now().minusDays(7),
                        fechaHasta = LocalDate.now(),
                        horasTotales = 50.0,
                        horasNocturnas = 10.0,
                        montoPagado = 15400.50
                    )
                )
            ),
            onDrawer = {},
            onEvent = {}
        )
    }
}