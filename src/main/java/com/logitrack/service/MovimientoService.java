package com.logitrack.service;

import com.logitrack.dto.request.MovimientoRequest;
import com.logitrack.dto.response.MovimientoResponse;

import java.time.LocalDateTime;
import java.util.List;

public interface MovimientoService {
    MovimientoResponse registrar(MovimientoRequest request);
    List<MovimientoResponse> listar();
    MovimientoResponse obtener(Long id);
    List<MovimientoResponse> porRango(LocalDateTime desde, LocalDateTime hasta);
    List<Object[]> productosMasMovidos();
}
