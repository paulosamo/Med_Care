package com.paulosa.medcare.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.paulosa.medcare.data.model.Appointment
import com.paulosa.medcare.data.model.Doctor
import com.paulosa.medcare.ui.components.EmptyState
import com.paulosa.medcare.ui.components.ErrorState
import com.paulosa.medcare.ui.components.LoadingState
import com.paulosa.medcare.ui.util.DateFormats
import com.paulosa.medcare.ui.viewmodel.AppointmentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentsScreen(
    viewModel: AppointmentViewModel,
    onBook: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
        topBar = { TopAppBar(title = { Text("Appointments", fontWeight = FontWeight.Bold) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onBook) { Icon(Icons.Default.Add, contentDescription = "Book appointment") }
        }
    ) { padding ->
        when {
            state.loading -> LoadingState(Modifier.padding(padding))
            state.error != null && state.upcoming.isEmpty() && state.past.isEmpty() ->
                ErrorState(state.error ?: "Could not load appointments.", Modifier.padding(padding))
            state.upcoming.isEmpty() && state.past.isEmpty() ->
                EmptyState("No appointments yet", "Book a doctor, date, and time to get started.", Modifier.padding(padding))
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Spacer(Modifier.height(8.dp))
                        Text("Upcoming Appointments", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    if (state.upcoming.isEmpty()) {
                        item { Text("No upcoming appointments.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                    items(state.upcoming, key = { it.id }) { appointment ->
                        AppointmentCard(appointment, upcoming = true, onCancel = { viewModel.cancel(appointment.id) })
                    }
                    item {
                        Spacer(Modifier.height(8.dp))
                        Text("Past Appointments", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    if (state.past.isEmpty()) {
                        item { Text("No past appointments.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                    items(state.past, key = { it.id }) { appointment ->
                        AppointmentCard(appointment, upcoming = false, onCancel = {})
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
private fun AppointmentCard(appointment: Appointment, upcoming: Boolean, onCancel: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(appointment.doctorName, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(appointment.specialty, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("${appointment.date} • ${appointment.time}")
            Text(appointment.hospital, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (appointment.reason.isNotBlank()) Text(appointment.reason)
            Text(appointment.status.replaceFirstChar { it.uppercase() }, color = MaterialTheme.colorScheme.primary)
            if (upcoming) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onCancel) { Text("Cancel") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookAppointmentScreen(
    viewModel: AppointmentViewModel,
    preselectedDoctorId: String?,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedDoctor by remember { mutableStateOf<Doctor?>(null) }
    var expanded by remember { mutableStateOf(false) }
    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var showDate by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }

    LaunchedEffect(state.doctors, preselectedDoctorId) {
        if (selectedDoctor == null && !preselectedDoctorId.isNullOrBlank()) {
            selectedDoctor = state.doctors.find { it.id == preselectedDoctorId }
        }
    }
    LaunchedEffect(state.message) {
        if (state.message == "Appointment booked.") onBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Book Appointment") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.doctors.isEmpty() && state.loading) {
                LoadingState()
                return@Column
            }
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                OutlinedTextField(
                    value = selectedDoctor?.name ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Doctor") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                    modifier = Modifier.menuAnchor(androidx.compose.material3.MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    state.doctors.forEach { doctor ->
                        DropdownMenuItem(
                            text = { Text("${doctor.name} • ${doctor.specialty}") },
                            onClick = {
                                selectedDoctor = doctor
                                expanded = false
                            }
                        )
                    }
                }
            }
            OutlinedButton(onClick = { showDate = true }, modifier = Modifier.fillMaxWidth()) {
                Text(if (date.isBlank()) "Choose date" else date)
            }
            OutlinedButton(onClick = { showTime = true }, modifier = Modifier.fillMaxWidth()) {
                Text(if (time.isBlank()) "Choose time" else time)
            }
            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text("Reason") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                onClick = { viewModel.book(selectedDoctor, date, time, reason) },
                enabled = !state.saving,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text(if (state.saving) "Saving…" else "Confirm Appointment")
            }
        }
    }

    if (showDate) {
        val picker = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = {
                    picker.selectedDateMillis?.let { date = DateFormats.formatDay(it) }
                    showDate = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDate = false }) { Text("Cancel") } }
        ) { DatePicker(state = picker) }
    }
    if (showTime) {
        val picker = rememberTimePickerState()
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showTime = false },
            confirmButton = {
                TextButton(onClick = {
                    time = DateFormats.formatTime(picker.hour, picker.minute)
                    showTime = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showTime = false }) { Text("Cancel") } },
            text = { TimePicker(state = picker) }
        )
    }
}
