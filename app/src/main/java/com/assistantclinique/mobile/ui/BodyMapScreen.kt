package com.assistantclinique.mobile.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.assistantclinique.mobile.data.codes.CodeDef
import kotlin.math.cos
import kotlin.math.sin

/**
 * Saisie tactile des symptômes sans clavier : silhouette humaine (Canvas,
 * tracé vectoriel simple en vue de face — pas un SVG anatomique détaillé,
 * mais une forme reconnaissable, pas de simples rectangles) + roue radiale
 * de symptômes par zone tapée.
 *
 * Les zones de détection tactile sont définies par les MÊMES coordonnées
 * fractionnaires (relatives à la taille du Canvas) que le dessin, pour que
 * la zone cliquable corresponde toujours à ce qui est affiché.
 */
enum class BodyRegion(val label: String) {
    TETE("Tête"), THORAX("Thorax"), ABDOMEN("Abdomen"),
    BRAS_GAUCHE("Bras gauche"), BRAS_DROIT("Bras droit"),
    JAMBE_GAUCHE("Jambe gauche"), JAMBE_DROITE("Jambe droite"),
}

/** Zone définie en fractions [0,1] de la largeur/hauteur du Canvas. */
private data class BodyZone(
    val region: BodyRegion,
    val left: Float, val top: Float, val right: Float, val bottom: Float,
) {
    fun containsFraction(fx: Float, fy: Float) = fx in left..right && fy in top..bottom
}

private val BODY_ZONES = listOf(
    BodyZone(BodyRegion.TETE, 0.36f, 0.02f, 0.64f, 0.16f),
    BodyZone(BodyRegion.THORAX, 0.28f, 0.18f, 0.72f, 0.42f),
    BodyZone(BodyRegion.ABDOMEN, 0.32f, 0.42f, 0.68f, 0.56f),
    BodyZone(BodyRegion.BRAS_GAUCHE, 0.06f, 0.20f, 0.27f, 0.54f),
    BodyZone(BodyRegion.BRAS_DROIT, 0.73f, 0.20f, 0.94f, 0.54f),
    BodyZone(BodyRegion.JAMBE_GAUCHE, 0.30f, 0.56f, 0.49f, 0.98f),
    BodyZone(BodyRegion.JAMBE_DROITE, 0.51f, 0.56f, 0.70f, 0.98f),
)

@Composable
fun BodyMapScreen(
    symptomOptions: List<CodeDef>,
    onSymptomSelected: (BodyRegion, CodeDef) -> Unit,
    onBack: () -> Unit,
) {
    var activeRegion by remember { mutableStateOf<BodyRegion?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Carte corporelle") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            BodySilhouetteCanvas(activeRegion = activeRegion, onRegionTap = { activeRegion = it })

            activeRegion?.let { region ->
                RadialSymptomWheel(
                    region = region,
                    options = symptomOptions,
                    onSelect = { code ->
                        onSymptomSelected(region, code)
                        activeRegion = null
                    },
                    onDismiss = { activeRegion = null },
                )
            }
        }
    }
}

@Composable
private fun BodySilhouetteCanvas(activeRegion: BodyRegion?, onRegionTap: (BodyRegion) -> Unit) {
    val bodyColor = Color(0xFF90A4AE)
    val highlightColor = MaterialTheme.colorScheme.primary

    Canvas(
        modifier = Modifier
            .width(260.dp)
            .height(460.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val fx = offset.x / size.width
                    val fy = offset.y / size.height
                    BODY_ZONES.firstOrNull { it.containsFraction(fx, fy) }?.let { onRegionTap(it.region) }
                }
            },
    ) {
        fun zoneRect(region: BodyRegion): Pair<Offset, Size> {
            val z = BODY_ZONES.first { it.region == region }
            val topLeft = Offset(z.left * size.width, z.top * size.height)
            val sz = Size((z.right - z.left) * size.width, (z.bottom - z.top) * size.height)
            return topLeft to sz
        }

        fun drawZone(region: BodyRegion, corner: Float = 24f) {
            val (topLeft, sz) = zoneRect(region)
            val color = if (region == activeRegion) highlightColor else bodyColor
            drawRoundRect(
                color = color.copy(alpha = 0.75f),
                topLeft = topLeft,
                size = sz,
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner, corner),
            )
            if (region == activeRegion) {
                drawRoundRect(
                    color = highlightColor,
                    topLeft = topLeft,
                    size = sz,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner, corner),
                    style = Stroke(width = 4f),
                )
            }
        }

        // Tête : cercle plutôt que rectangle arrondi, pour une silhouette reconnaissable.
        val headZone = BODY_ZONES.first { it.region == BodyRegion.TETE }
        val headCenter = Offset(
            (headZone.left + headZone.right) / 2f * size.width,
            (headZone.top + headZone.bottom) / 2f * size.height,
        )
        val headRadius = (headZone.bottom - headZone.top) / 2f * size.height
        drawCircle(
            color = (if (activeRegion == BodyRegion.TETE) highlightColor else bodyColor).copy(alpha = 0.75f),
            radius = headRadius,
            center = headCenter,
        )

        drawZone(BodyRegion.THORAX, corner = 40f)
        drawZone(BodyRegion.ABDOMEN, corner = 30f)
        drawZone(BodyRegion.BRAS_GAUCHE, corner = 30f)
        drawZone(BodyRegion.BRAS_DROIT, corner = 30f)
        drawZone(BodyRegion.JAMBE_GAUCHE, corner = 24f)
        drawZone(BodyRegion.JAMBE_DROITE, corner = 24f)
    }
}

@Composable
private fun RadialSymptomWheel(
    region: BodyRegion,
    options: List<CodeDef>,
    onSelect: (CodeDef) -> Unit,
    onDismiss: () -> Unit,
) {
    val radiusDp = 110.dp
    androidx.compose.ui.window.Popup(onDismissRequest = onDismiss) {
        Box(
            Modifier
                .size(radiusDp * 2)
                .background(Color.Black.copy(alpha = 0.05f), androidx.compose.foundation.shape.CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = androidx.compose.foundation.shape.CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(region.label, style = MaterialTheme.typography.labelSmall, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }

            val angleStep = 360f / options.size.coerceAtLeast(1)
            val density = androidx.compose.ui.platform.LocalDensity.current
            options.forEachIndexed { index, option ->
                val angleRad = Math.toRadians((index * angleStep - 90).toDouble())
                val radiusPx = with(density) { radiusDp.toPx() }
                val x = (radiusPx * cos(angleRad)).toFloat()
                val y = (radiusPx * sin(angleRad)).toFloat()

                Box(
                    Modifier
                        .offset { androidx.compose.ui.unit.IntOffset(x.toInt(), y.toInt()) }
                        .size(72.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .clickable { onSelect(option) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        option.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(4.dp),
                    )
                }
            }
        }
    }
}
