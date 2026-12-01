package pe.edu.upeu.panandino

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import pe.edu.upeu.panandino.data.PedidosRepositorio
import pe.edu.upeu.panandino.domain.Pedido
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { PantallaPedidos() } }
    }
}

@Composable
private fun PantallaPedidos() {
    val contexto = LocalContext.current
    val repositorio = remember { PedidosRepositorio(contexto) }
    val alcance = rememberCoroutineScope()
    var pedidos by remember { mutableStateOf<List<Pedido>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var producto by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("1") }
    var pedidoEditando by remember { mutableStateOf<Pedido?>(null) }
    var pedidoEliminar by remember { mutableStateOf<Pedido?>(null) }
    val fecha = remember { LocalDate.now().toString() }

    fun cargar() {
        alcance.launch {
            cargando = true; error = null
            try { pedidos = repositorio.cargar(fecha) } catch (e: Exception) { error = e.message ?: "No se pudo cargar la lista." }
            finally { cargando = false }
        }
    }
    LaunchedEffect(Unit) { cargar() }

    Scaffold { relleno ->
        Column(Modifier.fillMaxSize().padding(relleno).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Pedidos de PanAndino", style = MaterialTheme.typography.headlineSmall)
            Text("Pedidos para hoy: $fecha")
            OutlinedButton(onClick = { cargar() }, enabled = !cargando) { Text("Actualizar y sincronizar") }
            OutlinedTextField(producto, { producto = it }, label = { Text("Producto") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(cantidad, { cantidad = it.filter(Char::isDigit).take(2) }, label = { Text("Cantidad (máximo 50)") })
            Button(onClick = {
                val n = cantidad.toIntOrNull()
                if (producto.isBlank() || n == null || n !in 1..50) error = "Ingresa producto y una cantidad de 1 a 50."
                else alcance.launch {
                    try {
                        val datos = Pedido(producto=producto.trim(), cantidad=n, fechaEntrega=fecha, turno="Mañana", cliente="Producción")
                        repositorio.guardar(pedidoEditando?.copy(producto=datos.producto, cantidad=datos.cantidad) ?: datos)
                        pedidoEditando = null
                        producto = ""; cantidad = "1"; cargar()
                    } catch (e: Exception) { error = e.message ?: "No se pudo guardar el pedido." }
                }
            }) { Text(if (pedidoEditando == null) "Registrar pedido" else "Guardar cambios") }
            if (pedidoEditando != null) TextButton(onClick = { pedidoEditando = null; producto = ""; cantidad = "1" }) { Text("Cancelar edición") }
            error?.let { Text("Error: $it", color = MaterialTheme.colorScheme.error) }
            if (cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
            else if (pedidos.isEmpty()) Text("No hay pedidos para esta fecha.")
            else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(pedidos, key = { it.id ?: it.hashCode().toLong() }) { pedido ->
                    Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp)) {
                        Text("${pedido.producto} · ${pedido.cantidad} unidades", style = MaterialTheme.typography.titleMedium)
                        Text("${pedido.turno} · ${pedido.cliente} · ${pedido.estado}")
                        if (pedido.estado != "EN_HORNO") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = { pedidoEditando = pedido; producto = pedido.producto; cantidad = pedido.cantidad.toString() }) { Text("Editar") }
                                TextButton(onClick = { pedidoEliminar = pedido }) { Text("Eliminar") }
                            }
                        }
                    } }
                }
            }
        }
    }
    pedidoEliminar?.let { pedido ->
        AlertDialog(
            onDismissRequest = { pedidoEliminar = null },
            title = { Text("Eliminar pedido") },
            text = { Text("¿Eliminar ${pedido.producto} (${pedido.cantidad} unidades)?") },
            confirmButton = {
                TextButton(onClick = {
                    pedidoEliminar = null
                    pedido.id?.let { id -> alcance.launch {
                        try { repositorio.eliminar(id); cargar() }
                        catch (e: Exception) { error = e.message ?: "No se pudo eliminar el pedido." }
                    } }
                }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { pedidoEliminar = null }) { Text("Cancelar") } }
        )
    }
}
