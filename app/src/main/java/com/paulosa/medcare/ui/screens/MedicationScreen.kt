package com.paulosa.medcare.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.paulosa.medcare.data.model.Medication
import com.paulosa.medcare.ui.components.EmptyState
import com.paulosa.medcare.ui.components.ErrorState
import com.paulosa.medcare.ui.components.LoadingState
import com.paulosa.medcare.ui.util.DateFormats
import com.paulosa.medcare.ui.viewmodel.MedicationViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicationsScreen(viewModel: MedicationViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showSheet by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
            if (!granted) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Medications", fontWeight = FontWeight.Bold) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showSheet = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add medication")
            }
        }
    ) { padding ->
        when {
            state.loading -> LoadingState(Modifier.padding(padding))
            state.error != null && state.medications.isEmpty() ->
                ErrorState(state.error ?: "Could not load medications.", Modifier.padding(padding))
            state.medications.isEmpty() ->
                EmptyState("No medications yet", "Add a medicine and a reminder time to get local notifications.", Modifier.padding(padding))
            else -> {
                val today = DateFormats.today()
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Spacer(Modifier.height(8.dp))
                        Text("Today's Reminders", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                    items(state.medications.filter { it.reminderEnabled }, key = { "r-${it.id}" }) { medication ->
                        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                            Row(Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text(medication.name, fontWeight = FontWeight.Bold)
                                    Text(medication.dosage, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(medication.times.joinToString(), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    item { Text("Current Medications", fontWeight = FontWeight.Bold, fontSize = 20.sp) }
                    items(state.medications, key = { it.id }) { medication ->
                        MedicationCard(
                            medication = medication,
                            takenToday = today in medication.takenDates,
                            onTaken = { viewModel.markTaken(medication.id) },
                            onDelete = { viewModel.delete(medication.id) }
                        )
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }

    if (showSheet) {
        AddMedicationSheet(
            saving = state.saving,
            error = state.error,
            onDismiss = { showSheet = false },
            onSave = { name, dosage, frequency, time, days, notes ->
                viewModel.save(name, dosage, frequency, time, days, notes)
                showSheet = false
            }
        )
    }
}

@Composable
private fun MedicationCard(
    medication: Medication,
    takenToday: Boolean,
    onTaken: () -> Unit,
    onDelete: () -> Unit
) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(medication.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("${medication.dosage} • ${medication.frequency}")
            Text("Reminder: ${medication.times.joinToString()}")
            Text("${medication.remainingDays} days left")
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (takenToday) Text("Taken today", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                else Button(onClick = onTaken) { Text("Mark Taken") }
                OutlinedButton(onClick = onDelete) { Text("Delete") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddMedicationSheet(
    saving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Int, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var frequency by remember { mutableStateOf("Daily") }
    var time by remember { mutableStateOf("08:00") }
    var days by remember { mutableStateOf("7") }
    var notes by remember { mutableStateOf("") }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Add Medication", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            OutlinedTextField(name, { name = it }, label = { Text("Medicine Name") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(dosage, { dosage = it }, label = { Text("Dosage") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(frequency, { frequency = it }, label = { Text("Frequency") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(time, { time = it }, label = { Text("Reminder time (HH:mm)") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(days, { days = it }, label = { Text("Days remaining") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(notes, { notes = it }, label = { Text("Notes") }, modifier = Modifier.fillMaxWidth())
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                onClick = { onSave(name, dosage, frequency, time, days.toIntOrNull() ?: 0, notes) },
                enabled = !saving,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Save Medication") }
            Spacer(Modifier.height(24.dp))
        }
    }
}
