package com.example.easylunch.ui.empleado

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.easylunch.data.model.*
import com.example.easylunch.ui.auth.SesionViewModel
import com.example.easylunch.ui.cliente.DialogoCalificarEntrega
import com.example.easylunch.ui.cliente.DialogoCalificarPlatillo
import com.example.easylunch.ui.common.*
import com.example.easylunch.ui.shared.BarraInferior
import com.example.easylunch.ui.shared.PerfilScreen
import com.example.easylunch.ui.shared.Pestana
import java.time.LocalTime

private val PESTANAS = listOf(
    Pestana("comida", "Mi comida", Icons.Default.Restaurant),
    Pestana("historial", "Historial", Icons.Default.History),
    Pestana("calificar", "Calificar", Icons.Default.StarRate),
    Pestana("perfil", "Perfil", Icons.Default.Person)
)

private val TIEMPOS = listOf("desayuno", "comida", "cena")

@Composable
fun EmpleadoHome(sesion: SesionViewModel) {
    val vm: EmpleadoViewModel = viewModel()
    var pestana by rememberSaveable { mutableStateOf("comida") }
    Scaffold(containerColor = FondoApp, bottomBar = { BarraInferior(PESTANAS, pestana) { pestana = it } }) { padding ->
        Box(Modifier.padding(bottom = padding.calculateBottomPadding())) {
            Crossfade(pestana, animationSpec = Movimiento.efecto(), label = "pestanas") { p ->
                when (p) {
                    "comida" -> MiComidaScreen(vm, sesion.configuracion?.hora_corte)
                    "historial" -> HistorialScreen(vm)
                    "calificar" -> PorCalificarScreen(vm)
                    else -> PerfilScreen(sesion)
                }
            }
        }
    }
}

/** Momento del corte: `hora_corte` del día calendario anterior a la entrega (hora de Guadalajara). */
private fun corteDe(m: EmpleadoMenuDto, horaCorteConfig: String?): java.time.Instant? {
    val fecha = Formato.fecha(m.fecha) ?: return null
    val hora = (m.hora_corte ?: horaCorteConfig)?.let { runCatching { LocalTime.parse(it) }.getOrNull() } ?: return null
    return fecha.minusDays(1).atTime(hora).atZone(ZONA_GDL).toInstant()
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun MiComidaScreen(vm: EmpleadoViewModel, horaCorteConfig: String?) {
    LaunchedEffect(Unit) { if (vm.menu !is Carga.Listo) vm.cargarMenu() }
    var vista by rememberVistaPlatillos()
    var abierta by remember { mutableStateOf<OpcionMenuDto?>(null) }
    val estadoLista = rememberLazyListState()
    BackHandler(enabled = abierta != null) { abierta = null }
    // Dirección del cambio de día: el contenido entra desde ese lado.
    var haciaAdelante by remember { mutableStateOf(true) }

    Column(Modifier.fillMaxSize().background(FondoApp)) {
        AnimatedVisibility(abierta == null,
            enter = fadeIn(Movimiento.efecto()) + expandVertically(Movimiento.espacial()),
            exit = fadeOut(Movimiento.efectoRapido()) + shrinkVertically(Movimiento.espacial())) {
            Column {
                BarraSuperior("Mi comida", acciones = {
                    TextButton(onClick = { vm.cargarMenu(null, vm.tiempo) }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Próximo abierto", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                    IconButton(onClick = { vm.cargarMenu() }) { Icon(Icons.Default.Refresh, "Actualizar menú") }
                })
                SelectorFecha(vm, onCambio = { haciaAdelante = it })
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    TIEMPOS.forEach { t ->
                        FilterChip(
                            selected = vm.tiempo == t, onClick = { vm.cargarMenu(vm.fecha, t) },
                            label = { TextoPesoAnimado(Formato.tiempoComida(t), vm.tiempo == t) },
                            modifier = Modifier.heightIn(min = 48.dp),
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MostazaClaro, selectedLabelColor = TextoTitulo)
                        )
                    }
                }
            }
        }
        CargaView(vm.menu, onReintentar = { vm.cargarMenu() }) { m ->
            val alElegir: (OpcionMenuDto) -> Unit = { o -> vm.elegir(m, o.platillo.id) }
            SharedTransitionLayout {
                AnimatedContent(
                    targetState = abierta,
                    transitionSpec = { fadeIn(Movimiento.efecto()) togetherWith fadeOut(Movimiento.efecto()) },
                    label = "detalle-opcion"
                ) { sel ->
                    val escena = EscenaCompartida(this@SharedTransitionLayout, this@AnimatedContent)
                    if (sel == null) {
                        // Al cambiar de día o tiempo de comida, el contenido se desliza en esa dirección.
                        AnimatedContent(
                            targetState = m,
                            contentKey = { it.fecha + it.tiempo_comida },
                            transitionSpec = {
                                val d = if (haciaAdelante) 1 else -1
                                (slideInHorizontally(Movimiento.espacial()) { w -> w * d / 4 } + fadeIn(Movimiento.efecto())) togetherWith
                                    (slideOutHorizontally(Movimiento.espacial()) { w -> -w * d / 4 } + fadeOut(Movimiento.efectoRapido()))
                            },
                            label = "dia"
                        ) { menu ->
                            ListaOpciones(menu, vm, horaCorteConfig, vista, { vista = it }, estadoLista, escena,
                                onAbrir = { abierta = it }, onElegir = alElegir)
                        }
                    } else {
                        DetalleOpcion(sel, m, vm.guardando, escena, onCerrar = { abierta = null }, onElegir = alElegir)
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectorFecha(vm: EmpleadoViewModel, onCambio: (Boolean) -> Unit) {
    val f = Formato.fecha(vm.fecha)
    val titulo = remember(vm.fecha) { vm.fecha?.let { Formato.diaLargo(it).replaceFirstChar { c -> c.uppercase() } } ?: "Próximo día disponible" }
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { f?.let { onCambio(false); vm.cargarMenu(it.minusDays(1).toString()) } }, enabled = f != null) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Día anterior")
        }
        AnimatedContent(titulo, modifier = Modifier.weight(1f), transitionSpec = {
            fadeIn(Movimiento.efecto()) togetherWith fadeOut(Movimiento.efectoRapido())
        }, label = "fecha") { t ->
            Text(t, style = MaterialTheme.typography.titleSmall, color = TextoTitulo, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        }
        IconButton(onClick = { f?.let { onCambio(true); vm.cargarMenu(it.plusDays(1).toString()) } }, enabled = f != null) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Día siguiente")
        }
    }
}

@Composable
private fun ListaOpciones(
    m: EmpleadoMenuDto,
    vm: EmpleadoViewModel,
    horaCorteConfig: String?,
    vista: VistaPlatillos,
    onVista: (VistaPlatillos) -> Unit,
    estadoLista: LazyListState,
    escena: EscenaCompartida,
    onAbrir: (OpcionMenuDto) -> Unit,
    onElegir: (OpcionMenuDto) -> Unit
) {
    // El estado abierto/cerrado viene SOLO del servidor (`cerrado`, `motivo_cerrado`).
    val cerrado = m.cerrado == true
    val opciones = m.opciones.orEmpty()
    LazyColumn(
        state = estadoLista,
        contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = EspacioInferiorLista),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "resumen") { ResumenDia(m, cerrado, horaCorteConfig) { vm.cargarMenu(silencioso = true) } }
        item(key = "eleccion") { TarjetaEleccion(m, cerrado, vm) }
        if (opciones.isEmpty() && m.motivo_cerrado != "empresa_cerrada") item(key = "sin-opciones") {
            AvisoInfo("No hay platillos publicados de ${Formato.tiempoComida(m.tiempo_comida).lowercase()} para este día.")
        }
        if (opciones.isNotEmpty()) item(key = "selector") { SelectorVista(vista, onVista, Modifier.fillMaxWidth()) }
        when (vista) {
            // Carrusel de tarjetas anchas en lugar de 2 columnas apretadas.
            VistaPlatillos.CUADRICULA -> if (opciones.isNotEmpty()) item(key = "carrusel") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(end = 16.dp)) {
                    items(opciones, key = { it.platillo.id }) { o ->
                        TarjetaCarrusel(o, m, cerrado, vm.guardando, escena, onAbrir, onElegir)
                    }
                }
            }
            else -> items(opciones, key = { it.platillo.id }) { o ->
                val desplazamiento = remember(o.platillo.id) {
                    derivedStateOf { estadoLista.layoutInfo.visibleItemsInfo.firstOrNull { it.key == o.platillo.id }?.offset ?: 0 }
                }
                TarjetaOpcion(o, m, vista, cerrado, vm.guardando, escena, { -desplazamiento.value * 0.06f }, onAbrir, onElegir,
                    Modifier.animateItem(fadeInSpec = Movimiento.efecto(), placementSpec = Movimiento.espacial(), fadeOutSpec = Movimiento.efectoRapido()))
            }
        }
    }
}

/**
 * Franja compacta: "Tú pagas $52.00 · cierra en 20:05:04". Al tocarla se despliega
 * la empresa, la hora de entrega, el precio y lo que cubre la empresa.
 */
@Composable
private fun ResumenDia(m: EmpleadoMenuDto, cerrado: Boolean, horaCorteConfig: String?, alVencer: () -> Unit) {
    var abierto by rememberSaveable { mutableStateOf(false) }
    val giro by animateFloatAsState(if (abierto) 180f else 0f, Movimiento.espacial(), label = "chevron")
    val corte = remember(m.fecha, m.hora_corte, horaCorteConfig) { corteDe(m, horaCorteConfig)?.takeIf { it.isAfter(java.time.Instant.now()) } }
    Tarjeta(onClick = { abierto = !abierto }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Tú pagas", style = MaterialTheme.typography.bodySmall, color = TextoSuave)
                Odometro(Formato.dinero(m.empleado_paga), MaterialTheme.typography.titleLarge, TextoTitulo)
            }
            Column(horizontalAlignment = Alignment.End) {
                when {
                    m.motivo_cerrado == "empresa_cerrada" -> Etiqueta("Sin servicio", SuperficieVariante, TextoSuave)
                    cerrado -> Etiqueta("Corte cerrado", SuperficieVariante, TextoSuave)
                    else -> {
                        Etiqueta("Abierto", FondoOk, VerdeOk)
                        corte?.let { CuentaRegresiva(it, "Cierra en", alVencer = alVencer, color = AcentoTexto) }
                    }
                }
            }
            Icon(Icons.Default.ExpandMore, contentDescription = if (abierto) "Ocultar detalle" else "Ver detalle",
                tint = TextoSuave, modifier = Modifier.padding(start = 4.dp).rotate(giro))
        }
        AnimatedVisibility(abierto,
            enter = expandVertically(Movimiento.espacial()) + fadeIn(Movimiento.efecto()),
            exit = shrinkVertically(Movimiento.espacial()) + fadeOut(Movimiento.efectoRapido())) {
            Column(Modifier.padding(top = 8.dp)) {
                m.empleado?.empresa_nombre?.let { Text(Formato.nombre(it), style = MaterialTheme.typography.titleSmall, color = TextoTitulo) }
                m.hora_entrega?.let { FilaDato("Hora de entrega", it) }
                FilaDato("Precio", Formato.dinero(m.precio))
                FilaDato("Tu empresa cubre", Formato.dinero(m.empresa_cubre))
                corte?.let {
                    val z = it.atZone(ZONA_GDL)
                    FilaDato("Corte", "${Formato.diaLargo(z.toLocalDate())} a las ${"%02d:%02d".format(z.hour, z.minute)}")
                }
                when {
                    m.motivo_cerrado == "empresa_cerrada" -> AvisoInfo("Tu empresa no tiene servicio este día.")
                    cerrado -> AvisoInfo("Ya pasó el corte de este día: la elección no se puede cambiar.")
                }
            }
        }
    }
}

@Composable
private fun TarjetaEleccion(m: EmpleadoMenuDto, cerrado: Boolean, vm: EmpleadoViewModel) {
    val e = m.eleccion
    Tarjeta(borde = if (e != null) BorderStroke(1.5.dp, Mostaza.copy(alpha = 0.7f)) else null) {
        Text("Tu elección", color = TextoSuave, style = MaterialTheme.typography.bodySmall)
        AnimatedContent(
            e?.platillo_nombre,
            transitionSpec = {
                (slideInVertically(Movimiento.espacial()) { it / 2 } + fadeIn(Movimiento.efecto())) togetherWith
                    (slideOutVertically(Movimiento.espacial()) { -it / 2 } + fadeOut(Movimiento.efectoRapido())) using SizeTransform(clip = false)
            },
            label = "eleccion"
        ) { nombre ->
            if (nombre == null) Text("Aún no eliges ${Formato.tiempoComida(m.tiempo_comida).lowercase()} para este día.",
                color = TextoTitulo, style = MaterialTheme.typography.bodyLarge)
            else Text(Formato.nombre(nombre), style = MaterialTheme.typography.titleMedium, color = TextoTitulo)
        }
        if (e != null) {
            if (e.origen == "por_defecto") Etiqueta("Asignada por defecto")
            if (!cerrado) TextButton(onClick = { vm.quitar(m) }, enabled = !vm.guardando, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Quitar mi elección", color = RojoError)
            }
        }
        AvisoOk(vm.okAccion)
        AvisoError(vm.errorAccion)
    }
}

/** Botón que se transforma: "Elegir" → "✓ Elegido" (se ensancha con resorte y cambia de color sin rebote). */
@Composable
private fun BotonElegir(
    elegido: Boolean, hayEleccion: Boolean, habilitado: Boolean, nombre: String,
    onElegir: () -> Unit, modifier: Modifier = Modifier
) {
    val haptica = LocalHapticFeedback.current
    val interaccion = remember { MutableInteractionSource() }
    val fondo by androidx.compose.animation.animateColorAsState(if (elegido) FondoOk else Mostaza, Movimiento.efecto(), label = "fondo")
    val texto by androidx.compose.animation.animateColorAsState(if (elegido) VerdeOk else SobreMostaza, Movimiento.efecto(), label = "texto")
    Surface(
        onClick = { haptica.performHapticFeedback(HapticFeedbackType.TextHandleMove); onElegir() },
        enabled = habilitado && !elegido,
        interactionSource = interaccion,
        shape = CircleShape, color = if (habilitado || elegido) fondo else SuperficieVariante,
        contentColor = if (habilitado || elegido) texto else TextoSuave,
        modifier = modifier.heightIn(min = 48.dp).animateContentSize(Movimiento.espacial()).hundimiento(interaccion)
    ) {
        AnimatedContent(elegido, transitionSpec = { fadeIn(Movimiento.efecto()) togetherWith fadeOut(Movimiento.efectoRapido()) }, label = "elegir") { e ->
            Row(Modifier.padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                if (e) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Elegido", style = MaterialTheme.typography.labelLarge)
                } else {
                    Text(if (hayEleccion) "Cambiar por $nombre".takeIf { nombre.length <= 14 } ?: "Cambiar" else "Elegir",
                        style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun EstadoOpcion(o: OpcionMenuDto, elegido: Boolean) {
    when {
        elegido -> Etiqueta("Tu elección", FondoOk, VerdeOk)
        o.agotado == true -> Etiqueta("Agotado", FondoError, RojoError)
        o.porciones_restantes != null -> Etiqueta("Quedan ${o.porciones_restantes}")
    }
}

private fun detallesDe(o: OpcionMenuDto): String = listOfNotNull(
    o.platillo.calorias?.let { "$it kcal" },
    o.platillo.alergenos?.takeIf { it.isNotEmpty() }?.let { "Alérgenos: ${it.joinToString { a -> a.lowercase() }}" }
).joinToString(" · ")

@Composable
private fun TarjetaOpcion(
    o: OpcionMenuDto, m: EmpleadoMenuDto, vista: VistaPlatillos, cerrado: Boolean, guardando: Boolean,
    escena: EscenaCompartida, parallax: () -> Float,
    onAbrir: (OpcionMenuDto) -> Unit, onElegir: (OpcionMenuDto) -> Unit,
    modifier: Modifier = Modifier
) {
    val elegido = m.eleccion?.platillo_id == o.platillo.id
    val agotado = o.agotado == true
    val nombre = remember(o.platillo.nombre) { Formato.nombre(o.platillo.nombre) }
    val detalles = remember(o) { detallesDe(o) }
    val clave = "op-${o.platillo.id}"
    Tarjeta(
        modifier = modifier,
        onClick = { onAbrir(o) },
        borde = if (elegido) BorderStroke(1.5.dp, VerdeOk.copy(alpha = 0.6f)) else null
    ) {
        when (vista) {
            VistaPlatillos.GRANDE -> {
                with(escena) {
                    FotoPlatillo(o.platillo.foto_url, Modifier.fillMaxWidth().aspectRatio(16f / 10f).fotoCompartida(clave), redondeo = 14,
                        descripcion = nombre, parallax = parallax)
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    with(escena) {
                        Text(nombre, style = MaterialTheme.typography.titleMedium, color = TextoTitulo, modifier = Modifier.weight(1f).tituloCompartido(clave))
                    }
                    EstadoOpcion(o, elegido)
                }
                o.platillo.comedor_nombre?.let { Text(Formato.nombre(it), color = TextoSuave, style = MaterialTheme.typography.bodySmall) }
                o.platillo.descripcion?.let { Text(Formato.nombre(it), color = TextoTitulo, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis) }
                if (detalles.isNotEmpty()) Text(detalles, color = TextoSuave, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(10.dp))
                BotonElegir(elegido, m.eleccion != null, !cerrado && !agotado && !guardando, nombre, { onElegir(o) }, Modifier.fillMaxWidth())
            }
            else -> Row {
                with(escena) { FotoPlatillo(o.platillo.foto_url, Modifier.size(88.dp).fotoCompartida(clave), descripcion = nombre) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    with(escena) {
                        Text(nombre, style = MaterialTheme.typography.titleSmall, color = TextoTitulo, maxLines = 2, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.tituloCompartido(clave))
                    }
                    o.platillo.comedor_nombre?.let { Text(Formato.nombre(it), color = TextoSuave, style = MaterialTheme.typography.bodySmall) }
                    if (detalles.isNotEmpty()) Text(detalles, color = TextoSuave, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) { EstadoOpcion(o, elegido) }
                        BotonElegir(elegido, m.eleccion != null, !cerrado && !agotado && !guardando, "", { onElegir(o) })
                    }
                }
            }
        }
        if (!elegido && cerrado) Text("Cerrado: ya no se puede elegir.", color = TextoSuave, style = MaterialTheme.typography.bodySmall)
        else if (!elegido && agotado) Text("Ya no quedan porciones.", color = TextoSuave, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun TarjetaCarrusel(
    o: OpcionMenuDto, m: EmpleadoMenuDto, cerrado: Boolean, guardando: Boolean, escena: EscenaCompartida,
    onAbrir: (OpcionMenuDto) -> Unit, onElegir: (OpcionMenuDto) -> Unit
) {
    val elegido = m.eleccion?.platillo_id == o.platillo.id
    val nombre = remember(o.platillo.nombre) { Formato.nombre(o.platillo.nombre) }
    val clave = "op-${o.platillo.id}"
    Column(
        Modifier.width(170.dp).clip(RoundedCornerShape(16.dp)).background(Superficie)
            .clickable(role = Role.Button, onClickLabel = "Ver $nombre") { onAbrir(o) }.padding(10.dp)
    ) {
        with(escena) { FotoPlatillo(o.platillo.foto_url, Modifier.fillMaxWidth().aspectRatio(1f).fotoCompartida(clave), redondeo = 12, descripcion = nombre) }
        Spacer(Modifier.height(8.dp))
        with(escena) {
            Text(nombre, style = MaterialTheme.typography.titleSmall, color = TextoTitulo, maxLines = 2, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.tituloCompartido(clave))
        }
        Spacer(Modifier.height(4.dp))
        EstadoOpcion(o, elegido)
        Spacer(Modifier.height(8.dp))
        BotonElegir(elegido, m.eleccion != null, !cerrado && o.agotado != true && !guardando, "", { onElegir(o) }, Modifier.fillMaxWidth())
    }
}

/** Detalle del platillo: la foto y el nombre llegan desde la tarjeta; la foto se inclina con el teléfono. */
@Composable
private fun DetalleOpcion(
    o: OpcionMenuDto, m: EmpleadoMenuDto, guardando: Boolean, escena: EscenaCompartida,
    onCerrar: () -> Unit, onElegir: (OpcionMenuDto) -> Unit
) {
    val elegido = m.eleccion?.platillo_id == o.platillo.id
    val cerrado = m.cerrado == true
    val nombre = remember(o.platillo.nombre) { Formato.nombre(o.platillo.nombre) }
    val clave = "op-${o.platillo.id}"
    val dia = remember(m.fecha) { Formato.diaLargo(m.fecha) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = EspacioInferiorLista)
    ) {
        IconButton(onClick = onCerrar, modifier = Modifier.background(Superficie, CircleShape)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar a las opciones", tint = TextoTitulo)
        }
        Spacer(Modifier.height(8.dp))
        with(escena) {
            FotoPlatillo(o.platillo.foto_url, Modifier.fillMaxWidth().aspectRatio(4f / 3f).fotoCompartida(clave).inclinacion3D(),
                redondeo = 24, descripcion = "Foto de $nombre")
        }
        Spacer(Modifier.height(16.dp))
        Text("${Formato.tiempoComida(m.tiempo_comida)} · $dia", color = TextoSuave, style = MaterialTheme.typography.bodyMedium)
        with(escena) {
            Text(nombre, style = MaterialTheme.typography.headlineSmall, color = TextoTitulo, modifier = Modifier.tituloCompartido(clave))
        }
        o.platillo.comedor_nombre?.let { Text(Formato.nombre(it), color = TextoSuave, style = MaterialTheme.typography.bodyMedium) }
        Spacer(Modifier.height(8.dp))
        EstadoOpcion(o, elegido)
        o.platillo.descripcion?.let {
            Spacer(Modifier.height(12.dp))
            Text(Formato.nombre(it), style = MaterialTheme.typography.bodyLarge, color = TextoTitulo)
        }
        Spacer(Modifier.height(12.dp))
        o.platillo.calorias?.let { FilaDato("Calorías", "$it kcal") }
        o.platillo.alergenos?.takeIf { it.isNotEmpty() }?.let { FilaDato("Alérgenos", it.joinToString { a -> Formato.nombre(a) }) }
        o.platillo.etiquetas?.takeIf { it.isNotEmpty() }?.let { FilaDato("Etiquetas", it.joinToString { a -> Formato.nombre(a) }) }
        o.porciones_restantes?.let { FilaDato("Porciones disponibles", it.toString()) }
        FilaDato("Tú pagas", Formato.dinero(m.empleado_paga), negrita = true)
        Spacer(Modifier.height(20.dp))
        BotonElegir(elegido, m.eleccion != null, !cerrado && o.agotado != true && !guardando, "", { onElegir(o) }, Modifier.fillMaxWidth())
        if (!elegido && cerrado) Text("Cerrado: ya no se puede elegir.", color = TextoSuave, style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
fun HistorialScreen(vm: EmpleadoViewModel) {
    LaunchedEffect(Unit) { vm.cargarHistorial() }
    Column(Modifier.fillMaxSize().background(FondoApp)) {
        BarraSuperior("Historial", acciones = { IconButton(onClick = vm::cargarHistorial) { Icon(Icons.Default.Refresh, "Actualizar historial") } })
        CargaView(vm.historial, onReintentar = vm::cargarHistorial, esVacio = { it.isEmpty() },
            vacio = { PantallaVacia("Sin elecciones todavía", "Aquí verás lo que elegiste cada día.", icono = Icons.Default.History) }) { lista ->
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = EspacioInferiorLista),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(lista, key = { it.id }) { h ->
                    Tarjeta(Modifier.animateItem(fadeInSpec = Movimiento.efecto(), placementSpec = Movimiento.espacial(), fadeOutSpec = Movimiento.efectoRapido())) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${Formato.diaCorto(h.fecha)} · ${Formato.tiempoComida(h.tiempo_comida)}", style = MaterialTheme.typography.titleSmall,
                                color = TextoTitulo, modifier = Modifier.weight(1f))
                            if (h.cerrada == true) Etiqueta("Cerrada", SuperficieVariante, TextoSuave) else Etiqueta("Abierta", FondoOk, VerdeOk)
                        }
                        Text(Formato.nombre(h.platillo_nombre), color = TextoTitulo, style = MaterialTheme.typography.bodyLarge)
                        if (h.origen == "por_defecto") Text("Asignada por defecto (no elegiste a tiempo)", color = TextoSuave, style = MaterialTheme.typography.bodySmall)
                        FilaDato("Precio", Formato.dinero(h.precio))
                        FilaDato("Empresa cubre", Formato.dinero(h.empresa_cubre))
                        FilaDato("Tú pagas", Formato.dinero(h.empleado_paga), negrita = true)
                    }
                }
            }
        }
    }
}

@Composable
fun PorCalificarScreen(vm: EmpleadoViewModel) {
    LaunchedEffect(Unit) { vm.cargarPendientes() }
    var entrega by remember { mutableStateOf<String?>(null) }
    var platillo by remember { mutableStateOf<Pair<String, PendientePlatilloDto>?>(null) }
    Column(Modifier.fillMaxSize().background(FondoApp)) {
        BarraSuperior("Por calificar", acciones = { IconButton(onClick = { vm.cargarPendientes() }) { Icon(Icons.Default.Refresh, "Actualizar") } })
        CargaView(vm.pendientes, onReintentar = { vm.cargarPendientes() }, esVacio = { it.isEmpty() },
            vacio = { PantallaVacia("Nada por calificar", "Aquí aparece lo que recibiste en los últimos 14 días y aún no calificas.", icono = Icons.Default.StarRate) }) { lista ->
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = EspacioInferiorLista),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(lista, key = { it.fecha }) { d ->
                    Tarjeta(Modifier.animateItem(fadeInSpec = Movimiento.efecto(), placementSpec = Movimiento.espacial(), fadeOutSpec = Movimiento.efectoRapido())) {
                        Text(Formato.diaLargo(d.fecha).replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.titleSmall, color = TextoTitulo)
                        Spacer(Modifier.height(6.dp))
                        AnimatedContent(d.recibido_en, label = "recibido") { recibido ->
                            if (recibido == null) Column {
                                BotonPrincipal("Recibido", { vm.confirmarRecibido(d.fecha) { vm.limpiarCalificacion(); if (d.entrega_calificada != true) entrega = d.fecha } },
                                    cargando = vm.confirmandoRecibido == d.fecha, habilitado = vm.confirmandoRecibido == null)
                                AvisoError(vm.errorRecibido?.takeIf { it.first == d.fecha }?.second)
                            } else Text("Recibido a las ${Formato.hora(recibido)} ✓", color = VerdeOk, style = MaterialTheme.typography.labelLarge)
                        }
                        Spacer(Modifier.height(6.dp))
                        if (d.entrega_calificada != true) {
                            OutlinedButton(onClick = { vm.limpiarCalificacion(); entrega = d.fecha }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                                Icon(Icons.Default.DeliveryDining, contentDescription = null); Spacer(Modifier.width(8.dp)); Text("Calificar la entrega")
                            }
                        } else Text("Entrega calificada ✓", color = VerdeOk, style = MaterialTheme.typography.labelLarge)
                        d.platillos.orEmpty().forEach { p ->
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.heightIn(min = 48.dp)) {
                                Text("${Formato.tiempoComida(p.tiempo_comida)}: ${Formato.nombre(p.platillo_nombre)}", modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyMedium, color = TextoTitulo)
                                if (p.calificado == true) Text("✓", color = VerdeOk)
                                else TextButton(onClick = { vm.limpiarCalificacion(); platillo = d.fecha to p }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Calificar") }
                            }
                        }
                    }
                }
            }
        }
    }
    entrega?.let { f ->
        DialogoCalificarEntrega(vm.calificando, vm.resultadoCalificacion, onCerrar = { entrega = null }) { a, b, c, com ->
            vm.calificarEntrega(CalificarEntregaRequest(f, a, b, c, com.ifBlank { null }))
        }
    }
    platillo?.let { (f, p) ->
        DialogoCalificarPlatillo(Formato.nombre(p.platillo_nombre ?: "Platillo"), vm.calificando, vm.resultadoCalificacion, onCerrar = { platillo = null }) { e, com ->
            vm.calificarPlatillo(CalificarPlatilloEmpleadoRequest(f, p.tiempo_comida, e, com.ifBlank { null }))
        }
    }
}
