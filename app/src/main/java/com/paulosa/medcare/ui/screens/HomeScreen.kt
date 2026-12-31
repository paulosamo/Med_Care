package com.paulosa.medcare.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.paulosa.medcare.ui.components.ErrorState
import com.paulosa.medcare.ui.components.LoadingState
import com.paulosa.medcare.ui.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onBook: () -> Unit,
    onAppointments: () -> Unit,
    onRecords: () -> Unit,
    onMedications: () -> Unit,
    onBilling: () -> Unit,
    onEmergency: () -> Unit,
    onHealthProfile: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(topBar = { TopAppBar(title = { Text("MedCare", fontWeight = FontWeight.Bold) }) }) { padding ->
        when {
            state.loading -> LoadingState(Modifier.padding(padding))
            state.error != null -> ErrorState(state.error ?: "Could not load home.", Modifier.padding(padding))
            else -> {
                val name = state.profile?.fullName?.ifBlank { null } ?: "there"
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text("Hello $name", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text("Your health matters", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(20.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(Modifier.padding(20.dp)) {
                            Text("Next Appointment", fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(8.dp))
                            val next = state.nextAppointment
                            if (next == null) {
                                Text("No upcoming appointments.")
                                Spacer(Modifier.height(12.dp))
                                Button(onClick = onBook, modifier = Modifier.fillMaxWidth()) { Text("Book a visit") }
                            } else {
                                Text(next.doctorName, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                Text("${next.date} • ${next.time}")
                                Text(next.hospital)
                                Spacer(Modifier.height(12.dp))
                                Button(onClick = onAppointments, modifier = Modifier.fillMaxWidth()) { Text("View Details") }
                            }
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    Text("Quick Actions", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        ActionItem(Icons.Default.Add, "Book", onBook)
                        ActionItem(Icons.Default.Description, "Records", onRecords)
                        ActionItem(Icons.Default.Medication, "Medicine", onMedications)
                        ActionItem(Icons.Default.Call, "Emergency", onEmergency)
                    }
                    Spacer(Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard("Blood Group", state.profile?.bloodGroup?.ifBlank { "Add" } ?: "Add", Modifier.weight(1f), onHealthProfile)
                        StatCard("Phone", state.profile?.phone?.ifBlank { "Add" } ?: "Add", Modifier.weight(1f), onHealthProfile)
                    }
                    Spacer(Modifier.height(16.dp))
                    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onBilling), shape = RoundedCornerShape(18.dp)) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Payment, contentDescription = null)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Demo billing", fontWeight = FontWeight.Bold)
                                Text("Sample charges only. No money is collected.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionItem(icon: ImageVector, title: String, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick)) {
        Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(6.dp))
        Text(title)
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier, onClick: () -> Unit) {
    Card(modifier = modifier.clickable(onClick = onClick), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}
