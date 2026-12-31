package com.paulosa.medcare.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.paulosa.medcare.ui.components.EmptyState
import com.paulosa.medcare.ui.components.ErrorState
import com.paulosa.medcare.ui.components.LoadingState
import com.paulosa.medcare.ui.util.DateFormats
import com.paulosa.medcare.ui.viewmodel.BillingViewModel
import com.paulosa.medcare.ui.viewmodel.RecordViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordsScreen(viewModel: RecordViewModel, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showSheet by remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Medical Records", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showSheet = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add record")
            }
        }
    ) { padding ->
        when {
            state.loading -> LoadingState(Modifier.padding(padding))
            state.error != null && state.records.isEmpty() ->
                ErrorState(state.error ?: "Could not load records.", Modifier.padding(padding))
            state.records.isEmpty() ->
                EmptyState("No records yet", "Add a visit, lab result, or vaccine.", Modifier.padding(padding))
            else -> LazyColumn(
                Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.records, key = { it.id }) { record ->
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.padding(16.dp)) {
                            Text(record.title, fontWeight = FontWeight.Bold)
                            Text("${record.type} • ${record.date}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (record.doctorName.isNotBlank()) Text(record.doctorName)
                            if (record.details.isNotBlank()) Text(record.details)
                            OutlinedButton(onClick = { viewModel.delete(record.id) }) { Text("Delete") }
                        }
                    }
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }
    if (showSheet) {
        var title by remember { mutableStateOf("") }
        var type by remember { mutableStateOf("visit") }
        var date by remember { mutableStateOf(DateFormats.today()) }
        var details by remember { mutableStateOf("") }
        var doctor by remember { mutableStateOf("") }
        ModalBottomSheet(onDismissRequest = { showSheet = false }) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Add record", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(title, { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(type, { type = it }, label = { Text("Type (visit, lab, vaccine)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(date, { date = it }, label = { Text("Date (yyyy-MM-dd)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(doctor, { doctor = it }, label = { Text("Doctor") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(details, { details = it }, label = { Text("Details") }, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        viewModel.add(title, type, date, details, doctor)
                        showSheet = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Save record") }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillingScreen(viewModel: BillingViewModel, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Demo Billing", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Demo only", fontWeight = FontWeight.Bold)
                    Text("MedCare does not process real payments. Recording a demo payment never charges money, M-Pesa, or a card.")
                }
            }
            Spacer(Modifier.height(12.dp))
            state.message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
            when {
                state.loading -> LoadingState()
                state.error != null && state.bills.isEmpty() -> ErrorState(state.error ?: "Could not load bills.")
                state.bills.isEmpty() -> EmptyState("No demo bills", "Sample charges will appear here.")
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.bills, key = { it.id }) { bill ->
                        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                            Column(Modifier.padding(16.dp)) {
                                Text(bill.title, fontWeight = FontWeight.Bold)
                                Text("KSh ${bill.amountKes} • demo amount")
                                Text(if (bill.status == "demo_paid") "Demo paid (no charge)" else "Unpaid demo bill")
                                if (bill.status != "demo_paid") {
                                    Spacer(Modifier.height(8.dp))
                                    Button(onClick = { viewModel.recordDemoPayment(bill.id) }) {
                                        Text("Record demo payment")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Emergency", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("If this is a medical emergency, contact local emergency services immediately.")
            Button(
                onClick = {
                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:999")))
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Call emergency (999)") }
            OutlinedButton(
                onClick = {
                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:112")))
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Call 112") }
        }
    }
}
