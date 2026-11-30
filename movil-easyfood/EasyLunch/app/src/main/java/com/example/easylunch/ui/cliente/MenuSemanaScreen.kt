package com.example.easylunch.ui.cliente

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.easylunch.data.model.CeldaMenuDto
import com.example.easylunch.ui.common.*

private val TIEMPOS_MENU = listOf("desayuno", "comida", "cena")

/** Platillo abierto en detalle (fecha + tiempo identifican la celda del menú). */
private data class PlatilloAbierto(val fecha: String, val tiempo: String, val celda: CeldaMenuDto) {
    val clave: String get() = "$fecha-$tiempo"
}

/** Menú de la semana que se va a pedir (desde menu-semanal), con "+" en cada platillo para armar el pedido. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun MenuSemanaScreen(vm: ClienteViewModel, onPedir: () -> Unit) {
    LaunchedEffect(Unit) { vm.cargarSemana() }
    var vista by rememberVistaPlatillos()
    val borrador by vm.borrador.collectAsState()
    var abierto by remember { mutableStateOf<PlatilloAbierto?>(null) }
    val estadoLista = rememberLazyListState()
    BackHandler(enabled = abierto != null) { abierto = null }

    Column(Modifier.fillMaxSize().background(FondoApp)) {
        AnimatedVisibility(abierto == null, enter = fadeIn(Movimiento.efecto()) + expandVertically(Movimiento.espacial()),
            exit = fadeOut(Movimiento.efectoRapido()) + shrinkVertically(Movimiento.espacial())) {
            BarraSuperior("Menú de la semana")
        }
        CargaView(vm.semana, onReintentar = vm::cargarSemana) { semana ->
            val alAgregar: (String, String, CeldaMenuDto) -> Unit = { f, t, c -> vm.agregarPlatillo(f, t, c.platillo_id) }
            val alQuitar: (String, String, CeldaMenuDto) -> Unit = { f, t, c -> vm.quitarPlatillo(f, t, c.platillo_id) }
            SharedTransitionLayout {
                AnimatedContent(
                    targetState = abierto,
                    transitionSpec = { fadeIn(Movimiento.efecto()) togetherWith fadeOut(Movimiento.efecto()) },
                    label = "detalle-platillo"
                ) { sel ->
                    val escena = EscenaCompartida(this@SharedTransitionLayout, this@AnimatedContent)
                    if (sel == null) {
                        Box(Modifier.fillMaxSize()) {
                            ListaMenu(
                                semana, vista, { vista = it }, borrador, vm.promedioMenu, estadoLista, escena,
                                onAbrir = { f, t, c -> abierto = PlatilloAbierto(f, t, c) }, alAgregar = alAgregar, alQuitar = alQuitar
                            )
                            BarraPedido(
                                semana, borrador, onPedir,
                                Modifier.align(Alignment.BottomCenter).padding(horizontal = 16.dp, vertical = 12.dp)
                            )
                        }
                    } else {
                        DetallePlatillo(sel, borrador, escena, onCerrar = { abierto = null }, onPedir = onPedir, alAgregar = alAgregar, alQuitar = alQuitar)
                    }
                }
            }
        }
    }
}

@Composable
private fun ListaMenu(
    semana: SemanaCliente,
    vista: VistaPlatillos,
    onVista: (VistaPlatillos) -> Unit,
    borrador: BorradorPedido,
    promedio: com.example.easylunch.data.model.CalificacionesMenuSemanal?,
    estadoLista: LazyListState,
    escena: EscenaCompartida,
    onAbrir: (String, String, CeldaMenuDto) -> Unit,
    alAgregar: (String, String, CeldaMenuDto) -> Unit,
    alQuitar: (String, String, CeldaMenuDto) -> Unit
) {
    val dias = semana.entrega.dias_de_comida
    val sinMenu = remember(semana) { dias.isNotEmpty() && dias.all { semana.menu[it]?.celdas.isNullOrEmpty() } }
    LazyColumn(
        state = estadoLista,
        // Espacio para la barra "Armar mi pedido" y la barra de navegación flotante.
        contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = EspacioInferiorLista),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "banner") { BannerEntrega(semana.entrega.fecha_entrega, semana.entrega.cierra_en, promedio) }
        if (dias.isEmpty()) item(key = "sin-dias") { AvisoInfo("Todavía no hay días de comida disponibles.") }
        if (sinMenu) item(key = "sin-menu") { AvisoInfo("Aún no se publica el menú de esta semana. Vuelve más tarde para armar tu pedido.") }
        if (dias.isNotEmpty()) item(key = "selector") { SelectorVista(vista, onVista, Modifier.fillMaxWidth()) }
        items(dias, key = { it }) { fecha ->
            DiaMenu(
                fecha, semana.menu[fecha]?.celdas.orEmpty(), vista, borrador, estadoLista, escena,
                onAbrir, alAgregar, alQuitar, Modifier.animateItem()
            )
        }
    }
}

@Composable
private fun DiaMenu(
    fecha: String,
    celdas: Map<String, CeldaMenuDto>,
    vista: VistaPlatillos,
    borrador: BorradorPedido,
    estadoLista: LazyListState,
    escena: EscenaCompartida,
    onAbrir: (String, String, CeldaMenuDto) -> Unit,
    alAgregar: (String, String, CeldaMenuDto) -> Unit,
    alQuitar: (String, String, CeldaMenuDto) -> Unit,
    modifier: Modifier = Modifier
) {
    val titulo = remember(fecha) { Formato.diaCorto(fecha) }
    // Parallax ligado al scroll: posición de este día dentro de la lista (derivedStateOf evita recomponer en cada píxel).
    val desplazamiento = remember(fecha) {
        derivedStateOf { estadoLista.layoutInfo.visibleItemsInfo.firstOrNull { it.key == fecha }?.offset ?: 0 }
    }
    val presentes = TIEMPOS_MENU.mapNotNull { t -> celdas[t]?.let { t to it } }
    Tarjeta(modifier) {
        Text(titulo, style = MaterialTheme.typography.titleMedium, color = TextoTitulo)
        Spacer(Modifier.height(8.dp))
        if (presentes.isEmpty()) {
            Text("Sin platillos publicados este día", color = TextoSuave, style = MaterialTheme.typography.bodyMedium)
            return@Tarjeta
        }
        AnimatedContent(vista, transitionSpec = { fadeIn(Movimiento.efecto()) togetherWith fadeOut(Movimiento.efectoRapido()) using SizeTransform(clip = false) }, label = "vista") { v ->
            when (v) {
                VistaPlatillos.LISTA -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    presentes.forEach { (t, c) ->
                        FilaPlatillo(fecha, t, c, borrador.cantidad(fecha, t, c.platillo_id), escena, onAbrir, alAgregar, alQuitar)
                    }
                }
                // Carrusel de tarjetas anchas: los nombres ya no se parten en 3 columnas estrechas.
                VistaPlatillos.CUADRICULA -> LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(presentes, key = { (t, _) -> "$fecha-$t" }) { (t, c) ->
                        TarjetaCarrusel(fecha, t, c, borrador.cantidad(fecha, t, c.platillo_id), escena, onAbrir, alAgregar, alQuitar)
                    }
                }
                VistaPlatillos.GRANDE -> Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    presentes.forEach { (t, c) ->
                        PlatilloGrande(fecha, t, c, borrador.cantidad(fecha, t, c.platillo_id), escena,
                            parallax = { -desplazamiento.value * 0.06f }, onAbrir, alAgregar, alQuitar)
                    }
                }
            }
        }
    }
}

@Composable
private fun FilaPlatillo(
    fecha: String, t: String, c: CeldaMenuDto, cantidad: Int, escena: EscenaCompartida,
    onAbrir: (String, String, CeldaMenuDto) -> Unit,
    alAgregar: (String, String, CeldaMenuDto) -> Unit,
    alQuitar: (String, String, CeldaMenuDto) -> Unit
) {
    val nombre = remember(c.platillo_nombre) { Formato.nombre(c.platillo_nombre) }
    val precio = remember(c.precio_venta) { Formato.dinero(c.precio_venta) }
    val clave = "$fecha-$t"
    Row(
        Modifier.fillMaxWidth().clip16().clickable(role = Role.Button, onClickLabel = "Ver $nombre") { onAbrir(fecha, t, c) }.padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        with(escena) { FotoPlatillo(c.foto_url, Modifier.size(64.dp).fotoCompartida(clave), descripcion = nombre) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(Formato.tiempoComida(t), color = TextoSuave, style = MaterialTheme.typography.bodySmall)
            with(escena) {
                Text(nombre, color = TextoTitulo, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.tituloCompartido(clave))
            }
            Text(precio, color = AcentoTexto, style = MaterialTheme.typography.labelLarge)
        }
        BotonCantidad(cantidad, nombre, onMas = { alAgregar(fecha, t, c) }, onMenos = { alQuitar(fecha, t, c) })
    }
}

@Composable
private fun TarjetaCarrusel(
    fecha: String, t: String, c: CeldaMenuDto, cantidad: Int, escena: EscenaCompartida,
    onAbrir: (String, String, CeldaMenuDto) -> Unit,
    alAgregar: (String, String, CeldaMenuDto) -> Unit,
    alQuitar: (String, String, CeldaMenuDto) -> Unit
) {
    val nombre = remember(c.platillo_nombre) { Formato.nombre(c.platillo_nombre) }
    val precio = remember(c.precio_venta) { Formato.dinero(c.precio_venta) }
    val clave = "$fecha-$t"
    Column(Modifier.width(160.dp).clip16().clickable(role = Role.Button, onClickLabel = "Ver $nombre") { onAbrir(fecha, t, c) }) {
        Box {
            with(escena) { FotoPlatillo(c.foto_url, Modifier.fillMaxWidth().aspectRatio(1f).fotoCompartida(clave), redondeo = 16, descripcion = nombre) }
            BotonCantidad(cantidad, nombre, onMas = { alAgregar(fecha, t, c) }, onMenos = { alQuitar(fecha, t, c) },
                modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(Formato.tiempoComida(t), color = TextoSuave, style = MaterialTheme.typography.bodySmall)
        with(escena) {
            Text(nombre, color = TextoTitulo, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.tituloCompartido(clave))
        }
        Text(precio, color = AcentoTexto, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun PlatilloGrande(
    fecha: String, t: String, c: CeldaMenuDto, cantidad: Int, escena: EscenaCompartida,
    parallax: () -> Float,
    onAbrir: (String, String, CeldaMenuDto) -> Unit,
    alAgregar: (String, String, CeldaMenuDto) -> Unit,
    alQuitar: (String, String, CeldaMenuDto) -> Unit
) {
    val nombre = remember(c.platillo_nombre) { Formato.nombre(c.platillo_nombre) }
    val precio = remember(c.precio_venta) { Formato.dinero(c.precio_venta) }
    val clave = "$fecha-$t"
    Column(Modifier.fillMaxWidth().clip16().clickable(role = Role.Button, onClickLabel = "Ver $nombre") { onAbrir(fecha, t, c) }) {
        Box {
            with(escena) {
                FotoPlatillo(c.foto_url, Modifier.fillMaxWidth().aspectRatio(16f / 10f).fotoCompartida(clave), redondeo = 16,
                    descripcion = nombre, parallax = parallax)
            }
            Box(Modifier.align(Alignment.TopStart).padding(10.dp)) {
                Etiqueta(Formato.tiempoComida(t), fondo = Superficie.copy(alpha = 0.92f), color = TextoTitulo)
            }
            BotonCantidad(cantidad, nombre, onMas = { alAgregar(fecha, t, c) }, onMenos = { alQuitar(fecha, t, c) },
                modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp))
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            with(escena) {
                Text(nombre, style = MaterialTheme.typography.titleMedium, color = TextoTitulo, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).tituloCompartido(clave))
            }
            Spacer(Modifier.width(8.dp))
            Text(precio, color = AcentoTexto, style = MaterialTheme.typography.titleSmall)
        }
    }
}

/** Detalle del platillo: la foto y el título llegan desde la lista; la foto se inclina con el teléfono. */
@Composable
private fun DetallePlatillo(
    sel: PlatilloAbierto,
    borrador: BorradorPedido,
    escena: EscenaCompartida,
    onCerrar: () -> Unit,
    onPedir: () -> Unit,
    alAgregar: (String, String, CeldaMenuDto) -> Unit,
    alQuitar: (String, String, CeldaMenuDto) -> Unit
) {
    val c = sel.celda
    val nombre = remember(c.platillo_nombre) { Formato.nombre(c.platillo_nombre) }
    val precio = remember(c.precio_venta) { Formato.dinero(c.precio_venta) }
    val dia = remember(sel.fecha) { Formato.diaLargo(sel.fecha) }
    val cantidad = borrador.cantidad(sel.fecha, sel.tiempo, c.platillo_id)
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = EspacioInferiorLista)
    ) {
        IconButton(onClick = onCerrar, modifier = Modifier.background(Superficie, CircleShape)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar al menú", tint = TextoTitulo)
        }
        Spacer(Modifier.height(8.dp))
        with(escena) {
            FotoPlatillo(
                c.foto_url,
                Modifier.fillMaxWidth().aspectRatio(4f / 3f).fotoCompartida(sel.clave).inclinacion3D(),
                redondeo = 24, descripcion = "Foto de $nombre"
            )
        }
        Spacer(Modifier.height(16.dp))
        Text("${Formato.tiempoComida(sel.tiempo)} · $dia", color = TextoSuave, style = MaterialTheme.typography.bodyMedium)
        with(escena) {
            Text(nombre, style = MaterialTheme.typography.headlineSmall, color = TextoTitulo, modifier = Modifier.tituloCompartido(sel.clave))
        }
        Spacer(Modifier.height(4.dp))
        Text(precio, style = MaterialTheme.typography.titleLarge, color = AcentoTexto)
        c.porciones_maximas?.let {
            Spacer(Modifier.height(4.dp))
            Text("Hasta $it porciones este día", color = TextoSuave, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                when (cantidad) {
                    0 -> "Agrégalo a tu pedido"
                    1 -> "En tu pedido: ${Formato.tiempoComida(sel.tiempo).lowercase()} de todos los días"
                    else -> "También como extra de este día"
                },
                style = MaterialTheme.typography.bodyMedium, color = TextoTitulo, modifier = Modifier.weight(1f)
            )
            BotonCantidad(cantidad, nombre, onMas = { alAgregar(sel.fecha, sel.tiempo, c) }, onMenos = { alQuitar(sel.fecha, sel.tiempo, c) })
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Tus comidas son las mismas todos los días del paquete: al agregarlo se incluye la ${Formato.tiempoComida(sel.tiempo).lowercase()} " +
                "de cada día. Tócalo otra vez para sumarlo como extra de este día.",
            style = MaterialTheme.typography.bodySmall, color = TextoSuave
        )
        Spacer(Modifier.height(20.dp))
        BotonPrincipal("Armar mi pedido", onPedir, destacado = true)
    }
}

/**
 * Acción principal en la zona del pulgar: "Armar mi pedido" con lo elegido desde el menú.
 * Las cifras cambian como odómetro y el borde lleva un destello ámbar.
 */
@Composable
private fun BarraPedido(semana: SemanaCliente, borrador: BorradorPedido, onPedir: () -> Unit, modifier: Modifier = Modifier) {
    // Precio aproximado por día (promedio de los días con platillo); el total real lo calcula el servidor.
    val porDia = remember(semana, borrador) {
        val dias = semana.entrega.dias_de_comida
        val sumas = dias.mapNotNull { f ->
            val celdas = semana.menu[f]?.celdas ?: return@mapNotNull null
            val base = borrador.tiempos.sumOf { t -> celdas[t]?.precio_venta ?: 0.0 }
            val extra = borrador.extras[f]?.let { id -> celdas.values.firstOrNull { it.platillo_id == id }?.precio_venta } ?: 0.0
            (base + extra).takeIf { it > 0 }
        }
        if (sumas.isEmpty()) null else sumas.average()
    }
    val comidas = borrador.tiempos.size
    val interaccion = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    Surface(
        onClick = onPedir,
        interactionSource = interaccion,
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp).hundimiento(interaccion).bordeBrillante(radio = 20.dp),
        shape = RoundedCornerShape(20.dp),
        color = Mostaza,
        contentColor = SobreMostaza,
        shadowElevation = 6.dp
    ) {
        Row(Modifier.padding(horizontal = 18.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Armar mi pedido", style = MaterialTheme.typography.titleSmall)
                AnimatedVisibility(
                    !borrador.vacio,
                    enter = expandVertically(Movimiento.espacial()) + fadeIn(Movimiento.efecto()),
                    exit = shrinkVertically(Movimiento.espacial()) + fadeOut(Movimiento.efectoRapido())
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Odometro(comidas.toString(), MaterialTheme.typography.bodySmall, SobreMostaza)
                        Text(if (comidas == 1) " comida por día" else " comidas por día", style = MaterialTheme.typography.bodySmall)
                        if (borrador.extras.isNotEmpty()) Text(" + extra", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            porDia?.let {
                Column(horizontalAlignment = Alignment.End) {
                    Odometro(Formato.dinero(it).removeSuffix(" MXN"), MaterialTheme.typography.titleSmall, SobreMostaza)
                    Text("aprox. por día", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

private fun Modifier.clip16(): Modifier = this.then(Modifier.clip(RoundedCornerShape(16.dp)))
