package edu.ucne.registroocupaciones.presentation.horasextra.edit

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHoraExtraScreen(
    horaExtraId: Int?,
    viewModel: EditHoraExtraViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onDrawer: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(horaExtraId) {
        viewModel.onEvent(EditHoraExtraUiEvent.Load(horaExtraId))
    }

    LaunchedEffect(state.saved, state.deleted) {
        if (state.saved || state.deleted) {
            viewModel.resetNavigation()
            onNavigateBack()
        }
    }

    EditHoraExtraBody(
        state = state,
        onEvent = viewModel::onEvent,
        onNavigateBack = onNavigateBack,
        onDrawer = onDrawer
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditHoraExtraBody(
    state: EditHoraExtraUiState,
    onEvent: (EditHoraExtraUiEvent) -> Unit,
    onNavigateBack: () -> Unit,
    onDrawer: () -> Unit
) {
    val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    var showDesdeDialog by remember { mutableStateOf(false) }
    var showHastaDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (state.isNew) "Registro Horas Extras" else "Editar Registro") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(8.dp)
                .verticalScroll(rememberScrollState())
                .imePadding()
        ) {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    var expanded by remember { mutableStateOf(false) }
                    val selectedEmpleado = state.empleados.find { it.empleadoId == state.empleadoId }

                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = selectedEmpleado?.nombres ?: "Seleccione un Empleado",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Empleado") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            isError = state.empleadoError != null
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            state.empleados.forEach { emp ->
                                DropdownMenuItem(
                                    text = { Text(emp.nombres) },
                                    onClick = {
                                        onEvent(EditHoraExtraUiEvent.EmpleadoChanged(emp.empleadoId ?: 0))
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                    state.empleadoError?.let { Text(text = it, color = Color.Red, style = MaterialTheme.typography.bodySmall) }

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = state.fechaDesde.format(formatter),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Fecha Desde") },
                        trailingIcon = {
                            Icon(
                                Icons.Default.DateRange,
                                contentDescription = "Seleccionar Fecha Inicio",
                                modifier = Modifier.clickable { showDesdeDialog = true }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDesdeDialog = true },
                        isError = state.fechaDesdeError != null
                    )
                    state.fechaDesdeError?.let { Text(text = it, color = Color.Red, style = MaterialTheme.typography.bodySmall) }

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = state.fechaHasta.format(formatter),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Fecha Hasta") },
                        trailingIcon = {
                            Icon(
                                Icons.Default.DateRange,
                                contentDescription = "Seleccionar Fecha Fin",
                                modifier = Modifier.clickable { showHastaDialog = true }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showHastaDialog = true },
                        isError = state.fechaHastaError != null
                    )
                    state.fechaHastaError?.let { Text(text = it, color = Color.Red, style = MaterialTheme.typography.bodySmall) }

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = state.horasTotales,
                        onValueChange = { onEvent(EditHoraExtraUiEvent.HorasTotalesChanged(it)) },
                        label = { Text("Horas Totales Trabajadas") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = state.horasTotalesError != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    state.horasTotalesError?.let { Text(text = it, color = Color.Red, style = MaterialTheme.typography.bodySmall) }

                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = state.horasNocturnas,
                        onValueChange = { onEvent(EditHoraExtraUiEvent.HorasNocturnasChanged(it)) },
                        label = { Text("De las cuales: Horas Nocturnas") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = state.horasNocturnasError != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    state.horasNocturnasError?.let { Text(text = it, color = Color.Red, style = MaterialTheme.typography.bodySmall) }

                    if (!state.isNew) {
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = "RD$ ${String.format("%.2f", state.montoPagado)}",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Monto Liquidado") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        OutlinedButton(
                            onClick = { onEvent(EditHoraExtraUiEvent.Save) },
                            enabled = !state.isSaving
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Guardar")
                            Spacer(Modifier.width(4.dp))
                            Text("Guardar")
                        }

                        if (!state.isNew) {
                            OutlinedButton(
                                onClick = { onEvent(EditHoraExtraUiEvent.Delete) },
                                enabled = !state.isDeleting,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                                Spacer(Modifier.width(4.dp))
                                Text("Eliminar")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDesdeDialog) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.fechaDesde.atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDesdeDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val localDate = Instant.ofEpochMilli(millis).atZone(ZoneId.of("UTC")).toLocalDate()
                        onEvent(EditHoraExtraUiEvent.FechaDesdeChanged(localDate))
                    }
                    showDesdeDialog = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { showDesdeDialog = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showHastaDialog) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.fechaHasta.atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showHastaDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val localDate = Instant.ofEpochMilli(millis).atZone(ZoneId.of("UTC")).toLocalDate()
                        onEvent(EditHoraExtraUiEvent.FechaHastaChanged(localDate))
                    }
                    showHastaDialog = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { showHastaDialog = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EditHoraExtraPreview() {
    MaterialTheme {
        EditHoraExtraBody(
            state = EditHoraExtraUiState(
                horasTotales = "48",
                horasNocturnas = "5",
                montoPagado = 12450.00,
                isNew = false
            ),
            onEvent = {},
            onNavigateBack = {},
            onDrawer = {}
        )
    }
}