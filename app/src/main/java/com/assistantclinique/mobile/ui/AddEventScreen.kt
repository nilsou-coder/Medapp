package com.assistantclinique.mobile.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.assistantclinique.mobile.data.codes.ClinicalCodeRegistry
import com.assistantclinique.mobile.data.codes.CodeDef
import com.assistantclinique.mobile.data.db.entities.EventType

/**
 * Saisie manuelle d'un événement timeline à partir du référentiel de codes.
 * Alternative tactile à la dictée vocale (voir VoiceDictationManager).
 */
@Composable
fun AddEventScreen(
    initialType: EventType = EventType.CONSTANTE,
    onSave: (type: EventType, code: String, value: String?, unit: String?) -> Unit,
    onCancel: () -> Unit,
) {
    var selectedType by remember { mutableStateOf(initialType) }
    var selectedCode by remember { mutableStateOf<CodeDef?>(null) }
    var value by remember { mutableStateOf("") }

    Scaffold(topBar = { TopAppBar(title = { Text("Nouvel événement") }) }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            SingleChoiceSegment(
                options = EventType.entries,
                selected = selectedType,
                label = { it.name.lowercase().replaceFirstChar(Char::uppercase) },
                onSelect = { selectedType = it; selectedCode = null },
            )
            Spacer(Modifier.height(12.dp))

            val codes = ClinicalCodeRegistry.forType(selectedType)
            LazyColumn(Modifier.weight(1f)) {
                items(codes, key = { it.code }) { codeDef ->
                    ListItem(
                        headlineContent = { Text(codeDef.displayName) },
                        supportingContent = codeDef.unit?.let { { Text(it) } },
                        leadingContent = {
                            RadioButton(
                                selected = selectedCode == codeDef,
                                onClick = { selectedCode = codeDef },
                            )
                        },
                        modifier = Modifier.clickable { selectedCode = codeDef },
                    )
                }
            }

            if (selectedCode?.isNumeric == true) {
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it.filter { c -> c.isDigit() || c == '.' || c == '-' } },
                    label = { Text("Valeur" + (selectedCode?.unit?.let { " ($it)" } ?: "")) },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                )
            }

            Spacer(Modifier.height(16.dp))
            Row {
                OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) { Text("Annuler") }
                Spacer(Modifier.width(8.dp))
                Button(
                    enabled = selectedCode != null,
                    onClick = {
                        selectedCode?.let { code ->
                            onSave(
                                selectedType,
                                code.code,
                                if (code.isNumeric) value.ifBlank { null } else code.displayName,
                                code.unit,
                            )
                        }
                    },
                    modifier = Modifier.weight(1f),
                ) { Text("Enregistrer") }
            }
        }
    }
}

@Composable
private fun <T> SingleChoiceSegment(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
) {
    Row {
        options.forEach { option ->
            FilterChip(
                selected = option == selected,
                onClick = { onSelect(option) },
                label = { Text(label(option)) },
                modifier = Modifier.padding(end = 4.dp),
            )
        }
    }
}
