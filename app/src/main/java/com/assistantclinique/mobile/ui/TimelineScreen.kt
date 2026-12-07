package com.assistantclinique.mobile.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.assistantclinique.mobile.data.db.entities.EventType
import com.assistantclinique.mobile.data.db.entities.TimelineEventEntity
import com.assistantclinique.mobile.voice.VoiceDictationManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Timeline chronologique verticale : distingue visuellement constantes,
 * actes, traitements et symptômes (couleur + libellé de type).
 * Deux voies de saisie : bouton "+" (manuelle, via AddEventScreen) et
 * bouton micro (dictée, confirmation obligatoire avant écriture).
 */
@Composable
fun TimelineScreen(
    patientLabel: String,
    events: List<TimelineEventEntity>,
    onAddEvent: () -> Unit,
    onVoiceEventConfirmed: (text: String) -> Unit,
    onOpenRecord: () -> Unit,
    onOpenBodyMap: () -> Unit,
) {
    val context = LocalContext.current
    val voiceManager = remember { VoiceDictationManager(context) }
    val voiceState by voiceManager.state.collectAsState()
    DisposableEffect(Unit) { onDispose { voiceManager.release() } }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> if (granted) voiceManager.startListening() }

    fun onMicClick() {
        val hasPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (hasPermission) voiceManager.startListening() else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(patientLabel) },
                actions = {
                    IconButton(onClick = onOpenBodyMap) {
                        Icon(Icons.Filled.Accessibility, contentDescription = "Carte corporelle")
                    }
                    IconButton(onClick = onOpenRecord) {
                        Icon(Icons.Filled.Assignment, contentDescription = "Fiche patient (SAMPLE)")
                    }
                },
            )
        },
        floatingActionButton = {
            Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                FloatingActionButton(onClick = ::onMicClick) {
                    Icon(Icons.Filled.Mic, contentDescription = "Dictée vocale")
                }
                Spacer(Modifier.height(12.dp))
                ExtendedFloatingActionButton(
                    text = { Text("Ajouter") },
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    onClick = onAddEvent,
                )
            }
        },
    ) { padding ->
        (voiceState as? VoiceDictationManager.State.AwaitingConfirmation)?.let { awaiting ->
            VoiceConfirmationDialog(
                awaiting = awaiting,
                onConfirm = { text -> voiceManager.confirm(); onVoiceEventConfirmed(text) },
                onReject = { voiceManager.reject() },
            )
        }
        (voiceState as? VoiceDictationManager.State.Error)?.let { error ->
            Text(error.message, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(padding).padding(8.dp))
        }
        if (events.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("Aucun événement consigné pour cette fiche.")
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding)) {
                items(events, key = { it.eventId }) { event -> TimelineRow(event) }
            }
        }
    }
}

private val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.FRANCE)

@Composable
private fun TimelineRow(event: TimelineEventEntity) {
    val (label, color) = when (event.type) {
        EventType.CONSTANTE -> "Constante" to Color(0xFF1565C0)
        EventType.ACTE -> "Acte" to Color(0xFF2E7D32)
        EventType.TRAITEMENT -> "Traitement" to Color(0xFF6A1B9A)
        EventType.SYMPTOME -> "Symptôme" to Color(0xFFC62828)
    }

    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Box(
            Modifier
                .padding(top = 4.dp, end = 12.dp)
                .size(12.dp)
                .background(color, shape = androidx.compose.foundation.shape.CircleShape),
        )
        Column(Modifier.weight(1f)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = color)
                Text(
                    timeFormatter.format(Date(event.timestampEpochMs)),
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            Text(
                buildString {
                    append(event.code)
                    event.value?.let { append(" : $it") }
                    event.unit?.let { append(" $it") }
                },
                style = MaterialTheme.typography.bodyMedium,
            )
            if (event.enteredViaVoice) {
                Text("🎙 saisi par dictée", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
