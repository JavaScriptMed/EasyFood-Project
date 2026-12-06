package com.example.easylunch.ui.theme

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Paleta semántica de EasyLunch. Las pantallas nunca usan hexadecimales:
 * leen estos roles (vía `MaterialTheme.colorScheme` o los atajos de `ui.common`).
 */
@Immutable
data class Paleta(
    val primario: Color,          // ámbar de la marca (botones principales, selección)
    val sobrePrimario: Color,     // texto/ícono encima del ámbar
    val primarioSuave: Color,     // fondos de selección, chips, avisos informativos
    val acentoTexto: Color,       // precios y textos de acento (legible sobre fondo/superficie)
    val fondo: Color,
    val superficie: Color,        // tarjetas y barras
    val superficieVariante: Color,// marcadores de imagen, deshabilitados, skeleton
    val borde: Color,
    val titulo: Color,            // información clave
    val textoSuave: Color,        // metadatos (onSurfaceVariant)
    val ok: Color,
    val fondoOk: Color,
    val error: Color,
    val fondoError: Color,
    val info: Color,
    val fondoInfo: Color,
    val barraNavegacion: Color,   // barra inferior flotante
    val iconoBarraInactivo: Color,
    val oscuro: Boolean
)

val PaletaClara = Paleta(
    primario = Color(0xFFFFB300),
    sobrePrimario = Color(0xFF111111),
    primarioSuave = Color(0xFFFFF4D6),
    acentoTexto = Color(0xFF8A6100),
    fondo = Color(0xFFFAFAFA),
    superficie = Color(0xFFFFFFFF),
    superficieVariante = Color(0xFFF1F1F1),
    borde = Color(0xFFE0E0E0),
    titulo = Color(0xFF2B2B2B),
    textoSuave = Color(0xFF6B6B6B),
    ok = Color(0xFF2E7D32),
    fondoOk = Color(0xFFE8F5E9),
    error = Color(0xFFC62828),
    fondoError = Color(0xFFFDECEA),
    info = Color(0xFF1565C0),
    fondoInfo = Color(0xFFE3F2FD),
    barraNavegacion = Color(0xFF1E1E1E),
    iconoBarraInactivo = Color(0xFFBDBDBD),
    oscuro = false
)

/** "Midnight Blue" de la landing web: azul noche + ámbar. */
val PaletaOscura = Paleta(
    primario = Color(0xFFFFB300),
    sobrePrimario = Color(0xFF111111),
    primarioSuave = Color(0xFF33290F),
    acentoTexto = Color(0xFFFFC94D),
    fondo = Color(0xFF0B111A),
    superficie = Color(0xFF141C28),
    superficieVariante = Color(0xFF1E2836),
    borde = Color(0xFF2A3546),
    titulo = Color(0xFFECEFF4),
    textoSuave = Color(0xFF9AA5B4),
    ok = Color(0xFF81C784),
    fondoOk = Color(0xFF15301D),
    error = Color(0xFFFF8A80),
    fondoError = Color(0xFF3A1A1C),
    info = Color(0xFF90CAF9),
    fondoInfo = Color(0xFF14273D),
    barraNavegacion = Color(0xFF1A2433),
    iconoBarraInactivo = Color(0xFF9AA5B4),
    oscuro = true
)

val LocalPaleta = staticCompositionLocalOf { PaletaClara }

private fun esquema(p: Paleta) = if (p.oscuro) darkColorScheme(
    // primary = acento legible: los TextButton y controles quedan con contraste suficiente sobre la superficie.
    primary = p.acentoTexto, onPrimary = if (p.oscuro) p.sobrePrimario else Color.White,
    primaryContainer = p.primarioSuave, onPrimaryContainer = p.titulo,
    secondary = p.acentoTexto, background = p.fondo, onBackground = p.titulo,
    surface = p.superficie, onSurface = p.titulo,
    surfaceVariant = p.superficieVariante, onSurfaceVariant = p.textoSuave,
    surfaceContainer = p.superficie, surfaceContainerHigh = p.superficieVariante,
    surfaceContainerHighest = p.superficieVariante, outline = p.borde, outlineVariant = p.borde,
    error = p.error, errorContainer = p.fondoError
) else lightColorScheme(
    // primary = acento legible: los TextButton y controles quedan con contraste suficiente sobre la superficie.
    primary = p.acentoTexto, onPrimary = if (p.oscuro) p.sobrePrimario else Color.White,
    primaryContainer = p.primarioSuave, onPrimaryContainer = p.titulo,
    secondary = p.acentoTexto, background = p.fondo, onBackground = p.titulo,
    surface = p.superficie, onSurface = p.titulo,
    surfaceVariant = p.superficieVariante, onSurfaceVariant = p.textoSuave,
    surfaceContainer = p.superficie, surfaceContainerHigh = p.superficieVariante,
    surfaceContainerHighest = p.superficieVariante, outline = p.borde, outlineVariant = p.borde,
    error = p.error, errorContainer = p.fondoError
)

/** Tema de la app. El movimiento (resortes Expressive) vive en `ui.common.Movimiento`. */
@Composable
fun EasyLunchTheme(oscuro: Boolean = false, content: @Composable () -> Unit) {
    val paleta = if (oscuro) PaletaOscura else PaletaClara
    CompositionLocalProvider(LocalPaleta provides paleta) {
        MaterialTheme(colorScheme = esquema(paleta), typography = Typography, content = content)
    }
}

/** Preferencia de tema guardada en el teléfono; se expone como StateFlow (la UI solo la observa). */
object PreferenciaTema {
    private const val PREFS = "easylunch_prefs"
    private const val CLAVE = "tema_oscuro"
    private val _oscuro = MutableStateFlow(false)
    val oscuro: StateFlow<Boolean> = _oscuro.asStateFlow()
    private var context: Context? = null

    fun init(c: Context) {
        context = c.applicationContext
        _oscuro.value = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(CLAVE, false)
    }

    fun cambiar(oscuro: Boolean) {
        _oscuro.value = oscuro
        context?.getSharedPreferences(PREFS, Context.MODE_PRIVATE)?.edit()?.putBoolean(CLAVE, oscuro)?.apply()
    }
}
