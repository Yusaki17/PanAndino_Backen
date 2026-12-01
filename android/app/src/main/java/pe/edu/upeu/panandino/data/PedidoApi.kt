package pe.edu.upeu.panandino.data

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import pe.edu.upeu.panandino.BuildConfig
import pe.edu.upeu.panandino.domain.Pedido

class PedidoApi {
    private val http = HttpClient(Android) {
        expectSuccess = true
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    }
    suspend fun listar(fecha: String): List<Pedido> = http.get("${BuildConfig.URL_API}/api/pedidos") { parameter("fecha", fecha) }.body()
    suspend fun crear(pedido: Pedido): Pedido = http.post("${BuildConfig.URL_API}/api/pedidos") { contentType(ContentType.Application.Json); setBody(pedido) }.body()
    suspend fun actualizar(id: Long, pedido: Pedido): Pedido = http.put("${BuildConfig.URL_API}/api/pedidos/$id") { contentType(ContentType.Application.Json); setBody(pedido) }.body()
    suspend fun eliminar(id: Long) { http.delete("${BuildConfig.URL_API}/api/pedidos/$id") }
}
