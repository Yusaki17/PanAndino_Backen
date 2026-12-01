package pe.edu.upeu.panandino.pedido;

import jakarta.persistence.*;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.time.LocalDate;

@Entity
@Table(name = "pedido")
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class Pedido {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100)
    private String producto;
    @Column(nullable = false)
    private int cantidad;
    @Column(nullable = false)
    private LocalDate fechaEntrega;
    @Column(nullable = false, length = 30)
    private String turno;
    @Column(nullable = false, length = 120)
    private String cliente;
    @Column(nullable = false, length = 20)
    private String estado;

    protected Pedido() { }
    public Pedido(String producto, int cantidad, LocalDate fechaEntrega, String turno, String cliente) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.fechaEntrega = fechaEntrega;
        this.turno = turno;
        this.cliente = cliente;
        this.estado = "PENDIENTE";
    }
    public Long getId() { return id; }
    public String getProducto() { return producto; }
    public int getCantidad() { return cantidad; }
    public LocalDate getFechaEntrega() { return fechaEntrega; }
    public String getTurno() { return turno; }
    public String getCliente() { return cliente; }
    public String getEstado() { return estado; }
    public void actualizar(String producto, int cantidad, LocalDate fechaEntrega, String turno, String cliente) {
        if ("EN_HORNO".equals(estado)) throw new IllegalStateException("Un pedido en horno no se puede editar.");
        this.producto = producto; this.cantidad = cantidad; this.fechaEntrega = fechaEntrega; this.turno = turno; this.cliente = cliente;
    }
}
