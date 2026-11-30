package com.logitrack.dto.response;

import com.logitrack.model.TipoMovimiento;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor
public class MovimientoResponse {
    private Long id;
    private LocalDateTime fecha;
    private TipoMovimiento tipo;
    private String usuarioResponsable;
    private Long bodegaOrigenId;
    private String bodegaOrigenNombre;
    private Long bodegaDestinoId;
    private String bodegaDestinoNombre;
    private List<DetalleResponse> detalles;

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class DetalleResponse {
        private Long productoId;
        private String productoNombre;
        private Integer cantidad;
    }
}
