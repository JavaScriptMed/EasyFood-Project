package com.example.easylunch.ui.common

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.easylunch.data.network.ApiError
import com.example.easylunch.data.network.ApiResult
import com.example.easylunch.ui.theme.LocalPaleta
import com.example.easylunch.ui.theme.NUMEROS_TABULARES
import kotlinx.coroutines.delay
import java.time.Instant

// ---------- Atajos a la paleta del tema (cambian solos entre claro y oscuro) ----------
val Mostaza: Color @Composable @ReadOnlyComposable get() = LocalPaleta.current.primario
val SobreMostaza: Color @Composable @ReadOnlyComposable get() = LocalPaleta.current.sobrePrimario
val MostazaClaro: Color @Composable @ReadOnlyComposable get() = LocalPaleta.current.primarioSuave
val AcentoTexto: Color @Composable @ReadOnlyComposable get() = LocalPaleta.current.acentoTexto
val FondoApp: Color @Composable @ReadOnlyComposable get() = LocalPaleta.current.fondo
val Superficie: Color @Composable @ReadOnlyComposable get() = LocalPaleta.current.superficie
val SuperficieVariante: Color @Composable @ReadOnlyComposable get() = LocalPaleta.current.superficieVariante
val Borde: Color @Composable @ReadOnlyComposable get() = LocalPaleta.current.borde
val BarraOscura: Color @Composable @ReadOnlyComposable get() = LocalPaleta.current.barraNavegacion
val IconoBarraInactivo: Color @Composable @ReadOnlyComposable get() = LocalPaleta.current.iconoBarraInactivo
val TextoTitulo: Color @Composable @ReadOnlyComposable get() = LocalPaleta.current.titulo
val TextoSuave: Color @Composable @ReadOnlyComposable get() = LocalPaleta.current.textoSuave
val VerdeOk: Color @Composable @ReadOnlyComposable get() = LocalPaleta.current.ok
val FondoOk: Color @Composable @ReadOnlyComposable get() = LocalPaleta.current.fondoOk
val RojoError: Color @Composable @ReadOnlyComposable get() = LocalPaleta.current.error
val FondoError: Color @Composable @ReadOnlyComposable get() = LocalPaleta.current.fondoError
val AzulInfo: Color @Composable @ReadOnlyComposable get() = LocalPaleta.current.info
val FondoInfo: Color @Composable @ReadOnlyComposable get() = LocalPaleta.current.fondoInfo

/**
 * Movimiento Expressive: sin duraciones fijas. `espacial` (posición, tamaño, escala) usa resortes
 * con un ligero rebote; `efecto` (opacidad, color) usa resortes sin rebote.
 */
object Movimiento {
    // Mismos valores que los tokens de MotionScheme.expressive() de Material 3
    // (en material3 1.4.0 esa API todavía es interna).
    fun <T> espacial(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.8f, stiffness = 380f)
    fun <T> espacialRapido(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.6f, stiffness = 800f)
    fun <T> espacialLento(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.8f, stiffness = 200f)
    fun <T> efecto(): FiniteAnimationSpec<T> = spring(dampingRatio = 1f, stiffness = 1600f)
    fun <T> efectoRapido(): FiniteAnimationSpec<T> = spring(dampingRatio = 1f, stiffness = 3800f)
}

/** Espacio bajo las listas para que la barra flotante y el FAB nunca tapen el último elemento. */
val EspacioInferiorLista: Dp = 110.dp

/** Estado de una carga de datos: cargando, listo o falla (vacío lo decide cada pantalla). */
sealed interface Carga<out T> {
    data object Cargando : Carga<Nothing>
    data class Listo<T>(val datos: T) : Carga<T>
    data class Falla(val error: ApiError) : Carga<Nothing>
}

fun <T> ApiResult<T>.aCarga(): Carga<T> = when (this) {
    is ApiResult.Ok -> Carga.Listo(datos)
    is ApiResult.Err -> Carga.Falla(error)
}

/** Los 4 estados de una pantalla: cargando (skeleton), error (con reintentar), vacío y éxito, con fundido entre ellos. */
@Composable
fun <T> CargaView(
    carga: Carga<T>,
    onReintentar: () -> Unit,
    modifier: Modifier = Modifier,
    esVacio: (T) -> Boolean = { false },
    vacio: @Composable () -> Unit = {},
    contenido: @Composable (T) -> Unit
) {
    val clase = when (carga) {
        is Carga.Cargando -> 0
        is Carga.Falla -> 1
        is Carga.Listo -> 2
    }
    androidx.compose.animation.Crossfade(clase, animationSpec = Movimiento.efecto(), label = "carga", modifier = modifier) { c ->
        when (c) {
            0 -> PantallaCargando()
            1 -> (carga as? Carga.Falla)?.let { PantallaError(it.error, onReintentar) } ?: PantallaCargando()
            else -> (carga as? Carga.Listo)?.let { if (esVacio(it.datos)) vacio() else contenido(it.datos) } ?: PantallaCargando()
        }
    }
}

/** Brillo que recorre los bloques del skeleton. */
fun Modifier.shimmer(forma: RoundedCornerShape = RoundedCornerShape(12.dp)): Modifier = composed {
    val base = SuperficieVariante
    val brillo = Superficie
    val t = rememberInfiniteTransition(label = "shimmer")
    val x by t.animateFloat(
        initialValue = -400f, targetValue = 1200f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing)), label = "x"
    )
    background(Brush.linearGradient(listOf(base, brillo, base), start = Offset(x, 0f), end = Offset(x + 400f, 200f)), forma)
}

/** Skeleton con forma de tarjetas en lugar de un spinner que bloquea la pantalla. */
@Composable
fun PantallaCargando(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.fillMaxWidth().height(56.dp).shimmer())
        repeat(3) {
            Column(Modifier.fillMaxWidth().background(Superficie, RoundedCornerShape(16.dp)).padding(16.dp)) {
                Box(Modifier.fillMaxWidth(0.4f).height(18.dp).shimmer(RoundedCornerShape(6.dp)))
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(56.dp).shimmer())
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Box(Modifier.fillMaxWidth(0.8f).height(14.dp).shimmer(RoundedCornerShape(6.dp)))
                        Spacer(Modifier.height(8.dp))
                        Box(Modifier.fillMaxWidth(0.5f).height(14.dp).shimmer(RoundedCornerShape(6.dp)))
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaError(error: ApiError, onReintentar: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            if (error.sinConexion) Icons.Default.CloudOff else Icons.Default.ErrorOutline,
            contentDescription = null, tint = RojoError, modifier = Modifier.size(48.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(error.mensaje, textAlign = TextAlign.Center, color = TextoTitulo, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onReintentar, modifier = Modifier.heightIn(min = 48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Mostaza, contentColor = SobreMostaza)) {
            Text("Reintentar")
        }
    }
}

@Composable
fun PantallaVacia(titulo: String, texto: String, modifier: Modifier = Modifier, icono: ImageVector = Icons.Default.Inbox, accion: (@Composable () -> Unit)? = null) {
    Column(
        modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icono, contentDescription = null, tint = TextoSuave, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(12.dp))
        Text(titulo, style = MaterialTheme.typography.titleMedium, color = TextoTitulo, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text(texto, color = TextoSuave, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium)
        if (accion != null) {
            Spacer(Modifier.height(16.dp))
            accion()
        }
    }
}

@Composable
fun AvisoError(texto: String?, modifier: Modifier = Modifier) {
    if (texto.isNullOrBlank()) return
    Aviso(texto, FondoError, RojoError, Icons.Default.ErrorOutline, modifier)
}

@Composable
fun AvisoInfo(texto: String, modifier: Modifier = Modifier, color: Color = AcentoTexto) {
    Aviso(texto, MostazaClaro, color, Icons.Default.Info, modifier)
}

@Composable
fun AvisoOk(texto: String?, modifier: Modifier = Modifier) {
    if (texto.isNullOrBlank()) return
    Aviso(texto, FondoOk, VerdeOk, Icons.Default.Info, modifier)
}

@Composable
private fun Aviso(texto: String, fondo: Color, color: Color, icono: ImageVector, modifier: Modifier) {
    Row(
        modifier.fillMaxWidth().background(fondo, RoundedCornerShape(12.dp)).padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(texto, color = color, style = MaterialTheme.typography.bodyMedium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperior(titulo: String, onBack: (() -> Unit)? = null, acciones: @Composable RowScope.() -> Unit = {}) {
    TopAppBar(
        title = { Text(titulo, style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
            if (onBack != null) IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
            }
        },
        actions = acciones,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Superficie, titleContentColor = TextoTitulo,
            navigationIconContentColor = TextoTitulo, actionIconContentColor = TextoTitulo
        )
    )
}

/**
 * Hundimiento táctil: al presionar baja a 0.96 con un resorte rápido y vibra levemente.
 * Se usa en botones principales y tarjetas presionables.
 */
@Composable
fun Modifier.hundimiento(interaccion: MutableInteractionSource): Modifier {
    val presionado by interaccion.collectIsPressedAsState()
    val haptica = LocalHapticFeedback.current
    LaunchedEffect(presionado) { if (presionado) haptica.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
    val escala by animateFloatAsState(if (presionado) 0.96f else 1f, Movimiento.espacialRapido(), label = "hundimiento")
    return this.graphicsLayer { scaleX = escala; scaleY = escala }
}

/** Destello ámbar que recorre el borde de la acción principal para guiar la atención. */
@Composable
fun Modifier.bordeBrillante(radio: Dp = 16.dp, grosor: Dp = 2.dp): Modifier {
    val brillo = LocalPaleta.current.acentoTexto
    val base = Mostaza.copy(alpha = 0f)
    val t = rememberInfiniteTransition(label = "borde")
    val fase by t.animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "fase")
    return drawWithContent {
        drawContent()
        val ancho = 0.12f
        val p = fase.coerceIn(ancho, 1f - ancho)
        val pincel = Brush.sweepGradient(
            0f to base, (p - ancho) to base, p to brillo, (p + ancho) to base, 1f to base,
            center = Offset(size.width / 2, size.height / 2)
        )
        val g = grosor.toPx()
        drawRoundRect(
            brush = pincel, topLeft = Offset(g / 2, g / 2),
            size = androidx.compose.ui.geometry.Size(size.width - g, size.height - g),
            cornerRadius = CornerRadius(radio.toPx()), style = Stroke(g)
        )
    }
}

@Composable
fun BotonPrincipal(
    texto: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    habilitado: Boolean = true, cargando: Boolean = false, destacado: Boolean = false
) {
    val interaccion = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        enabled = habilitado && !cargando,
        interactionSource = interaccion,
        modifier = modifier.fillMaxWidth().heightIn(min = 52.dp).hundimiento(interaccion)
            .then(if (destacado && habilitado) Modifier.bordeBrillante() else Modifier),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Mostaza, contentColor = SobreMostaza)
    ) {
        androidx.compose.animation.AnimatedContent(cargando, label = "boton") { c ->
            if (c) CircularProgressIndicator(Modifier.size(22.dp), color = SobreMostaza, strokeWidth = 2.dp)
            else Text(texto, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun Tarjeta(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    borde: androidx.compose.foundation.BorderStroke? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    val m = modifier.fillMaxWidth()
    val colores = CardDefaults.cardColors(containerColor = Superficie, contentColor = TextoTitulo)
    val elevacion = CardDefaults.cardElevation(if (LocalPaleta.current.oscuro) 0.dp else 2.dp)
    val forma = RoundedCornerShape(16.dp)
    if (onClick != null) {
        val interaccion = remember { MutableInteractionSource() }
        Card(onClick = onClick, modifier = m.hundimiento(interaccion), shape = forma, colors = colores,
            elevation = elevacion, border = borde, interactionSource = interaccion) {
            Column(Modifier.padding(16.dp).animateContentSize(Movimiento.espacial()), content = contenido)
        }
    } else {
        Card(modifier = m, shape = forma, colors = colores, elevation = elevacion, border = borde) {
            Column(Modifier.padding(16.dp).animateContentSize(Movimiento.espacial()), content = contenido)
        }
    }
}

@Composable
fun Etiqueta(texto: String, fondo: Color = MostazaClaro, color: Color = AcentoTexto) {
    Text(
        texto, color = color, style = MaterialTheme.typography.labelMedium,
        modifier = Modifier.background(fondo, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

@Composable
fun FilaDato(etiqueta: String, valor: String, negrita: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(etiqueta, color = TextoSuave, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Text(valor, color = TextoTitulo, fontWeight = if (negrita) FontWeight.Bold else FontWeight.Normal, textAlign = TextAlign.End)
    }
}

@Composable
fun Estrellas(valor: Int, onCambio: (Int) -> Unit, etiqueta: String? = null) {
    Column {
        if (etiqueta != null) Text(etiqueta, color = TextoSuave, style = MaterialTheme.typography.bodySmall)
        Row {
            (1..5).forEach { n ->
                val activa = n <= valor
                val escala by animateFloatAsState(if (activa) 1f else 0.85f, Movimiento.espacial(), label = "estrella")
                Box(
                    Modifier.size(48.dp).selectable(selected = n == valor, role = Role.RadioButton, onClick = { onCambio(n) }),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (activa) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = "$n de 5 estrellas",
                        tint = Mostaza,
                        modifier = Modifier.size(34.dp).scale(escala)
                    )
                }
            }
        }
    }
}

/** Cuenta regresiva hacia un momento que manda el servidor (números tabulares: la línea no vibra). */
@Composable
fun CuentaRegresiva(objetivo: Instant?, prefijo: String, alVencer: () -> Unit = {}, color: Color = RojoError) {
    if (objetivo == null) return
    var restante by remember(objetivo) { mutableLongStateOf(objetivo.epochSecond - Instant.now().epochSecond) }
    LaunchedEffect(objetivo) {
        while (restante > 0) {
            delay(1000)
            restante = objetivo.epochSecond - Instant.now().epochSecond
        }
        alVencer()
    }
    Text(
        if (restante > 0) "$prefijo ${Formato.cuentaRegresiva(restante)}" else "$prefijo vencido",
        color = color,
        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = NUMEROS_TABULARES)
    )
}

@Composable
fun DialogoConfirmar(titulo: String, texto: String, confirmar: String, onConfirmar: () -> Unit, onCancelar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(titulo) },
        text = { Text(texto) },
        confirmButton = { TextButton(onClick = onConfirmar) { Text(confirmar, color = RojoError) } },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}
