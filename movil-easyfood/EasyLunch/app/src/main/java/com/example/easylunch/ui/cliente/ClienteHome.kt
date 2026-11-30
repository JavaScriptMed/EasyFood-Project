package com.example.easylunch.ui.cliente

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.easylunch.data.model.CalificacionesMenuSemanal
import com.example.easylunch.data.model.DireccionDto
import com.example.easylunch.ui.auth.SesionViewModel
import com.example.easylunch.ui.common.*
import com.example.easylunch.ui.shared.BarraInferior
import com.example.easylunch.ui.shared.PerfilScreen
import com.example.easylunch.ui.shared.Pestana

/** Pantallas encima de las pestañas. */
sealed interface RutaCliente {
    data object CrearPedido : RutaCliente
    data class Detalle(val id: Int) : RutaCliente
    data class EditarDireccion(val direccion: DireccionDto?) : RutaCliente
}

private val PESTANAS = listOf(
    Pestana("menu", "Menú", Icons.Default.RestaurantMenu),
    Pestana("pedidos", "Pedidos", Icons.Default.Receipt),
    Pestana("calificar", "Calificar", Icons.Default.StarRate),
    Pestana("perfil", "Perfil", Icons.Default.Person)
)

@Composable
fun ClienteHome(sesion: SesionViewModel) {
    val vm: ClienteViewModel = viewModel()
    var pestana by rememberSaveable { mutableStateOf("menu") }
    val pila = remember { mutableStateListOf<RutaCliente>() }
    val ir: (RutaCliente) -> Unit = { pila.add(it) }
    val volver: () -> Unit = { if (pila.isNotEmpty()) pila.removeAt(pila.lastIndex) }
    BackHandler(enabled = pila.isNotEmpty()) { volver() }

    val horaCorte = sesion.configuracion?.hora_corte

    // Al entrar a una pantalla, desliza desde la derecha; al volver, hacia la derecha.
    AnimatedContent(
        targetState = pila.size to pila.lastOrNull(),
        transitionSpec = {
            val adelante = targetState.first > initialState.first
            val d = if (adelante) 1 else -1
            (slideInHorizontally(Movimiento.espacial()) { w -> w * d / 3 } + fadeIn(Movimiento.efecto())) togetherWith
                (slideOutHorizontally(Movimiento.espacial()) { w -> -w * d / 3 } + fadeOut(Movimiento.efectoRapido()))
        },
        label = "rutas"
    ) { (_, ruta) ->
        when (ruta) {
            is RutaCliente.CrearPedido -> CrearPedidoScreen(vm, horaCorte, onBack = volver,
                onAgregarDireccion = { ir(RutaCliente.EditarDireccion(null)) },
                onCreado = { p -> pila.clear(); pestana = "pedidos"; ir(RutaCliente.Detalle(p.id)) })
            is RutaCliente.Detalle -> DetallePedidoScreen(vm, ruta.id, onBack = volver, onPedirDeNuevo = { pila.clear(); ir(RutaCliente.CrearPedido) })
            is RutaCliente.EditarDireccion -> EditarDireccionScreen(vm, ruta.direccion, onBack = volver)
            null -> Scaffold(
                containerColor = FondoApp,
                bottomBar = { BarraInferior(PESTANAS, pestana) { pestana = it } }
            ) { padding ->
                Box(Modifier.padding(bottom = padding.calculateBottomPadding())) {
                    Crossfade(pestana, animationSpec = Movimiento.efecto(), label = "pestanas") { p ->
                        when (p) {
                            "menu" -> MenuSemanaScreen(vm, onPedir = { ir(RutaCliente.CrearPedido) })
                            "pedidos" -> PedidosScreen(vm, onNuevo = { ir(RutaCliente.CrearPedido) }, onAbrir = { ir(RutaCliente.Detalle(it)) })
                            "calificar" -> CalificarClienteScreen(vm, onAbrir = { ir(RutaCliente.Detalle(it)) })
                            else -> PerfilScreen(sesion) {
                                DireccionesSeccion(vm, onAgregar = { ir(RutaCliente.EditarDireccion(null)) }, onEditar = { ir(RutaCliente.EditarDireccion(it)) })
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Franja compacta con la entrega: "Sáb 28 nov · cierra en 1 d 19:04:08 · ★ 4.2".
 * Al tocarla se despliega el detalle completo (fecha larga, hora de cierre y calificaciones).
 */
@Composable
fun BannerEntrega(fechaEntrega: String, cierraEn: String?, promedio: CalificacionesMenuSemanal? = null, modifier: Modifier = Modifier) {
    var abierto by rememberSaveable { mutableStateOf(false) }
    val giro by animateFloatAsState(if (abierto) 180f else 0f, Movimiento.espacial(), label = "chevron")
    val diaCorto = remember(fechaEntrega) { Formato.diaCorto(fechaEntrega) }
    val diaLargo = remember(fechaEntrega) { Formato.diaLargo(fechaEntrega) }
    val cierre = remember(cierraEn) { Formato.momento(cierraEn)?.toInstant() }
    val cierreLargo = remember(cierraEn) { Formato.momentoLargo(cierraEn) }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Superficie,
        tonalElevation = 0.dp,
        shadowElevation = 1.dp
    ) {
        Column(
            Modifier
                .clickable(role = Role.Button, onClickLabel = if (abierto) "Ocultar detalle de la entrega" else "Ver detalle de la entrega") { abierto = !abierto }
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.heightIn(min = 32.dp)) {
                Icon(Icons.Default.LocalShipping, contentDescription = null, tint = Mostaza, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(diaCorto, style = MaterialTheme.typography.titleSmall, color = TextoTitulo)
                Spacer(Modifier.width(8.dp))
                Box(Modifier.weight(1f)) {
                    CuentaRegresiva(cierre, "· cierra en", color = AcentoTexto)
                }
                promedio?.promedio?.let {
                    Icon(Icons.Default.Star, contentDescription = null, tint = Mostaza, modifier = Modifier.size(16.dp))
                    Text("%.1f".format(it), style = MaterialTheme.typography.labelLarge, color = TextoTitulo)
                    Spacer(Modifier.width(4.dp))
                }
                Icon(Icons.Default.ExpandMore, contentDescription = null, tint = TextoSuave, modifier = Modifier.rotate(giro))
            }
            AnimatedVisibility(
                abierto,
                enter = expandVertically(Movimiento.espacial()) + fadeIn(Movimiento.efecto()),
                exit = shrinkVertically(Movimiento.espacial()) + fadeOut(Movimiento.efectoRapido())
            ) {
                Column(Modifier.padding(top = 6.dp, start = 28.dp)) {
                    Text("Se entrega el $diaLargo", style = MaterialTheme.typography.bodyMedium, color = TextoTitulo)
                    if (cierraEn != null) Text("Cierra el $cierreLargo", style = MaterialTheme.typography.bodyMedium, color = TextoSuave)
                    if (promedio != null) Text(
                        if (promedio.promedio != null) "%.1f de 5 · %d calificaciones esta semana".format(promedio.promedio, promedio.calificaciones ?: 0)
                        else "El menú de esta semana aún no tiene calificaciones",
                        style = MaterialTheme.typography.bodySmall, color = TextoSuave, maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/** Encabezado de la pantalla Nuevo pedido: la misma franja compacta. */
@Composable
fun EncabezadoEntrega(fechaEntrega: String, cierraEn: String?) = BannerEntrega(fechaEntrega, cierraEn)

@Composable
fun DireccionesSeccion(vm: ClienteViewModel, onAgregar: () -> Unit, onEditar: (DireccionDto) -> Unit) {
    LaunchedEffect(Unit) { vm.cargarDirecciones() }
    var aBorrar by remember { mutableStateOf<DireccionDto?>(null) }
    Text("Mis direcciones", style = MaterialTheme.typography.titleMedium, color = TextoTitulo)
    Spacer(Modifier.height(8.dp))
    AvisoError(vm.errorDirecciones)
    when (val c = vm.direcciones) {
        is Carga.Cargando -> Box(Modifier.fillMaxWidth().height(72.dp).shimmer())
        is Carga.Falla -> {
            AvisoError(c.error.mensaje)
            TextButton(onClick = vm::cargarDirecciones) { Text("Reintentar") }
        }
        is Carga.Listo -> {
            if (c.datos.isEmpty()) Text("Aún no tienes direcciones. Agrega una para poder pedir.", color = TextoSuave)
            c.datos.forEach { d ->
                Tarjeta(Modifier.padding(vertical = 4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(Formato.nombre(d.etiqueta ?: "Dirección"), style = MaterialTheme.typography.titleSmall, color = TextoTitulo)
                                if (d.predeterminada == true) { Spacer(Modifier.width(6.dp)); Etiqueta("Predeterminada") }
                            }
                            Text(d.direccion + (d.numero_interior?.let { " int. $it" } ?: ""), color = TextoSuave, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(4.dp))
                            if (d.fueraDeCobertura) Etiqueta("Fuera de cobertura · no sirve para pedir", FondoError, RojoError)
                            else d.zona?.let { Etiqueta("Zona: ${Formato.nombre(it)}", FondoOk, VerdeOk) }
                        }
                        IconButton(onClick = { onEditar(d) }) { Icon(Icons.Default.Edit, contentDescription = "Editar ${d.etiqueta ?: "dirección"}") }
                        IconButton(onClick = { aBorrar = d }) { Icon(Icons.Default.Delete, contentDescription = "Eliminar ${d.etiqueta ?: "dirección"}", tint = RojoError) }
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(8.dp))
    OutlinedButton(onClick = onAgregar, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
        Icon(Icons.Default.AddLocationAlt, contentDescription = null); Spacer(Modifier.width(8.dp)); Text("Agregar dirección")
    }
    aBorrar?.let { d ->
        DialogoConfirmar("Eliminar dirección", "¿Eliminar \"${d.etiqueta ?: d.direccion}\"?", "Eliminar",
            onConfirmar = { aBorrar = null; vm.eliminarDireccion(d.id) }, onCancelar = { aBorrar = null })
    }
}
