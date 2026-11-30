package com.logitrack.mapper;

import com.logitrack.dto.response.MovimientoResponse;
import com.logitrack.model.Movimiento;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MovimientoMapper {

    public MovimientoResponse toResponse(Movimiento m) {
        MovimientoResponse r = new MovimientoResponse();
        r.setId(m.getId());
        r.setFecha(m.getFecha());
        r.setTipo(m.getTipo());
        r.setUsuarioResponsable(m.getUsuarioResponsable());
        if (m.getBodegaOrigen() != null) {
            r.setBodegaOrigenId(m.getBodegaOrigen().getId());
            r.setBodegaOrigenNombre(m.getBodegaOrigen().getNombre());
        }
        if (m.getBodegaDestino() != null) {
            r.setBodegaDestinoId(m.getBodegaDestino().getId());
            r.setBodegaDestinoNombre(m.getBodegaDestino().getNombre());
        }
        List<MovimientoResponse.DetalleResponse> detalles = m.getDetalles().stream()
                .map(d -> new MovimientoResponse.DetalleResponse(
                        d.getProducto().getId(), d.getProducto().getNombre(), d.getCantidad()))
                .toList();
        r.setDetalles(detalles);
        return r;
    }
}
