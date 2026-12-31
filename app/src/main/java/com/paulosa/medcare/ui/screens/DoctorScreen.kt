package com.paulosa.medcare.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.paulosa.medcare.data.model.Doctor
import com.paulosa.medcare.ui.components.EmptyState
import com.paulosa.medcare.ui.components.ErrorState
import com.paulosa.medcare.ui.components.LoadingState
import com.paulosa.medcare.ui.viewmodel.DoctorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorsScreen(
    viewModel: DoctorViewModel,
    onBook: (Doctor) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selected by remember { mutableStateOf<Doctor?>(null) }

    Scaffold(topBar = { TopAppBar(title = { Text("Find Doctors", fontWeight = FontWeight.Bold) }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Search doctor or specialty") }
            )
            Spacer(Modifier.height(12.dp))
            when {
                state.loading -> LoadingState()
                state.error != null -> ErrorState(state.error ?: "Could not load doctors.", onRetry = viewModel::refresh)
                state.visible.isEmpty() -> EmptyState("No doctors found", "Try another name or specialty.")
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.visible, key = { it.id }) { doctor ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { selected = doctor },
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text(doctor.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text(doctor.specialty, color = MaterialTheme.colorScheme.primary)
                                Text("${doctor.experience} • ${doctor.hospital}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Rating ${doctor.rating} (${doctor.reviews})")
                            }
                        }
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }

    selected?.let { doctor ->
        ModalBottomSheet(onDismissRequest = { selected = null }) {
            Column(Modifier.padding(20.dp)) {
                Text(doctor.name, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(doctor.specialty, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                Text(doctor.bio)
                Spacer(Modifier.height(8.dp))
                Text("${doctor.hospital} • ${doctor.availability}")
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        onBook(doctor)
                        selected = null
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Book Appointment") }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}
