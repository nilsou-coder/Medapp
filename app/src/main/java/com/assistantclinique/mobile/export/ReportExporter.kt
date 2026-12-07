package com.assistantclinique.mobile.export

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.assistantclinique.mobile.data.db.entities.PatientEntity
import com.assistantclinique.mobile.data.db.entities.TimelineEventEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Génère un rapport exploitable à partir d'une fiche patient + sa timeline,
 * sous forme de bloc texte brut structuré ou de PDF natif (sans dépendance
 * externe : android.graphics.pdf.PdfDocument).
 */
object ReportExporter {

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.FRANCE)

    fun buildPlainTextReport(patient: PatientEntity, events: List<TimelineEventEntity>): String =
        buildString {
            appendLine("=== FICHE PATIENT ===")
            appendLine("Identifiant : ${patient.label}")
            appendLine("Âge : ${patient.ageYears?.toString() ?: "inconnu"}")
            appendLine(
                "Poids : ${patient.weightKg?.toString() ?: "inconnu"}" +
                    if (patient.weightIsEstimated) " (estimé)" else ""
            )
            appendLine("Sexe : ${patient.sex}")
            appendLine("Allergies : ${patient.allergiesRaw ?: "non renseigné"}" +
                " [${if (patient.allergiesVerified) "vérifié" else "non vérifié"}]")
            appendLine("Antécédents : ${patient.medicalHistoryRaw ?: "non renseigné"}")
            appendLine("Traitements habituels : ${patient.usualTreatmentsRaw ?: "non renseigné"}")
            appendLine()
            appendLine("=== TIMELINE (${events.size} événements) ===")
            events.sortedBy { it.timestampEpochMs }.forEach { e ->
                appendLine(
                    "[${dateFormat.format(Date(e.timestampEpochMs))}] ${e.type} — ${e.code}" +
                        (e.value?.let { " : $it" } ?: "") + (e.unit?.let { " $it" } ?: "")
                )
            }
            appendLine()
            appendLine("Généré le ${dateFormat.format(Date())} — Assistant Clinique (export local)")
        }

    /** Génère un PDF simple (texte paginé) et retourne le fichier créé. */
    fun buildPdfReport(context: Context, patient: PatientEntity, events: List<TimelineEventEntity>): File {
        val text = buildPlainTextReport(patient, events)
        val document = PdfDocument()
        val paint = Paint().apply { textSize = 12f }
        val pageWidth = 595 // A4 approx en points
        val pageHeight = 842
        val margin = 40
        val lineHeight = 16

        var pageNumber = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas = page.canvas
        var y = margin

        text.lines().forEach { line ->
            if (y > pageHeight - margin) {
                document.finishPage(page)
                pageNumber++
                page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                canvas = page.canvas
                y = margin
            }
            canvas.drawText(line, margin.toFloat(), y.toFloat(), paint)
            y += lineHeight
        }
        document.finishPage(page)

        val outFile = File(context.getExternalFilesDir(null), "rapport_${patient.id}.pdf")
        FileOutputStream(outFile).use { document.writeTo(it) }
        document.close()
        return outFile
    }

    /** Partage un PDF déjà généré via le FileProvider (aucune donnée ne transite par le réseau). */
    fun sharePdf(context: Context, pdfFile: File) {
        val uri = FileProvider.getUriForFile(context, "com.assistantclinique.mobile.fileprovider", pdfFile)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Partager le rapport"))
    }
}
