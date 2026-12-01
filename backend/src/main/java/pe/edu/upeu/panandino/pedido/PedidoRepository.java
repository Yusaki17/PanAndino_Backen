package pe.edu.upeu.panandino.pedido;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByFechaEntregaOrderById(LocalDate fechaEntrega);
}
