package com.example.easylunch.ui.auth

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import com.example.easylunch.ui.theme.PaletaOscura

/**
 * Fondo de las pantallas de acceso: azul noche (#0B111A, el de la landing web), un patrón lineal de
 * verduras dibujado a mano en Canvas a muy baja opacidad y un resplandor ámbar detrás de la tarjeta.
 * Siempre es oscuro, aunque la app esté en tema claro.
 */
@Composable
fun FondoAuth(modifier: Modifier = Modifier, centroResplandor: Float = 0.42f) {
    val fondo = PaletaOscura.fondo
    val ambar = PaletaOscura.primario
    Canvas(modifier.fillMaxSize()) {
        drawRect(fondo)
        // Resplandor radial ámbar detrás de la tarjeta.
        drawRect(
            Brush.radialGradient(
                listOf(ambar.copy(alpha = 0.22f), ambar.copy(alpha = 0.06f), Color.Transparent),
                center = Offset(size.width / 2, size.height * centroResplandor),
                radius = size.maxDimension * 0.55f
            )
        )
        patronVerduras(Color.White.copy(alpha = 0.08f))
    }
}

private typealias Dibujo = DrawScope.(Float, Stroke, Color) -> Unit

/** Verduras en trazo lineal; cada una se dibuja en un cuadro de lado `t`. */
private val VERDURAS: List<Dibujo> = listOf(
    // Zanahoria
    { t, s, c ->
        val p = Path().apply { moveTo(t * 0.35f, t * 0.3f); lineTo(t * 0.65f, t * 0.3f); lineTo(t * 0.5f, t * 0.95f); close() }
        drawPath(p, c, style = s)
        drawLine(c, Offset(t * 0.42f, t * 0.5f), Offset(t * 0.52f, t * 0.5f), s.width, StrokeCap.Round)
        drawLine(c, Offset(t * 0.48f, t * 0.7f), Offset(t * 0.55f, t * 0.7f), s.width, StrokeCap.Round)
        drawLine(c, Offset(t * 0.5f, t * 0.3f), Offset(t * 0.4f, t * 0.05f), s.width, StrokeCap.Round)
        drawLine(c, Offset(t * 0.5f, t * 0.3f), Offset(t * 0.5f, t * 0.02f), s.width, StrokeCap.Round)
        drawLine(c, Offset(t * 0.5f, t * 0.3f), Offset(t * 0.62f, t * 0.06f), s.width, StrokeCap.Round)
    },
    // Jitomate
    { t, s, c ->
        drawOval(c, Offset(t * 0.15f, t * 0.3f), Size(t * 0.7f, t * 0.6f), style = s)
        drawLine(c, Offset(t * 0.5f, t * 0.32f), Offset(t * 0.5f, t * 0.15f), s.width, StrokeCap.Round)
        drawLine(c, Offset(t * 0.5f, t * 0.32f), Offset(t * 0.35f, t * 0.24f), s.width, StrokeCap.Round)
        drawLine(c, Offset(t * 0.5f, t * 0.32f), Offset(t * 0.65f, t * 0.24f), s.width, StrokeCap.Round)
    },
    // Champiñón
    { t, s, c ->
        drawArc(c, 180f, 180f, false, Offset(t * 0.15f, t * 0.2f), Size(t * 0.7f, t * 0.6f), style = s)
        drawLine(c, Offset(t * 0.15f, t * 0.5f), Offset(t * 0.85f, t * 0.5f), s.width, StrokeCap.Round)
        drawRoundRect(c, Offset(t * 0.4f, t * 0.5f), Size(t * 0.2f, t * 0.35f), androidx.compose.ui.geometry.CornerRadius(t * 0.08f), style = s)
    },
    // Chile
    { t, s, c ->
        val p = Path().apply {
            moveTo(t * 0.3f, t * 0.25f)
            cubicTo(t * 0.2f, t * 0.6f, t * 0.45f, t * 0.9f, t * 0.8f, t * 0.9f)
            cubicTo(t * 0.55f, t * 0.75f, t * 0.45f, t * 0.5f, t * 0.45f, t * 0.25f)
            close()
        }
        drawPath(p, c, style = s)
        drawLine(c, Offset(t * 0.37f, t * 0.25f), Offset(t * 0.42f, t * 0.08f), s.width, StrokeCap.Round)
    },
    // Aguacate
    { t, s, c ->
        drawOval(c, Offset(t * 0.22f, t * 0.12f), Size(t * 0.56f, t * 0.8f), style = s)
        drawCircle(c, t * 0.13f, Offset(t * 0.5f, t * 0.6f), style = s)
    },
    // Ejote / chícharo
    { t, s, c ->
        drawArc(c, 200f, 140f, false, Offset(t * 0.05f, t * 0.25f), Size(t * 0.9f, t * 0.9f), style = s)
        drawArc(c, 200f, 140f, false, Offset(t * 0.05f, t * 0.4f), Size(t * 0.9f, t * 0.6f), style = s)
        drawCircle(c, t * 0.05f, Offset(t * 0.32f, t * 0.47f), style = s)
        drawCircle(c, t * 0.05f, Offset(t * 0.5f, t * 0.43f), style = s)
        drawCircle(c, t * 0.05f, Offset(t * 0.68f, t * 0.47f), style = s)
    },
    // Hoja (lechuga / hierba)
    { t, s, c ->
        val p = Path().apply {
            moveTo(t * 0.5f, t * 0.95f)
            cubicTo(t * 0.05f, t * 0.6f, t * 0.25f, t * 0.15f, t * 0.5f, t * 0.05f)
            cubicTo(t * 0.75f, t * 0.15f, t * 0.95f, t * 0.6f, t * 0.5f, t * 0.95f)
        }
        drawPath(p, c, style = s)
        drawLine(c, Offset(t * 0.5f, t * 0.95f), Offset(t * 0.5f, t * 0.15f), s.width, StrokeCap.Round)
        drawLine(c, Offset(t * 0.5f, t * 0.5f), Offset(t * 0.32f, t * 0.35f), s.width, StrokeCap.Round)
        drawLine(c, Offset(t * 0.5f, t * 0.62f), Offset(t * 0.68f, t * 0.47f), s.width, StrokeCap.Round)
    },
    // Cebolla
    { t, s, c ->
        val p = Path().apply {
            moveTo(t * 0.5f, t * 0.2f)
            cubicTo(t * 0.1f, t * 0.45f, t * 0.15f, t * 0.9f, t * 0.5f, t * 0.9f)
            cubicTo(t * 0.85f, t * 0.9f, t * 0.9f, t * 0.45f, t * 0.5f, t * 0.2f)
        }
        drawPath(p, c, style = s)
        drawLine(c, Offset(t * 0.5f, t * 0.2f), Offset(t * 0.45f, t * 0.03f), s.width, StrokeCap.Round)
        drawLine(c, Offset(t * 0.5f, t * 0.2f), Offset(t * 0.58f, t * 0.05f), s.width, StrokeCap.Round)
        drawArc(c, 120f, 120f, false, Offset(t * 0.3f, t * 0.4f), Size(t * 0.4f, t * 0.45f), style = s)
    }
)

/** Repite las verduras en una cuadrícula desfasada, con giros leves para que parezca dibujado a mano. */
private fun DrawScope.patronVerduras(color: Color) {
    val celda = 92.dp.toPx()
    val t = celda * 0.48f
    val trazo = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
    val columnas = (size.width / celda).toInt() + 2
    val filas = (size.height / celda).toInt() + 2
    for (fila in 0 until filas) {
        for (col in 0 until columnas) {
            val i = (fila * 3 + col * 5) % VERDURAS.size
            val x = col * celda + if (fila % 2 == 0) 0f else celda / 2
            val y = fila * celda
            val giro = ((fila * 7 + col * 13) % 5 - 2) * 9f
            translate(x + (celda - t) / 2, y + (celda - t) / 2) {
                rotate(giro, pivot = Offset(t / 2, t / 2)) { VERDURAS[i](this, t, trazo, color) }
            }
        }
    }
}
