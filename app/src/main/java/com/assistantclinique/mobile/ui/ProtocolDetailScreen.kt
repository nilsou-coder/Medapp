package com.assistantclinique.mobile.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.assistantclinique.mobile.data.db.entities.EventType
import com.assistantclinique.mobile.data.db.entities.ProtocolEntity
import com.assistantclinique.mobile.data.db.entities.TimelineEventEntity
import com.assistantclinique.mobile.data.protocol.*
import kotlinx.serialization.json.Json

/**
 * Détail d'un protocole : étapes + seuils d'alerte évalués en direct contre
 * les dernières constantes connues du patient actif.
 */
@Composable
fun ProtocolDetailScreen(
    protocol: ProtocolEntity,
    recentEvents: List<TimelineEventEntity>,
    onBack: () -> Unit,
) {
    val parsed = remember(protocol.stepsJson) {
        runCatching { Json { ignoreUnknownKeys = true }.decodeFromString(ProtocolSteps.serializer(), protocol.stepsJson) }
            .getOrNull()
    }

    val latestValuesByCode = remember(recentEvents) {
        recentEvents
            .filter { it.type == EventType.CONSTANTE }
            .groupBy { it.code }
            .mapNotNull { (code, events) ->
                val latest = events.maxByOrNull { it.timestampEpochMs }?.value?.toDoubleOrNull()
                latest?.let { code to it }
            }
            .toMap()
    }

    val triggeredAlerts = parsed?.let { AlertEvaluator.evaluate(it.alertThresholds, latestValuesByCode) } ?: emptyList()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(protocol.name) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, null) } },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState())) {
            if (parsed == null) {
                Text(
                    "Protocole illisible (JSON invalide).",
                    color = MaterialTheme.colorScheme.error,
                )
                return@Column
            }

            if (triggeredAlerts.isNotEmpty()) {
                Text("Alertes actives", style = MaterialTheme.typography.titleMedium)
                triggeredAlerts.forEach { alert ->
                    val color = when (alert.threshold.severity) {
                        Severity.INFO -> MaterialTheme.colorScheme.primary
                        Severity.ALERTE -> Color(0xFFEF6C00)
                        Severity.CRITIQUE -> MaterialTheme.colorScheme.error
                    }
                    Text(
                        "⚠ ${alert.threshold.message} (${alert.threshold.parameterCode} = ${alert.observedValue})",
                        color = color,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                }
                Divider(Modifier.padding(vertical = 12.dp))
            }

            Text("Étapes", style = MaterialTheme.typography.titleMedium)
            parsed.steps.sortedBy { it.order }.forEach { step ->
                Column(Modifier.padding(vertical = 8.dp)) {
                    Text("${step.order}. ${step.title}", style = MaterialTheme.typography.bodyLarge)
                    Text(step.instruction, style = MaterialTheme.typography.bodyMedium)
                    if (step.isConditional) {
                        Text(
                            "Condition : ${step.conditionDescription ?: "—"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }
        }
    }
}
