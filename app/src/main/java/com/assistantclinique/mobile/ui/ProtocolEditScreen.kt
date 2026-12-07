package com.assistantclinique.mobile.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.assistantclinique.mobile.data.db.entities.ProtocolEntity
import com.assistantclinique.mobile.data.db.entities.ProtocolSource
import com.assistantclinique.mobile.data.protocol.ProtocolValidationError
import java.util.UUID

/**
 * Import/édition d'un protocole via son JSON brut (ProtocolSteps), validé
 * avant enregistrement (ProtocolValidator, côté ViewModel/Repository).
 * Pas d'éditeur visuel étape par étape en v1 — le JSON reste la source de
 * vérité, ce qui permet d'importer tel quel un protocole déjà rédigé par
 * une société savante.
 */
@Composable
fun ProtocolEditScreen(
    onSave: (ProtocolEntity, onResult: (List<ProtocolValidationError>) -> Unit) -> Unit,
    onBack: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var stepsJson by remember { mutableStateOf(SAMPLE_TEMPLATE) }
    var errors by remember { mutableStateOf<List<ProtocolValidationError>>(emptyList()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nouveau protocole") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, null) } },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Nom du protocole") }, modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "JSON du protocole (étapes + seuils d'alerte) :",
                style = MaterialTheme.typography.labelMedium,
            )
            OutlinedTextField(
                value = stepsJson, onValueChange = { stepsJson = it },
                modifier = Modifier.fillMaxWidth().weight(1f),
                textStyle = MaterialTheme.typography.bodySmall,
            )
            if (errors.isNotEmpty()) {
                Column(Modifier.padding(vertical = 8.dp)) {
                    errors.forEach { error ->
                        Text(
                            "• ${error.message}",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Button(
                enabled = name.isNotBlank(),
                onClick = {
                    val protocol = ProtocolEntity(
                        id = UUID.randomUUID().toString(),
                        name = name,
                        source = ProtocolSource.LOCAL,
                        version = null,
                        stepsJson = stepsJson,
                        isUserModified = true,
                        baseProtocolId = null,
                        updatedAtEpochMs = System.currentTimeMillis(),
                    )
                    onSave(protocol) { validationErrors ->
                        errors = validationErrors
                        if (validationErrors.isEmpty()) onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Valider et enregistrer") }
        }
    }
}

private val SAMPLE_TEMPLATE = """
{
  "steps": [
    { "order": 1, "title": "Étape 1", "instruction": "Décrire l'action à réaliser." }
  ],
  "alertThresholds": [],
  "scoreRefs": []
}
""".trimIndent()
