package com.logitrack.dto.request;

import com.logitrack.model.TipoMovimiento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.List;

@Data
public class MovimientoRequest {
    @NotNull(message = "El tipo de movimiento es obligatorio")
    private TipoMovimiento tipo;

    /** Obligatoria para SALIDA y TRANSFERENCIA. */
    private Long bodegaOrigenId;

    /** Obligatoria para ENTRADA y TRANSFERENCIA. */
    private Long bodegaDestinoId;

    @NotEmpty(message = "Debe incluir al menos un producto")
    @Valid
    private List<DetalleRequest> detalles;

    @Data
    public static class DetalleRequest {
        @NotNull(message = "El producto es obligatorio")
        private Long productoId;

        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser mayor a 0")
        private Integer cantidad;
    }
}
