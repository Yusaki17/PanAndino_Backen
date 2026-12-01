package pe.edu.upeu.panandino.pedido;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {
    private final PedidoService pedidos;
    public PedidoController(PedidoService pedidos) { this.pedidos = pedidos; }

    @GetMapping
    public List<Pedido> listar(@RequestParam LocalDate fecha) {
        return pedidos.listar(fecha);
    }
    @PostMapping
    @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public Pedido crear(@Valid @RequestBody PedidoRequest datos) {
        return pedidos.crear(datos);
    }
    @PutMapping("/{id}")
    public Pedido actualizar(@PathVariable Long id, @Valid @RequestBody PedidoRequest datos) {
        return pedidos.actualizar(id, datos);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        pedidos.eliminar(id);
    }
}
