package com.assistantclinique.mobile.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.assistantclinique.mobile.data.db.entities.PatientEntity
import com.assistantclinique.mobile.viewmodel.AppStateViewModel

/**
 * Liste des fiches ouvertes : sélecteur rapide pour le mode MASCAL
 * (bascule instantanée entre patients, pas de rechargement DB).
 */
@Composable
fun PatientListScreen(
    viewModel: AppStateViewModel,
    onOpenPatient: (String) -> Unit,
    onNewPatient: () -> Unit,
    onOpenProtocols: () -> Unit,
) {
    val patients by viewModel.openPatients.collectAsState()
    val activeId by viewModel.activePatientId.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Fiches ouvertes (${patients.size}/50)") },
                actions = {
                    IconButton(onClick = onOpenProtocols) {
                        Icon(Icons.Filled.MenuBook, contentDescription = "Protocoles")
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNewPatient) {
                Icon(Icons.Filled.Add, contentDescription = "Nouvelle fiche")
            }
        },
    ) { padding ->
        if (patients.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Aucune fiche ouverte. Appuyez sur + pour en créer une.")
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding)) {
                items(patients, key = { it.id }) { patient ->
                    PatientRow(
                        patient = patient,
                        isActive = patient.id == activeId,
                        onClick = {
                            viewModel.switchTo(patient.id)
                            onOpenPatient(patient.id)
                        },
                    )
                    Divider()
                }
            }
        }
    }
}

@Composable
private fun PatientRow(patient: PatientEntity, isActive: Boolean, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(patient.label) },
        supportingContent = {
            val age = patient.ageYears?.let { "$it ans" } ?: "âge inconnu"
            val weight = patient.weightKg?.let {
                "${it}kg${if (patient.weightIsEstimated) " (estimé)" else ""}"
            } ?: "poids inconnu"
            Text("$age · $weight")
        },
        trailingContent = {
            if (patient.lockedUntilEpochMs != null && patient.lockedUntilEpochMs > System.currentTimeMillis()) {
                Icon(Icons.Filled.Lock, contentDescription = "Verrouillée")
            }
        },
        colors = if (isActive) {
            ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        } else {
            ListItemDefaults.colors()
        },
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
    )
}
