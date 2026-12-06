package com.example.easylunch.ui.cliente

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.animation.AnimatedContent
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.StarRate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.easylunch.data.model.CalificarEntregaRequest
import com.example.easylunch.data.model.CalificarPlatilloClienteRequest
import com.example.easylunch.data.model.PedidoDto
import com.example.easylunch.data.model.PedidoPlatilloDto
import com.example.easylunch.ui.common.*

/** Pestaña "Calificar": pedidos entregados en los últimos 14 días para calificar al repartidor y cada platillo. */
@Composable
fun CalificarClienteScreen(vm: ClienteViewModel, onAbrir: (Int) -> Unit) {
    LaunchedEffect(Unit) { vm.cargarPedidos() }
    var entrega by remember { mutableStateOf<PedidoDto?>(null) }
    var platillo by remember { mutableStateOf<Triple<PedidoDto, String, PedidoPlatilloDto>?>(null) }
    var recibir by remember { mutableStateOf<PedidoDto?>(null) }
    val context = LocalContext.current

    Column(Modifier.fillMaxSize().background(FondoApp)) {
        BarraSuperior("Por calificar", acciones = { IconButton(onClick = vm::cargarPedidos) { Icon(Icons.Default.Refresh, "Actualizar") } })
        CargaView(
            vm.pedidos, onReintentar = vm::cargarPedidos,
            esVacio = { lista -> lista.none { ClienteViewModel.sePuedeCalificar(it) } },
            vacio = {
                PantallaVacia("Nada por calificar",
                    "Aquí aparecen tus pedidos entregados en los últimos 14 días para calificar la comida y al repartidor.",
                    icono = Icons.Default.StarRate)
            }
        ) { lista ->
            val porCalificar = lista.filter { ClienteViewModel.sePuedeCalificar(it) }
            LazyColumn(contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 100.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(porCalificar, key = { it.id }) { p ->
                    Tarjeta {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(p.folio ?: "Pedido ${p.id}", fontWeight = FontWeight.Bold, color = TextoTitulo, modifier = Modifier.weight(1f))
                            TextButton(onClick = { onAbrir(p.id) }) { Text("Ver pedido") }
                        }
                        Text("Entregado el ${Formato.diaLargo(p.fecha_entrega)}", color = TextoSuave, fontSize = 14.sp)
                        Spacer(Modifier.height(10.dp))

                        // Recibido: confirma que llegó y califica repartidor y comida en un solo paso.
                        val recibido = remember(p, vm.resultadoRecibido) { vm.estaRecibido(context, p) }
                        AnimatedContent(recibido, label = "recibido") { r ->
                            if (!r) Column {
                                BotonPrincipal("Recibido", { vm.limpiarRecibido(); recibir = p })
                                Text("Confírmalo y califica la comida y al repartidor.", color = TextoSuave, fontSize = 13.sp,
                                    modifier = Modifier.padding(top = 4.dp))
                            } else Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = VerdeOk)
                                Spacer(Modifier.width(8.dp))
                                Text(p.recibido_en?.let { "Recibido el ${Formato.momentoLargo(it)}" } ?: "Pedido recibido",
                                    color = VerdeOk, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Spacer(Modifier.height(10.dp))

                        // Repartidor
                        Text("Repartidor", fontWeight = FontWeight.SemiBold, color = TextoTitulo)
                        if (ClienteViewModel.claveEntrega(p.id) in vm.calificados) {
                            Text("Entrega calificada ✓", color = VerdeOk, fontSize = 14.sp)
                        } else {
                            OutlinedButton(onClick = { vm.limpiarCalificacion(); entrega = p }, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Default.DeliveryDining, null); Spacer(Modifier.width(8.dp)); Text("Calificar al repartidor")
                            }
                        }

                        // Comida
                        Spacer(Modifier.height(10.dp))
                        Text("Comida", fontWeight = FontWeight.SemiBold, color = TextoTitulo)
                        p.dias.orEmpty().forEach { d ->
                            val fecha = d.fecha ?: return@forEach
                            Text(Formato.diaCorto(fecha), color = TextoSuave, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
                            d.platillos.orEmpty().forEach { pl ->
                                val id = pl.platillo_id ?: return@forEach
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "${if (pl.es_extra == true) "Extra" else Formato.tiempoComida(pl.tiempo_comida)}: ${pl.platillo_nombre ?: "—"}",
                                        modifier = Modifier.weight(1f), fontSize = 14.sp, color = TextoTitulo
                                    )
                                    if (ClienteViewModel.clavePlatillo(p.id, fecha, id) in vm.calificados) Text("✓", color = VerdeOk)
                                    else TextButton(onClick = { vm.limpiarCalificacion(); platillo = Triple(p, fecha, pl) }) { Text("Calificar") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    recibir?.let { p ->
        DialogoRecibido(p, enviando = vm.enviandoRecibido, resultado = vm.resultadoRecibido, onCerrar = { recibir = null; vm.cargarPedidos() }) { entrega, platillos ->
            // Lo que el servidor acepte queda marcado con ✓ en esta pantalla.
            vm.confirmarRecibido(context, p.id, entrega, platillos)
        }
    }
    entrega?.let { p ->
        DialogoCalificarEntrega(vm.calificando, vm.resultadoCalificacion, onCerrar = { entrega = null }) { punt, trato, emp, com ->
            vm.calificarEntrega(p.id, CalificarEntregaRequest(p.fecha_entrega ?: "", punt, trato, emp, com.ifBlank { null }))
        }
    }
    platillo?.let { (p, fecha, pl) ->
        DialogoCalificarPlatillo(pl.platillo_nombre ?: "Platillo", vm.calificando, vm.resultadoCalificacion, onCerrar = { platillo = null }) { estrellas, com ->
            vm.calificarPlatillo(p.id, CalificarPlatilloClienteRequest(fecha, pl.platillo_id!!, estrellas, com.ifBlank { null }))
        }
    }
}
