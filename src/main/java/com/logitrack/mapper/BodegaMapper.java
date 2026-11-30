package com.logitrack.mapper;

import com.logitrack.dto.request.BodegaRequest;
import com.logitrack.dto.response.BodegaResponse;
import com.logitrack.model.Bodega;
import org.springframework.stereotype.Component;

@Component
public class BodegaMapper {

    public Bodega toEntity(BodegaRequest r) {
        Bodega b = new Bodega();
        aplicar(b, r);
        return b;
    }

    public void aplicar(Bodega b, BodegaRequest r) {
        b.setNombre(r.getNombre());
        b.setUbicacion(r.getUbicacion());
        b.setCapacidad(r.getCapacidad());
        b.setEncargado(r.getEncargado());
    }

    public BodegaResponse toResponse(Bodega b) {
        return new BodegaResponse(b.getId(), b.getNombre(), b.getUbicacion(), b.getCapacidad(), b.getEncargado());
    }
}
