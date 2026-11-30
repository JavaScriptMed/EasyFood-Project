package com.example.easylunch.ui.auth

import android.util.Patterns
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easylunch.R
import com.example.easylunch.ui.common.*
import com.example.easylunch.ui.theme.PaletaOscura
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Marco de las pantallas de acceso: fondo azul noche con patrón de verduras y resplandor ámbar,
 * logo que entra con un rebote y tarjeta que sube 100 ms después (entrada escalonada).
 * El contenido se desplaza y sube con el teclado (imePadding + verticalScroll).
 */
@Composable
private fun MarcoAuth(
    titulo: String,
    subtitulo: String,
    modifierTarjeta: Modifier = Modifier,
    pie: (@Composable ColumnScope.() -> Unit)? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    // Coreografía de entrada.
    val escalaLogo = remember { Animatable(0.85f) }
    val alfaLogo = remember { Animatable(0f) }
    val tarjetaVisible = remember { MutableTransitionState(false) }
    LaunchedEffect(Unit) {
        launch { alfaLogo.animateTo(1f, Movimiento.efecto()) }
        launch { escalaLogo.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 380f)) }
        delay(100)
        tarjetaVisible.targetState = true
    }

    Box(Modifier.fillMaxSize()) {
        FondoAuth()
        Column(
            Modifier.fillMaxSize().systemBarsPadding().imePadding().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo sin recuadro: círculo crema con anillo ámbar.
            Box(
                Modifier.size(104.dp)
                    .graphicsLayer { scaleX = escalaLogo.value; scaleY = escalaLogo.value; alpha = alfaLogo.value }
                    .border(BorderStroke(3.dp, PaletaOscura.primario.copy(alpha = 0.55f)), CircleShape)
                    .padding(6.dp)
                    .clip(CircleShape)
                    .background(MostazaClaroFijo),
                contentAlignment = Alignment.Center
            ) {
                Image(painterResource(R.drawable.logo_easylunch_transparente), contentDescription = "EasyLunch",
                    modifier = Modifier.fillMaxWidth(0.78f))
            }
            Spacer(Modifier.height(20.dp))
            AnimatedVisibility(
                visibleState = tarjetaVisible,
                enter = slideInVertically(Movimiento.espacialLento()) { it / 5 } + fadeIn(Movimiento.efecto())
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Card(
                        modifier = modifierTarjeta.fillMaxWidth().widthIn(max = 480.dp),
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = Superficie, contentColor = TextoTitulo),
                        elevation = CardDefaults.cardElevation(12.dp)
                    ) {
                        Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(titulo, style = MaterialTheme.typography.headlineSmall, color = TextoTitulo, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(4.dp))
                            Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = TextoSuave, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(20.dp))
                            contenido()
                        }
                    }
                    if (pie != null) {
                        Spacer(Modifier.height(16.dp))
                        pie()
                    }
                }
            }
        }
    }
}

/** Crema del logo: igual en tema claro y oscuro (el logo tiene trazos negros). */
private val MostazaClaroFijo = Color(0xFFFFF5D6)

@Composable
fun CampoTexto(
    valor: String, onCambio: (String) -> Unit, etiqueta: String,
    modifier: Modifier = Modifier, error: String? = null, contrasena: Boolean = false,
    teclado: KeyboardType = KeyboardType.Text, lineas: Int = 1,
    icono: ImageVector? = null,
    tipoAutocompletado: ContentType? = null,
    accionIme: ImeAction = ImeAction.Default,
    alAccionIme: (() -> Unit)? = null
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    OutlinedTextField(
        value = valor, onValueChange = onCambio, label = { Text(etiqueta) },
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp)
            // Autocompletado nativo de Android (gestor de contraseñas).
            .then(if (tipoAutocompletado != null) Modifier.semantics { contentType = tipoAutocompletado } else Modifier),
        singleLine = lineas == 1, minLines = lineas,
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        leadingIcon = icono?.let { { Icon(it, contentDescription = null) } },
        trailingIcon = if (!contrasena) null else {
            {
                IconButton(onClick = { visible = !visible }) {
                    Crossfade(visible, animationSpec = Movimiento.efecto(), label = "ojo") { v ->
                        Icon(
                            if (v) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (v) "Ocultar contraseña" else "Mostrar contraseña"
                        )
                    }
                }
            }
        },
        visualTransformation = if (contrasena && !visible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (contrasena) KeyboardType.Password else teclado,
            // Sin autocorrector ni mayúscula inicial en correos: el teclado cambiaba "ana@…" por "Ana@…".
            capitalization = if (teclado == KeyboardType.Email || contrasena) KeyboardCapitalization.None else KeyboardCapitalization.Sentences,
            autoCorrectEnabled = teclado != KeyboardType.Email && !contrasena,
            imeAction = accionIme
        ),
        keyboardActions = KeyboardActions(onAny = { alAccionIme?.invoke() }),
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun LoginScreen(vm: SesionViewModel, onRegistro: () -> Unit, onOlvide: () -> Unit) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val err = vm.error
    val foco = LocalFocusManager.current
    val haptica = LocalHapticFeedback.current
    val valido = remember(email, password) { Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() && password.isNotEmpty() }
    val entrar = { if (valido && !vm.enviando) { foco.clearFocus(); vm.iniciarSesion(email, password) } }

    // Sacudida elástica + vibración cuando el servidor rechaza las credenciales.
    val sacudida = remember { Animatable(0f) }
    LaunchedEffect(err) {
        if (err != null && err.campos.isEmpty()) {
            haptica.performHapticFeedback(HapticFeedbackType.LongPress)
            sacudida.snapTo(0f)
            sacudida.animateTo(0f, initialVelocity = 2400f, animationSpec = spring(dampingRatio = 0.3f, stiffness = 900f))
        }
    }
    // Mensaje del servidor bajo la contraseña cuando son credenciales incorrectas.
    val errorCredenciales = err?.takeIf { it.http == 401 || it.http == 422 && it.campos.isEmpty() }?.mensaje

    MarcoAuth(
        "¡Bienvenido a EasyLunch!", "Tu comida favorita directo a tu puerta",
        modifierTarjeta = Modifier.graphicsLayer { translationX = sacudida.value }
    ) {
        vm.avisoLogin?.let { AvisoInfo(it); Spacer(Modifier.height(8.dp)) }
        CampoTexto(
            email, { email = it; vm.limpiarError() }, "Correo electrónico", teclado = KeyboardType.Email,
            error = err?.campo("email"), icono = Icons.Rounded.Email,
            tipoAutocompletado = ContentType.Username + ContentType.EmailAddress,
            accionIme = ImeAction.Next, alAccionIme = { foco.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) }
        )
        CampoTexto(
            password, { password = it; vm.limpiarError() }, "Contraseña", contrasena = true,
            error = err?.campo("password") ?: errorCredenciales, icono = Icons.Rounded.Lock,
            tipoAutocompletado = ContentType.Password,
            accionIme = ImeAction.Done, alAccionIme = entrar
        )
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            TextButton(onClick = { vm.limpiarError(); onOlvide() }, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Olvidé mi contraseña", style = MaterialTheme.typography.labelLarge, color = TextoSuave)
            }
        }
        AvisoError(err?.mensaje?.takeIf { errorCredenciales == null && err.campos.isEmpty() })
        Spacer(Modifier.height(8.dp))
        BotonEntrar(valido, vm.enviando, entrar)
        Spacer(Modifier.height(12.dp))
        TextButton(onClick = { vm.limpiarError(); onRegistro() }, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(buildAnnotatedString {
                withStyle(SpanStyle(color = TextoSuave)) { append("¿No tienes cuenta? ") }
                withStyle(SpanStyle(color = AcentoTexto, fontWeight = FontWeight.Bold)) { append("Regístrate aquí") }
            }, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/**
 * "Iniciar sesión": pasa de gris apagado a ámbar cuando el correo y la contraseña son válidos,
 * y al enviar se contrae en una píldora con indicador de carga.
 */
@Composable
private fun BotonEntrar(valido: Boolean, cargando: Boolean, onClick: () -> Unit) {
    val fondo by animateColorAsState(if (valido) Mostaza else SuperficieVariante, Movimiento.efecto(), label = "fondo")
    val texto by animateColorAsState(if (valido) SobreMostaza else TextoSuave, Movimiento.efecto(), label = "texto")
    val ancho by animateFloatAsState(if (cargando) 0f else 1f, Movimiento.espacial(), label = "ancho")
    val interaccion = remember { MutableInteractionSource() }
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val anchoMin = 56.dp
        Surface(
            onClick = onClick,
            enabled = valido && !cargando,
            interactionSource = interaccion,
            shape = RoundedCornerShape(28.dp),
            color = fondo, contentColor = texto,
            shadowElevation = if (valido) 4.dp else 0.dp,
            modifier = Modifier.height(56.dp).width(anchoMin + (maxWidth - anchoMin) * ancho).hundimiento(interaccion)
        ) {
            Box(contentAlignment = Alignment.Center) {
                AnimatedContent(cargando, transitionSpec = { fadeIn(Movimiento.efecto()) togetherWith fadeOut(Movimiento.efectoRapido()) }, label = "entrar") { c ->
                    if (c) CircularProgressIndicator(Modifier.size(24.dp), color = SobreMostaza, strokeWidth = 2.5.dp)
                    else Text("Iniciar sesión", style = MaterialTheme.typography.titleSmall, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun RegistroScreen(vm: SesionViewModel, onLogin: () -> Unit) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var apellido by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val err = vm.error
    val passCorta = password.isNotEmpty() && password.length < 8
    MarcoAuth("Crea tu cuenta", "Regístrate como cliente para pedir tu comida de la semana") {
        CampoTexto(nombre, { nombre = it }, "Nombre", error = err?.campo("first_name"))
        CampoTexto(apellido, { apellido = it }, "Apellido", error = err?.campo("last_name"))
        CampoTexto(email, { email = it }, "Correo electrónico", teclado = KeyboardType.Email, error = err?.campo("email"))
        CampoTexto(telefono, { telefono = it }, "Teléfono (opcional)", teclado = KeyboardType.Phone, error = err?.campo("phone"))
        CampoTexto(password, { password = it }, "Contraseña (mínimo 8 caracteres)", contrasena = true,
            error = if (passCorta) "Usa al menos 8 caracteres." else err?.campo("password"))
        AvisoError(err?.mensaje?.takeIf { err.campos.isEmpty() })
        Spacer(Modifier.height(12.dp))
        BotonPrincipal("Registrarme", { vm.registrar(nombre, apellido, email, telefono, password) },
            habilitado = nombre.isNotBlank() && apellido.isNotBlank() && email.isNotBlank() && password.length >= 8,
            cargando = vm.enviando)
        TextButton(onClick = { vm.limpiarError(); onLogin() }) { Text("Ya tengo cuenta: iniciar sesión", color = TextoTitulo) }
    }
}

/** Sin envío de correos: la contraseña la restablece RR. HH. o el administrador. */
@Composable
fun OlvideScreen(vm: SesionViewModel, onLogin: () -> Unit) {
    MarcoAuth("Restablecer contraseña", "¿Olvidaste tu contraseña?") {
        AvisoInfo("Pide a RR. HH. o al administrador que te asignen una contraseña nueva. Después entra con tu correo y esa contraseña.")
        Spacer(Modifier.height(12.dp))
        BotonPrincipal("Volver a iniciar sesión", { vm.limpiarError(); onLogin() })
    }
}
