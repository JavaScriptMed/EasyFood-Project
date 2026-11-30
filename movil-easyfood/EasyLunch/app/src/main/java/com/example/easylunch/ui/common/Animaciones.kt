package com.example.easylunch.ui.common

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.*
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.easylunch.ui.theme.NUMEROS_TABULARES

/**
 * Odómetro: cada carácter que cambia entra deslizándose (desde abajo si el número sube,
 * desde arriba si baja) mientras el anterior sale. Los demás caracteres no se mueven.
 */
@Composable
fun Odometro(texto: String, style: TextStyle, color: Color, modifier: Modifier = Modifier) {
    var anterior by remember { mutableStateOf(texto) }
    val sube = remember(texto) {
        val a = anterior.filter { it.isDigit() }.toBigIntegerOrNull()
        val b = texto.filter { it.isDigit() }.toBigIntegerOrNull()
        a == null || b == null || b >= a
    }
    SideEffect { anterior = texto }
    val estilo = style.copy(fontFeatureSettings = NUMEROS_TABULARES, color = color)
    Row(modifier.semantics(mergeDescendants = true) { contentDescription = texto }) {
        texto.forEachIndexed { i, c ->
            AnimatedContent(
                targetState = c,
                transitionSpec = {
                    val dir = if (sube) 1 else -1
                    (slideInVertically(Movimiento.espacial()) { h -> h * dir } + fadeIn(Movimiento.efecto())) togetherWith
                        (slideOutVertically(Movimiento.espacial()) { h -> -h * dir } + fadeOut(Movimiento.efecto())) using
                        SizeTransform(clip = true)
                },
                label = "odometro$i"
            ) { ch -> Text(ch.toString(), style = estilo) }
        }
    }
}

/**
 * Botón que se transforma: "+" circular → píldora "− 1 +" (se ensancha con resorte, en el mismo punto).
 * `cantidad` = cuántas veces está el platillo en el pedido de ese día; `maximo` lo limita.
 */
@Composable
fun BotonCantidad(
    cantidad: Int,
    nombre: String,
    onMas: () -> Unit,
    onMenos: () -> Unit,
    modifier: Modifier = Modifier,
    maximo: Int = 2
) {
    val haptica = LocalHapticFeedback.current
    val interaccion = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier.animateContentSize(Movimiento.espacial()).hundimiento(interaccion),
        shape = CircleShape,
        color = Mostaza,
        contentColor = SobreMostaza,
        shadowElevation = 4.dp
    ) {
        AnimatedContent(
            targetState = cantidad > 0,
            transitionSpec = { fadeIn(Movimiento.efecto()) togetherWith fadeOut(Movimiento.efectoRapido()) },
            label = "cantidad"
        ) { abierto ->
            if (!abierto) {
                IconButton(onClick = { haptica.performHapticFeedback(HapticFeedbackType.TextHandleMove); onMas() }, interactionSource = interaccion) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar $nombre al pedido")
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { haptica.performHapticFeedback(HapticFeedbackType.TextHandleMove); onMenos() }) {
                        Icon(Icons.Default.Remove, contentDescription = "Quitar $nombre")
                    }
                    Odometro(cantidad.toString(), MaterialTheme.typography.titleMedium, SobreMostaza)
                    IconButton(
                        onClick = { haptica.performHapticFeedback(HapticFeedbackType.TextHandleMove); onMas() },
                        enabled = cantidad < maximo
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Agregar otro $nombre como extra")
                    }
                }
            }
        }
    }
}

/** Texto cuyo grosor pasa de 400 a 700 de forma progresiva al seleccionarse. */
@Composable
fun TextoPesoAnimado(texto: String, seleccionado: Boolean, style: TextStyle = MaterialTheme.typography.labelLarge, color: Color = Color.Unspecified) {
    val peso by animateIntAsState(if (seleccionado) 700 else 400, Movimiento.efecto(), label = "peso")
    Text(texto, style = style.copy(fontWeight = FontWeight(peso)), color = color)
}

/**
 * Inclinación 3D reactiva: la tarjeta rota unos grados siguiendo la inclinación del teléfono
 * (acelerómetro), con un reflejo de luz que se mueve en sentido contrario.
 * El sensor solo está activo mientras el elemento está en pantalla.
 */
@Composable
fun Modifier.inclinacion3D(maxGrados: Float = 6f): Modifier {
    val context = LocalContext.current
    var objetivoX by remember { mutableFloatStateOf(0f) }
    var objetivoY by remember { mutableFloatStateOf(0f) }
    DisposableEffect(Unit) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        var base: FloatArray? = null
        val gx = FloatArray(2)
        val oyente = object : SensorEventListener {
            override fun onSensorChanged(e: SensorEvent) {
                // Filtro de paso bajo para que no tiemble.
                gx[0] = gx[0] * 0.85f + e.values[0] * 0.15f
                gx[1] = gx[1] * 0.85f + e.values[1] * 0.15f
                val b = base ?: floatArrayOf(gx[0], gx[1]).also { base = it }
                objetivoY = ((gx[0] - b[0]) * 2.2f).coerceIn(-maxGrados, maxGrados)
                objetivoX = ((b[1] - gx[1]) * 2.2f).coerceIn(-maxGrados, maxGrados)
            }
            override fun onAccuracyChanged(s: Sensor?, a: Int) {}
        }
        if (sensor != null) sm.registerListener(oyente, sensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { sm?.unregisterListener(oyente) }
    }
    val rx by animateFloatAsState(objetivoX, Movimiento.espacialLento(), label = "rx")
    val ry by animateFloatAsState(objetivoY, Movimiento.espacialLento(), label = "ry")
    return this
        .graphicsLayer {
            rotationX = rx
            rotationY = ry
            cameraDistance = 14f * density
        }
        .drawWithContent {
            drawContent()
            val cx = size.width * (0.5f - ry / (maxGrados * 2.5f))
            val cy = size.height * (0.5f + rx / (maxGrados * 2.5f))
            drawRect(
                Brush.radialGradient(
                    listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(cx, cy), radius = size.maxDimension * 0.6f
                )
            )
        }
}

/** Une los dos ámbitos que necesita una transición de elemento compartido. */
@OptIn(ExperimentalSharedTransitionApi::class)
class EscenaCompartida(val compartida: SharedTransitionScope, val visibilidad: AnimatedVisibilityScope) {
    /** La foto viaja de la lista a la cabecera del detalle. */
    @Composable
    fun Modifier.fotoCompartida(clave: String): Modifier = with(compartida) {
        this@fotoCompartida.sharedElement(
            rememberSharedContentState("foto-$clave"), visibilidad,
            boundsTransform = BoundsTransform { _, _ -> Movimiento.espacial() }
        )
    }

    /** El título se escala hasta su lugar en el detalle. */
    @Composable
    fun Modifier.tituloCompartido(clave: String): Modifier = with(compartida) {
        this@tituloCompartido.sharedBounds(
            rememberSharedContentState("titulo-$clave"), visibilidad,
            boundsTransform = BoundsTransform { _, _ -> Movimiento.espacial() },
            resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds()
        )
    }
}
