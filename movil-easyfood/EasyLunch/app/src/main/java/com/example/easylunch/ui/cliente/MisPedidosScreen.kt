package com.example.easylunch.ui.cliente

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.example.easylunch.BuildConfig
import com.example.easylunch.data.model.PedidoDto
import com.example.easylunch.ui.common.*
import com.stripe.android.PaymentConfiguration
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult
import com.stripe.android.paymentsheet.rememberPaymentSheet
import java.time.Instant
import java.time.LocalDate

/** Filtros de Mis pedidos. */
private enum class FiltroPedidos(val titulo: String) {
    TODOS("Todos"), POR_PAGAR("Por pagar"), PROXIMOS("Próximas entregas"), ENTREGADOS("Entregados");

    fun incluye(p: PedidoDto): Boolean = when (this) {
        TODOS -> true
        POR_PAGAR -> p.estado == "pendiente_pago"
        PROXIMOS -> p.estado == "recibido" || p.estado == "activo"
        ENTREGADOS -> p.estado == "completado"
    }
}

/** Grupo al que pertenece un pedido en la vista "Todos". */
private fun grupo(p: PedidoDto): String = when (p.estado) {
    "pendiente_pago" -> "Por pagar"
    "recibido", "activo" -> "Próximas entregas"
    else -> "Historial"
}

private fun venceEnLista(p: PedidoDto, leidoEn: Long): Instant? =
    if (p.estado != "pendiente_pago") null
    else Formato.momento(p.vence_pago_en)?.toInstant()
        ?: p.segundos_para_pagar?.let { Instant.ofEpochMilli(leidoEn).plusSeconds(it) }

@Composable
private fun colorEstadoLista(e: String): Pair<androidx.compose.ui.graphics.Color, androidx.compose.ui.graphics.Color> = when (e) {
    "pendiente_pago" -> MostazaClaro to AcentoTexto
    "recibido", "activo" -> FondoInfo to AzulInfo
    "completado" -> FondoOk to VerdeOk
    "cancelado" -> FondoError to RojoError
    else -> SuperficieVariante to TextoSuave
}

@Composable
fun PedidosScreen(vm: ClienteViewModel, onNuevo: () -> Unit, onAbrir: (Int) -> Unit) {
    LaunchedEffect(Unit) { vm.cargarPedidos(); vm.reiniciarPago() }
    val context = LocalContext.current
    val leido = remember(vm.pedidos) { System.currentTimeMillis() }
    var filtro by remember { mutableStateOf(FiltroPedidos.TODOS) }
    var pagandoId by remember { mutableStateOf<Int?>(null) }

    // Pago directo desde la tarjeta (mismo flujo que el detalle: PaymentSheet + espera del webhook).
    val hoja = rememberPaymentSheet { r ->
        val id = pagandoId ?: return@rememberPaymentSheet
        when (r) {
            is PaymentSheetResult.Completed -> vm.esperarConfirmacion(id)
            is PaymentSheetResult.Canceled -> vm.pagoCancelado()
            is PaymentSheetResult.Failed -> vm.pagoFallido(r.error.localizedMessage ?: "No se pudo completar el pago.")
        }
    }
    val pagar: (Int) -> Unit = { id ->
        pagandoId = id
        val clave = BuildConfig.STRIPE_PUBLISHABLE_KEY
        if (clave.isBlank()) vm.pagoFallido("El pago con tarjeta no está configurado en esta versión de la app.")
        else vm.iniciarPago(id) { secreto ->
            PaymentConfiguration.init(context, clave)
            hoja.presentWithPaymentIntent(secreto, PaymentSheet.Configuration(merchantDisplayName = "EasyLunch"))
        }
    }
    // Repetir: precarga las mismas comidas en el borrador y abre Nuevo pedido.
    val repetir: (PedidoDto) -> Unit = { p ->
        val tiempos = p.dias.orEmpty().flatMap { it.platillos.orEmpty() }
            .filter { it.es_extra != true }.mapNotNull { it.tiempo_comida }.toSet()
        vm.ponerBorrador(tiempos, emptyMap())
        onNuevo()
    }

    Scaffold(
        containerColor = FondoApp,
        topBar = { BarraSuperior("Mis pedidos", acciones = { IconButton(onClick = vm::cargarPedidos) { Icon(Icons.Default.Refresh, "Actualizar pedidos") } }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onNuevo, containerColor = Mostaza, contentColor = SobreMostaza,
                icon = { Icon(Icons.Default.Add, null) }, text = { Text("Nuevo pedido", style = MaterialTheme.typography.labelLarge) })
        }
    ) { padding ->
        CargaView(
            vm.pedidos, onReintentar = vm::cargarPedidos, modifier = Modifier.padding(padding),
            esVacio = { it.isEmpty() },
            vacio = {
                PantallaVacia("Aún no tienes pedidos", "Arma tu pedido de la semana: llega todo junto el sábado.", icono = Icons.Default.Receipt,
                    accion = { BotonPrincipal("Armar mi primer pedido", onNuevo, Modifier.widthIn(max = 320.dp)) })
            }
        ) { lista ->
            val hoy = remember { LocalDate.now(ZONA_GDL) }
            // La próxima entrega: el pedido pagado con la fecha más cercana desde hoy.
            val proximaId = remember(lista) {
                lista.filter { it.estado == "recibido" || it.estado == "activo" }
                    .mapNotNull { p -> Formato.fecha(p.fecha_entrega)?.takeIf { !it.isBefore(hoy) }?.let { p to it } }
                    .minByOrNull { it.second }?.first?.id
            }
            val conteos = remember(lista) { FiltroPedidos.entries.associateWith { f -> lista.count(f::incluye) } }
            val visibles = remember(lista, filtro) {
                val f = lista.filter(filtro::incluye)
                if (filtro == FiltroPedidos.TODOS) f.sortedBy { listOf("Por pagar", "Próximas entregas", "Historial").indexOf(grupo(it)) } else f
            }
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = EspacioInferiorLista),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "filtros") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(FiltroPedidos.entries, key = { it.name }) { f ->
                            FilterChip(
                                selected = f == filtro, onClick = { filtro = f },
                                label = { TextoPesoAnimado("${f.titulo} (${conteos[f] ?: 0})", f == filtro) },
                                modifier = Modifier.heightIn(min = 48.dp),
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MostazaClaro, selectedLabelColor = TextoTitulo)
                            )
                        }
                    }
                }
                if (visibles.isEmpty()) item(key = "vacio-filtro") {
                    Text("No hay pedidos en \"${filtro.titulo}\".", color = TextoSuave, modifier = Modifier.padding(16.dp))
                }
                var grupoAnterior: String? = null
                visibles.forEach { p ->
                    val g = grupo(p)
                    if (filtro == FiltroPedidos.TODOS && g != grupoAnterior) {
                        item(key = "g-$g") {
                            Text(g, style = MaterialTheme.typography.titleSmall, color = TextoSuave,
                                modifier = Modifier.padding(top = 4.dp).animateItem())
                        }
                    }
                    grupoAnterior = g
                    item(key = p.id) {
                        FilaDeslizable(
                            onRepetir = { repetir(p) }, onAbrir = { onAbrir(p.id) },
                            modifier = Modifier.animateItem(
                                fadeInSpec = Movimiento.efecto(), placementSpec = Movimiento.espacial(), fadeOutSpec = Movimiento.efectoRapido()
                            )
                        ) {
                            TarjetaPedido(
                                p, esProxima = p.id == proximaId, leido = leido, porCalificar =
                                    ClienteViewModel.sePuedeCalificar(p) && !vm.estaRecibido(context, p),
                                pago = vm.pago.takeIf { pagandoId == p.id },
                                onAbrir = { onAbrir(p.id) }, onPagar = { pagar(p.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaPedido(
    p: PedidoDto, esProxima: Boolean, leido: Long, porCalificar: Boolean, pago: EstadoPago?,
    onAbrir: () -> Unit, onPagar: () -> Unit
) {
    val (fondoEstado, colorEstado) = colorEstadoLista(p.estado)
    val entrega = remember(p.fecha_entrega) { Formato.diaLargo(p.fecha_entrega) }
    val total = remember(p.total) { Formato.dinero(p.total) }
    Tarjeta(
        onClick = onAbrir,
        borde = if (esProxima) BorderStroke(1.5.dp, Mostaza.copy(alpha = 0.7f)) else null
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(p.folio ?: "Pedido ${p.id}", style = MaterialTheme.typography.titleSmall, color = TextoTitulo, modifier = Modifier.weight(1f))
            Etiqueta(Formato.estadoPedido(p.estado), fondoEstado, colorEstado)
        }
        if (esProxima) {
            Spacer(Modifier.height(4.dp))
            Etiqueta("Próxima entrega")
        }
        Spacer(Modifier.height(4.dp))
        p.plan_nombre?.let { Text(Formato.nombre(it), color = TextoSuave, style = MaterialTheme.typography.bodyMedium) }
        Text("Entrega: $entrega", color = TextoSuave, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Total", color = TextoSuave, modifier = Modifier.weight(1f))
            Odometro(total, MaterialTheme.typography.titleSmall, TextoTitulo)
        }
        if (p.estado == "pendiente_pago") {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { CuentaRegresiva(venceEnLista(p, leido), "Paga antes de:") }
                // Acción directa: un paso menos para pagar.
                Button(
                    onClick = onPagar,
                    enabled = pago !is EstadoPago.Preparando && pago !is EstadoPago.Confirmando,
                    modifier = Modifier.heightIn(min = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Mostaza, contentColor = SobreMostaza)
                ) {
                    AnimatedContent(pago is EstadoPago.Preparando, label = "pagar") { cargando ->
                        if (cargando) CircularProgressIndicator(Modifier.size(18.dp), color = SobreMostaza, strokeWidth = 2.dp)
                        else Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CreditCard, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Pagar ${total.removeSuffix(" MXN")}", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
            AnimatedVisibility(pago is EstadoPago.Confirmando || pago is EstadoPago.Error || pago is EstadoPago.Confirmado) {
                Column(Modifier.padding(top = 8.dp)) {
                    when (pago) {
                        is EstadoPago.Confirmando -> AvisoInfo("Confirmando tu pago con el banco…")
                        is EstadoPago.Error -> AvisoError(pago.mensaje)
                        is EstadoPago.Confirmado -> AvisoOk("¡Pago confirmado! Tu pedido quedó recibido.")
                        else -> {}
                    }
                }
            }
        }
        if (porCalificar) {
            Spacer(Modifier.height(6.dp))
            Text("Ya se entregó: ábrelo y toca \"Recibido\" para calificar.", color = VerdeOk, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/**
 * Deslizar con umbral magnético: hacia la derecha "Repetir pedido", hacia la izquierda "Ver detalle".
 * El ícono crece con el arrastre y da un salto (con vibración) al cruzar el punto de activación.
 * La tarjeta vuelve a su lugar después de la acción.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilaDeslizable(onRepetir: () -> Unit, onAbrir: () -> Unit, modifier: Modifier = Modifier, contenido: @Composable () -> Unit) {
    val haptica = LocalHapticFeedback.current
    @Suppress("DEPRECATION")
    val estado = rememberSwipeToDismissBoxState(
        confirmValueChange = { v ->
            when (v) {
                SwipeToDismissBoxValue.StartToEnd -> onRepetir()
                SwipeToDismissBoxValue.EndToStart -> onAbrir()
                SwipeToDismissBoxValue.Settled -> {}
            }
            false // nunca se descarta: solo dispara la acción
        },
        positionalThreshold = { distancia -> distancia * 0.35f }
    )
    val armado = estado.targetValue != SwipeToDismissBoxValue.Settled
    LaunchedEffect(armado) { if (armado) haptica.performHapticFeedback(HapticFeedbackType.LongPress) }

    SwipeToDismissBox(
        state = estado,
        modifier = modifier,
        backgroundContent = {
            val direccion = estado.dismissDirection
            val progreso = estado.progress.coerceIn(0f, 1f)
            val salto by animateFloatAsState(if (armado) 1.25f else 1f, Movimiento.espacialRapido(), label = "salto")
            val escala = (0.6f + progreso * 0.6f).coerceAtMost(1.2f) * salto
            val (icono, texto, alineacion) = when (direccion) {
                SwipeToDismissBoxValue.StartToEnd -> Triple(Icons.Default.Replay, "Repetir pedido", Alignment.CenterStart)
                else -> Triple(Icons.AutoMirrored.Filled.OpenInNew, "Ver detalle", Alignment.CenterEnd)
            }
            Box(
                Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))
                    .background(if (direccion == SwipeToDismissBoxValue.StartToEnd) MostazaClaro else FondoInfo)
                    .padding(horizontal = 24.dp),
                contentAlignment = alineacion
            ) {
                if (direccion != SwipeToDismissBoxValue.Settled) Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(icono, contentDescription = null, tint = TextoTitulo,
                        modifier = Modifier.graphicsLayer { scaleX = escala; scaleY = escala })
                    Spacer(Modifier.width(8.dp))
                    Text(texto, style = MaterialTheme.typography.labelLarge, color = TextoTitulo,
                        modifier = Modifier.graphicsLayer { alpha = progreso.coerceIn(0f, 1f) })
                }
            }
        }
    ) { contenido() }
}
