package pe.edu.upeu.panandino.pedido;

import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PedidoService {
    private final PedidoRepository pedidos;
    public PedidoService(PedidoRepository pedidos) { this.pedidos = pedidos; }

    @Transactional(readOnly = true)
    public List<Pedido> listar(LocalDate fecha) { return pedidos.findByFechaEntregaOrderById(fecha); }

    @Transactional
    public Pedido crear(PedidoRequest datos) {
        return pedidos.save(new Pedido(datos.producto(), datos.cantidad(), datos.fechaEntrega(), datos.turno(), datos.cliente()));
    }

    @Transactional
    public Pedido actualizar(Long id, PedidoRequest datos) {
        Pedido pedido = buscar(id);
        validarNoEnHorno(pedido);
        Pedido actualizado = new Pedido(pedido.getId(), datos.producto(), datos.cantidad(),
                datos.fechaEntrega(), datos.turno(), datos.cliente(), pedido.getEstado());
        return pedidos.save(actualizado);
    }

    @Transactional
    public void eliminar(Long id) {
        Pedido pedido = buscar(id);
        validarNoEnHorno(pedido);
        pedidos.delete(pedido);
    }

    private Pedido buscar(Long id) {
        return pedidos.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe un pedido con ese id."));
    }

    private void validarNoEnHorno(Pedido pedido) {
        if ("EN_HORNO".equals(pedido.getEstado())) throw new ResponseStatusException(HttpStatus.CONFLICT, "Un pedido en horno no se puede modificar.");
    }
}
