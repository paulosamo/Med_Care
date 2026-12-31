package com.paulosa.medcare.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.paulosa.medcare.data.model.UserProfile
import com.paulosa.medcare.ui.components.ErrorState
import com.paulosa.medcare.ui.components.LoadingState
import com.paulosa.medcare.ui.viewmodel.AuthViewModel
import com.paulosa.medcare.ui.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    authViewModel: AuthViewModel,
    profileViewModel: ProfileViewModel,
    onHealthProfile: () -> Unit,
    onRecords: () -> Unit,
    onBilling: () -> Unit
) {
    val auth by authViewModel.uiState.collectAsStateWithLifecycle()
    val profile by profileViewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(topBar = { TopAppBar(title = { Text("Profile", fontWeight = FontWeight.Bold) }) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(profile.profile.fullName.ifBlank { auth.user?.displayName ?: "Patient" }, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(auth.user?.email.orEmpty(), color = MaterialTheme.colorScheme.onSurfaceVariant)
            ProfileLink("Health profile", "Edit blood group, contacts, and conditions", onHealthProfile)
            ProfileLink("Medical records", "Visits, labs, and vaccines", onRecords)
            ProfileLink("Demo billing", "Sample charges. No real payments.", onBilling)
            Spacer(Modifier.height(8.dp))
            Button(onClick = { authViewModel.signOut() }, modifier = Modifier.fillMaxWidth()) {
                Text("Log out")
            }
        }
    }
}

@Composable
private fun ProfileLink(title: String, subtitle: String, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthProfileScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf(UserProfile()) }

    LaunchedEffect(state.profile) { draft = state.profile }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Health Profile", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        when {
            state.loading -> LoadingState(Modifier.padding(padding))
            state.error != null && state.profile.uid.isBlank() && state.profile.fullName.isBlank() ->
                ErrorState(state.error ?: "Could not load profile.", Modifier.padding(padding))
            else -> Column(
                Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!editing) {
                    Info("Name", state.profile.fullName)
                    Info("Email", state.profile.email)
                    Info("Phone", state.profile.phone)
                    Info("Age", state.profile.age)
                    Info("Blood group", state.profile.bloodGroup)
                    Info("Emergency contact", state.profile.emergencyContact)
                    Info("Allergies", state.profile.allergies)
                    Info("Conditions", state.profile.conditions)
                    Button(onClick = { editing = true }, modifier = Modifier.fillMaxWidth()) { Text("Edit profile") }
                } else {
                    OutlinedTextField(draft.fullName, { draft = draft.copy(fullName = it) }, label = { Text("Full name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(draft.phone, { draft = draft.copy(phone = it) }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(draft.age, { draft = draft.copy(age = it) }, label = { Text("Age") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(draft.bloodGroup, { draft = draft.copy(bloodGroup = it) }, label = { Text("Blood group") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(draft.emergencyContact, { draft = draft.copy(emergencyContact = it) }, label = { Text("Emergency contact") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(draft.allergies, { draft = draft.copy(allergies = it) }, label = { Text("Allergies") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(draft.conditions, { draft = draft.copy(conditions = it) }, label = { Text("Conditions") }, modifier = Modifier.fillMaxWidth())
                    state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    Button(
                        onClick = {
                            viewModel.save(draft)
                            editing = false
                        },
                        enabled = !state.saving,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (state.saving) "Saving…" else "Save profile") }
                    OutlinedButton(onClick = { editing = false }, modifier = Modifier.fillMaxWidth()) { Text("Cancel") }
                }
            }
        }
    }
}

@Composable
private fun Info(label: String, value: String) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value.ifBlank { "Not set" }, fontWeight = FontWeight.Bold)
        }
    }
}
