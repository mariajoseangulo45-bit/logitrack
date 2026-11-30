package com.logitrack.service.imp;

import com.logitrack.dto.request.BodegaRequest;
import com.logitrack.dto.response.BodegaResponse;
import com.logitrack.exception.BusinessRuleException;
import com.logitrack.exception.ResourceNotFoundException;
import com.logitrack.mapper.BodegaMapper;
import com.logitrack.model.Bodega;
import com.logitrack.repository.BodegaRepository;
import com.logitrack.service.BodegaService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BodegaServiceImpl implements BodegaService {

    private final BodegaRepository repository;
    private final BodegaMapper mapper;

    public BodegaServiceImpl(BodegaRepository repository, BodegaMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BodegaResponse> listar() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BodegaResponse obtener(Long id) {
        return mapper.toResponse(buscar(id));
    }

    @Override
    public BodegaResponse crear(BodegaRequest request) {
        return mapper.toResponse(repository.save(mapper.toEntity(request)));
    }

    @Override
    public BodegaResponse actualizar(Long id, BodegaRequest request) {
        Bodega b = buscar(id);
        mapper.aplicar(b, request);
        return mapper.toResponse(repository.save(b));
    }

    @Override
    public void eliminar(Long id) {
        Bodega b = buscar(id);
        try {
            repository.delete(b);
            repository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new BusinessRuleException("No se puede eliminar la bodega porque tiene movimientos asociados");
        }
    }

    private Bodega buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bodega no encontrada con id " + id));
    }
}
