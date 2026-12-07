package com.assistantclinique.mobile.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.assistantclinique.mobile.voice.VoiceDictationManager

/** Confirmation visuelle obligatoire avant toute écriture d'une saisie vocale. */
@Composable
fun VoiceConfirmationDialog(
    awaiting: VoiceDictationManager.State.AwaitingConfirmation,
    onConfirm: (String) -> Unit,
    onReject: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onReject,
        title = { Text("Confirmer la saisie vocale") },
        text = {
            Text(
                buildString {
                    append("« ${awaiting.recognizedText} »")
                    awaiting.confidence?.let { append("\n\nConfiance : ${(it * 100).toInt()}%") }
                }
            )
        },
        confirmButton = { TextButton(onClick = { onConfirm(awaiting.recognizedText) }) { Text("Valider") } },
        dismissButton = { TextButton(onClick = onReject) { Text("Reprendre") } },
    )
}
