package pe.edu.upeu.panandino.domain

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Pedido(
    val id: Long? = null,
    val producto: String,
    val cantidad: Int,
    @SerialName("fecha_entrega") val fechaEntrega: String,
    val turno: String,
    val cliente: String,
    val estado: String = "PENDIENTE"
)
