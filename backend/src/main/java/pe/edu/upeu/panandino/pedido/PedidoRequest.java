package pe.edu.upeu.panandino.pedido;

import jakarta.validation.constraints.*;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.time.LocalDate;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record PedidoRequest(
        @NotBlank(message = "El producto es obligatorio") String producto,
        @Min(value = 1, message = "La cantidad debe ser al menos 1")
        @Max(value = 50, message = "La cantidad no puede superar 50 unidades") int cantidad,
        @NotNull(message = "La fecha de entrega es obligatoria") @FutureOrPresent(message = "La fecha de entrega no puede ser anterior a hoy") LocalDate fechaEntrega,
        @NotBlank(message = "El turno es obligatorio") String turno,
        @NotBlank(message = "El cliente es obligatorio") String cliente) { }
