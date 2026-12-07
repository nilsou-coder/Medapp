package com.assistantclinique.mobile.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.assistantclinique.mobile.data.db.entities.EventType
import com.assistantclinique.mobile.data.db.entities.PatientEntity
import com.assistantclinique.mobile.data.db.entities.TimelineEventEntity
import com.assistantclinique.mobile.export.ReportExporter
import com.assistantclinique.mobile.util.SampleCompletenessChecker

/**
 * Fiche patient éditable (allergies, antécédents, traitements) avec
 * indicateur de complétude SAMPLE recalculé en direct.
 */
@Composable
fun PatientRecordScreen(
    patient: PatientEntity,
    events: List<TimelineEventEntity>,
    onSave: (PatientEntity) -> Unit,
    onBack: () -> Unit,
    onOpenDrugFormulary: () -> Unit,
) {
    var allergies by remember(patient.id) { mutableStateOf(patient.allergiesRaw ?: "") }
    var allergiesVerified by remember(patient.id) { mutableStateOf(patient.allergiesVerified) }
    var history by remember(patient.id) { mutableStateOf(patient.medicalHistoryRaw ?: "") }
    var treatments by remember(patient.id) { mutableStateOf(patient.usualTreatmentsRaw ?: "") }

    val hasSymptomEvent = events.any { it.type == EventType.SYMPTOME }
    val hasLastMealEvent = events.any { it.code == "DERNIER_REPAS" }
    val hasAnyEvent = events.isNotEmpty()

    val statuses = SampleCompletenessChecker.check(
        hasSymptomEvent = hasSymptomEvent,
        allergiesRaw = allergies,
        allergiesVerified = allergiesVerified,
        usualTreatmentsRaw = treatments,
        medicalHistoryRaw = history,
        hasLastMealEvent = hasLastMealEvent,
        hasAnyEvent = hasAnyEvent,
    )
    val completion = SampleCompletenessChecker.completionRate(statuses)
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(patient.label) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Retour") }
                },
                actions = {
                    IconButton(onClick = onOpenDrugFormulary) {
                        Icon(Icons.Filled.Medication, contentDescription = "Posologie pédiatrique")
                    }
                    IconButton(onClick = {
                        val pdf = ReportExporter.buildPdfReport(context, patient, events)
                        ReportExporter.sharePdf(context, pdf)
                    }) {
                        Icon(Icons.Filled.Share, contentDescription = "Exporter / partager le rapport")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Text("Complétude SAMPLE : ${(completion * 100).toInt()}%", style = MaterialTheme.typography.titleMedium)
            LinearProgressIndicator(progress = completion, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))

            statuses.forEach { status ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(sampleFieldLabel(status.field))
                    Text(
                        status.note,
                        color = if (status.isComplete) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = allergies, onValueChange = { allergies = it },
                label = { Text("Allergies") }, modifier = Modifier.fillMaxWidth(),
            )
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Checkbox(checked = allergiesVerified, onCheckedChange = { allergiesVerified = it })
                Text("Allergies vérifiées")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = history, onValueChange = { history = it },
                label = { Text("Antécédents médicaux") }, modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = treatments, onValueChange = { treatments = it },
                label = { Text("Traitements habituels") }, modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    onSave(
                        patient.copy(
                            allergiesRaw = allergies.ifBlank { null },
                            allergiesVerified = allergiesVerified,
                            medicalHistoryRaw = history.ifBlank { null },
                            usualTreatmentsRaw = treatments.ifBlank { null },
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Enregistrer") }
        }
    }
}

private fun sampleFieldLabel(field: SampleCompletenessChecker.SampleField): String = when (field) {
    SampleCompletenessChecker.SampleField.SIGNS_SYMPTOMS -> "Signes/Symptômes"
    SampleCompletenessChecker.SampleField.ALLERGIES -> "Allergies"
    SampleCompletenessChecker.SampleField.MEDICATIONS -> "Médicaments"
    SampleCompletenessChecker.SampleField.PAST_HISTORY -> "Passé médical"
    SampleCompletenessChecker.SampleField.LAST_MEAL -> "Dernier repas"
    SampleCompletenessChecker.SampleField.EVENTS -> "Événements"
}
