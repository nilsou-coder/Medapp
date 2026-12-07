package com.assistantclinique.mobile.voice

import android.content.Context
import android.content.Intent
import android.os.Build
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * Dictée vocale avec confirmation visuelle obligatoire avant tout
 * enregistrement en base — le texte reconnu n'est jamais écrit directement
 * dans la timeline, il doit d'abord être confirmé (ou rejeté) par l'utilisateur.
 *
 * Contrainte "100% local" : `SpeechRecognizer.isOnDeviceRecognitionAvailable()`
 * (API 33+) permet de vérifier qu'un moteur de reconnaissance embarqué est
 * disponible, et `EXTRA_PREFER_OFFLINE` demande au système de le privilégier.
 * Sur un appareil/version sans moteur on-device, le système peut retomber
 * sur un service en ligne : `requireOnDevice` bloque ce cas si demandé.
 */
class VoiceDictationManager(private val context: Context) {

    sealed class State {
        object Idle : State()
        object Listening : State()
        data class AwaitingConfirmation(val recognizedText: String, val confidence: Float?) : State()
        data class Error(val message: String) : State()
    }

    private val _state = MutableStateFlow<State>(State.Idle)
    val state: StateFlow<State> = _state.asStateFlow()

    private var recognizer: SpeechRecognizer? = null

    fun isOnDeviceAvailable(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            SpeechRecognizer.isOnDeviceRecognitionAvailable(context)

    fun startListening(requireOnDevice: Boolean = true) {
        if (requireOnDevice && !isOnDeviceAvailable()) {
            _state.value = State.Error(
                "Reconnaissance vocale embarquée indisponible sur cet appareil/cette version Android."
            )
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            _state.value = State.Error("Reconnaissance vocale non disponible sur cet appareil.")
            return
        }

        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(listener)
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.FRENCH.toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }

        _state.value = State.Listening
        recognizer?.startListening(intent)
    }

    /** L'utilisateur confirme que le texte reconnu est correct. */
    fun confirm(): String? {
        val current = _state.value
        return if (current is State.AwaitingConfirmation) {
            _state.value = State.Idle
            current.recognizedText
        } else null
    }

    /** L'utilisateur rejette la reconnaissance (reprend une nouvelle écoute ou abandonne). */
    fun reject() {
        _state.value = State.Idle
    }

    fun release() {
        recognizer?.destroy()
        recognizer = null
    }

    private val listener = object : RecognitionListener {
        override fun onResults(results: android.os.Bundle) {
            val matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val confidences = results.getFloatArray(SpeechRecognizer.CONFIDENCE_SCORES)
            val text = matches?.firstOrNull()
            if (text.isNullOrBlank()) {
                _state.value = State.Error("Aucun texte reconnu.")
            } else {
                _state.value = State.AwaitingConfirmation(text, confidences?.firstOrNull())
            }
        }

        override fun onError(error: Int) {
            _state.value = State.Error("Erreur de reconnaissance (code $error).")
        }

        override fun onReadyForSpeech(params: android.os.Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}
        override fun onPartialResults(partialResults: android.os.Bundle?) {}
        override fun onEvent(eventType: Int, params: android.os.Bundle?) {}
    }
}
