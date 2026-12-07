package com.assistantclinique.mobile.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.assistantclinique.mobile.data.db.entities.PatientEntity
import com.assistantclinique.mobile.util.PediatricDoseCalculator

@Composable
fun DoseCalculatorScreen(
    drug: PediatricDoseCalculator.DrugDoseReference,
    patient: PatientEntity?,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(drug.displayName) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, null) } },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            if (patient?.weightKg == null) {
                Text(
                    "Poids du patient inconnu — renseignez-le dans la fiche patient (SAMPLE) avant de calculer une dose.",
                    color = MaterialTheme.colorScheme.error,
                )
                return@Column
            }

            val result = PediatricDoseCalculator.computeDose(
                drug = drug,
                weightKg = patient.weightKg,
                weightIsEstimated = patient.weightIsEstimated,
                ageMonths = patient.ageYears?.let { it * 12 },
            )

            result.fold(
                onSuccess = { dose ->
                    Text("Dose calculée : ${"%.2f".format(dose.computedDoseMg)} mg", style = MaterialTheme.typography.headlineSmall)
                    if (dose.wasCappedByMaxDose) {
                        Text("⚠ Dose plafonnée à la dose maximale documentée.", color = MaterialTheme.colorScheme.error)
                    }
                    dose.volumeMl?.let {
                        Text("Volume : ${"%.2f".format(it)} mL (concentration ${drug.concentrationMgPerMl} mg/mL)")
                    }
                    Spacer(Modifier.height(8.dp))
                    dose.warnings.forEach { Text("⚠ $it", color = MaterialTheme.colorScheme.error) }
                    Spacer(Modifier.height(16.dp))
                    Text("Source : ${drug.sourceReference}", style = MaterialTheme.typography.bodySmall)
                },
                onFailure = { error ->
                    Text(
                        error.message ?: "Calcul impossible.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                },
            )
        }
    }
}
