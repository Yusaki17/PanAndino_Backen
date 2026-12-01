package pe.edu.upeu.panandino.pedido;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {
    private final PedidoRepository pedidos;
    public PedidoController(PedidoRepository pedidos) { this.pedidos = pedidos; }

    @GetMapping
    public List<Pedido> listar(@RequestParam LocalDate fecha) {
        return pedidos.findByFechaEntregaOrderById(fecha);
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Pedido crear(@Valid @RequestBody PedidoRequest datos) {
        return pedidos.save(new Pedido(datos.producto(), datos.cantidad(), datos.fechaEntrega(), datos.turno(), datos.cliente()));
    }
    @PutMapping("/{id}")
    public Pedido actualizar(@PathVariable Long id, @Valid @RequestBody PedidoRequest datos) {
        Pedido pedido = buscar(id);
        try { pedido.actualizar(datos.producto(), datos.cantidad(), datos.fechaEntrega(), datos.turno(), datos.cliente()); }
        catch (IllegalStateException e) { throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage()); }
        return pedidos.save(pedido);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        Pedido pedido = buscar(id);
        if ("EN_HORNO".equals(pedido.getEstado())) throw new ResponseStatusException(HttpStatus.CONFLICT, "Un pedido en horno no se puede eliminar.");
        pedidos.delete(pedido);
    }
    private Pedido buscar(Long id) {
        return pedidos.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe un pedido con ese id."));
    }
}
