package pe.edu.upeu.panandino.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import java.io.IOException
import pe.edu.upeu.panandino.domain.Pedido

class PedidosRepositorio(context: Context, private val api: PedidoApi = PedidoApi()) {
    private val app = context.applicationContext
    private val local = PedidosLocales(app)

    private fun hayConexion(): Boolean {
        val gestor = app.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val red = gestor.activeNetwork ?: return false
        val capacidades = gestor.getNetworkCapabilities(red) ?: return false
        return capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    suspend fun cargar(fecha: String): List<Pedido> {
        if (hayConexion()) sincronizar()
        val guardados = local.listar(fecha)
        if (!hayConexion()) return guardados
        return try {
            api.listar(fecha).also { local.reemplazarServidor(fecha, it) }
        } catch (_: Exception) {
            local.listar(fecha)
        }
    }

    suspend fun guardar(pedido: Pedido): Pedido {
        val id = pedido.id
        if (!hayConexion()) {
            local.guardar(pedido, if (id == null || id < 0) "POST" else "PUT")
            return pedido
        }
        return try {
            val respuesta = if (id == null || id < 0) api.crear(pedido) else api.actualizar(id, pedido)
            respuesta
        } catch (e: IOException) {
            local.guardar(pedido, if (id == null || id < 0) "POST" else "PUT")
            pedido
        }
    }

    suspend fun eliminar(id: Long) {
        if (!hayConexion()) {
            local.marcarBorrado(id)
            return
        }
        try {
            if (id > 0) api.eliminar(id)
        } catch (e: IOException) {
            local.marcarBorrado(id)
            return
        }
        if (id < 0) local.marcarBorrado(id)
    }

    suspend fun sincronizar() {
        if (!hayConexion()) return
        for ((localId, operacion, pedido) in local.pendientes()) {
            try {
                when (operacion) {
                    "POST" -> local.confirmar(localId, api.crear(pedido).id)
                    "PUT" -> { api.actualizar(pedido.id ?: continue, pedido); local.confirmar(localId, pedido.id) }
                    "DELETE" -> { api.eliminar(pedido.id ?: continue); local.confirmar(localId) }
                }
            } catch (_: Exception) { return }
        }
    }
}
