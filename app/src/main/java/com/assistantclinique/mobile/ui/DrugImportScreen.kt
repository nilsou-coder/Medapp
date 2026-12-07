package com.assistantclinique.mobile.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.assistantclinique.mobile.data.repository.DrugImportError

@Composable
fun DrugImportScreen(
    onImport: (json: String, onResult: (Map<Int, DrugImportError>) -> Unit) -> Unit,
    onBack: () -> Unit,
) {
    var json by remember { mutableStateOf(TEMPLATE) }
    var errors by remember { mutableStateOf<Map<Int, DrugImportError>>(emptyMap()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Importer des médicaments") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, null) } },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            Text(
                "Collez ici un tableau JSON de médicaments vérifiés par un pharmacien/médecin " +
                    "(isVerifiedByClinician: true requis pour débloquer le calcul).",
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = json, onValueChange = { json = it },
                modifier = Modifier.fillMaxWidth().weight(1f),
                textStyle = MaterialTheme.typography.bodySmall,
            )
            if (errors.isNotEmpty()) {
                Column(Modifier.padding(vertical = 8.dp)) {
                    errors.forEach { (index, error) ->
                        Text("• Entrée $index : ${error.message}", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    onImport(json) { result ->
                        errors = result
                        if (result.isEmpty()) onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Importer") }
        }
    }
}

private val TEMPLATE = """
[
  {
    "drugId": "",
    "displayName": "",
    "doseMgPerKg": 0.0,
    "maxSingleDoseMg": null,
    "minAgeMonths": null,
    "concentrationMgPerMl": null,
    "sourceReference": "",
    "isVerifiedByClinician": false
  }
]
""".trimIndent()
