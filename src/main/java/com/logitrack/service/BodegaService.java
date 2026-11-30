package com.logitrack.service;

import com.logitrack.dto.request.BodegaRequest;
import com.logitrack.dto.response.BodegaResponse;

import java.util.List;

public interface BodegaService {
    List<BodegaResponse> listar();
    BodegaResponse obtener(Long id);
    BodegaResponse crear(BodegaRequest request);
    BodegaResponse actualizar(Long id, BodegaRequest request);
    void eliminar(Long id);
}
