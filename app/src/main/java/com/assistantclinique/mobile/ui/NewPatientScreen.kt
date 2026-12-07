package com.assistantclinique.mobile.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.assistantclinique.mobile.data.db.entities.PatientEntity
import com.assistantclinique.mobile.data.db.entities.Sex
import java.util.UUID

/** Création rapide de fiche : minimum de champs pour un contexte MASCAL. */
@Composable
fun NewPatientScreen(onCreate: (PatientEntity) -> Unit, onCancel: () -> Unit) {
    var label by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var weightEstimated by remember { mutableStateOf(false) }

    Scaffold(topBar = { TopAppBar(title = { Text("Nouvelle fiche") }) }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            OutlinedTextField(
                value = label, onValueChange = { label = it },
                label = { Text("Identifiant (nom, matricule, ou \"Inconnu 1\")") },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = age, onValueChange = { age = it.filter(Char::isDigit) },
                label = { Text("Âge (années)") }, modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = weight, onValueChange = { weight = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Poids (kg)") }, modifier = Modifier.fillMaxWidth(),
            )
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Checkbox(checked = weightEstimated, onCheckedChange = { weightEstimated = it })
                Text("Poids estimé (non mesuré)")
            }
            Spacer(Modifier.height(16.dp))
            Row {
                OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) { Text("Annuler") }
                Spacer(Modifier.width(8.dp))
                Button(
                    enabled = label.isNotBlank(),
                    onClick = {
                        onCreate(
                            PatientEntity(
                                id = UUID.randomUUID().toString(),
                                label = label,
                                ageYears = age.toIntOrNull(),
                                weightKg = weight.toDoubleOrNull(),
                                weightIsEstimated = weightEstimated,
                                sex = Sex.INDETERMINE,
                                allergiesRaw = null,
                                allergiesVerified = false,
                                medicalHistoryRaw = null,
                                usualTreatmentsRaw = null,
                                activeProtocolIds = null,
                                createdAtEpochMs = System.currentTimeMillis(),
                                lockedUntilEpochMs = null,
                                ttlEpochMs = System.currentTimeMillis() + DEFAULT_TTL_MS,
                            )
                        )
                    },
                    modifier = Modifier.weight(1f),
                ) { Text("Créer") }
            }
        }
    }
}

private const val DEFAULT_TTL_MS = 72L * 60 * 60 * 1000 // 72h par défaut, ajustable
