package com.assistantclinique.mobile.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.assistantclinique.mobile.util.PediatricDoseCalculator.DrugDoseReference

/**
 * Liste des médicaments importés. ⚠️ Un médicament non vérifié
 * (isVerifiedByClinician = false) est visible mais son calcul de dose
 * reste bloqué (voir PediatricDoseCalculator.computeDose).
 */
@Composable
fun DrugFormularyScreen(
    drugs: List<DrugDoseReference>,
    onOpenDrug: (String) -> Unit,
    onImport: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Posologie pédiatrique") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, null) } },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onImport) { Icon(Icons.Filled.Add, contentDescription = "Importer") }
        },
    ) { padding ->
        Column(Modifier.padding(padding)) {
            Text(
                "⚠️ Aucune donnée pré-chargée. Importez une table vérifiée par un pharmacien/médecin.",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
            if (drugs.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Aucun médicament importé.")
                }
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(drugs, key = { it.drugId }) { drug ->
                        ListItem(
                            headlineContent = { Text(drug.displayName) },
                            supportingContent = {
                                Text(
                                    if (drug.isVerifiedByClinician) {
                                        "Vérifié · ${drug.sourceReference}"
                                    } else {
                                        "⚠ Non vérifié — calcul bloqué"
                                    }
                                )
                            },
                            modifier = Modifier.fillMaxWidth().clickable { onOpenDrug(drug.drugId) },
                        )
                        Divider()
                    }
                }
            }
        }
    }
}
