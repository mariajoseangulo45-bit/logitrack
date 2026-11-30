package com.logitrack.service.imp;

import com.logitrack.dto.request.ProductoRequest;
import com.logitrack.dto.response.ProductoResponse;
import com.logitrack.exception.BusinessRuleException;
import com.logitrack.exception.ResourceNotFoundException;
import com.logitrack.mapper.ProductoMapper;
import com.logitrack.model.Producto;
import com.logitrack.repository.ProductoRepository;
import com.logitrack.service.ProductoService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductoServiceImpl implements ProductoService {

    /** Un producto con menos unidades que este valor se considera "stock bajo". */
    private static final int UMBRAL_STOCK_BAJO = 10;

    private final ProductoRepository repository;
    private final ProductoMapper mapper;

    public ProductoServiceImpl(ProductoRepository repository, ProductoMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listar() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return mapper.toResponse(buscar(id));
    }

    @Override
    public ProductoResponse crear(ProductoRequest request) {
        return mapper.toResponse(repository.save(mapper.toEntity(request)));
    }

    @Override
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        Producto p = buscar(id);
        mapper.aplicar(p, request);
        return mapper.toResponse(repository.save(p));
    }

    @Override
    public void eliminar(Long id) {
        Producto p = buscar(id);
        try {
            repository.delete(p);
            repository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new BusinessRuleException("No se puede eliminar el producto porque tiene movimientos asociados");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> stockBajo() {
        return repository.findByStockLessThan(UMBRAL_STOCK_BAJO).stream().map(mapper::toResponse).toList();
    }

    private Producto buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id " + id));
    }
}
