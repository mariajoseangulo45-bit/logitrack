package com.logitrack.service.imp;

import com.logitrack.dto.request.MovimientoRequest;
import com.logitrack.dto.response.MovimientoResponse;
import com.logitrack.exception.BusinessRuleException;
import com.logitrack.exception.ResourceNotFoundException;
import com.logitrack.mapper.MovimientoMapper;
import com.logitrack.model.Bodega;
import com.logitrack.model.DetalleMovimiento;
import com.logitrack.model.Movimiento;
import com.logitrack.model.Producto;
import com.logitrack.model.TipoMovimiento;
import com.logitrack.repository.BodegaRepository;
import com.logitrack.repository.MovimientoRepository;
import com.logitrack.repository.ProductoRepository;
import com.logitrack.service.MovimientoService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class MovimientoServiceImpl implements MovimientoService {

    private final MovimientoRepository movimientoRepository;
    private final BodegaRepository bodegaRepository;
    private final ProductoRepository productoRepository;
    private final MovimientoMapper mapper;

    public MovimientoServiceImpl(MovimientoRepository movimientoRepository,
                                 BodegaRepository bodegaRepository,
                                 ProductoRepository productoRepository,
                                 MovimientoMapper mapper) {
        this.movimientoRepository = movimientoRepository;
        this.bodegaRepository = bodegaRepository;
        this.productoRepository = productoRepository;
        this.mapper = mapper;
    }

    @Override
    public MovimientoResponse registrar(MovimientoRequest req) {
        TipoMovimiento tipo = req.getTipo();
        Bodega origen = null;
        Bodega destino = null;

        // Reglas de negocio según el tipo de movimiento
        switch (tipo) {
            case ENTRADA -> {
                if (req.getBodegaDestinoId() == null)
                    throw new BusinessRuleException("La ENTRADA requiere bodega de destino");
                destino = buscarBodega(req.getBodegaDestinoId());
            }
            case SALIDA -> {
                if (req.getBodegaOrigenId() == null)
                    throw new BusinessRuleException("La SALIDA requiere bodega de origen");
                origen = buscarBodega(req.getBodegaOrigenId());
            }
            case TRANSFERENCIA -> {
                if (req.getBodegaOrigenId() == null || req.getBodegaDestinoId() == null)
                    throw new BusinessRuleException("La TRANSFERENCIA requiere bodega de origen y de destino");
                if (req.getBodegaOrigenId().equals(req.getBodegaDestinoId()))
                    throw new BusinessRuleException("La bodega de origen y destino no pueden ser la misma");
                origen = buscarBodega(req.getBodegaOrigenId());
                destino = buscarBodega(req.getBodegaDestinoId());
            }
        }

        Movimiento m = new Movimiento();
        m.setFecha(LocalDateTime.now());
        m.setTipo(tipo);
        m.setUsuarioResponsable(usuarioActual());
        m.setBodegaOrigen(origen);
        m.setBodegaDestino(destino);

        for (MovimientoRequest.DetalleRequest d : req.getDetalles()) {
            Producto p = productoRepository.findById(d.getProductoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id " + d.getProductoId()));

            switch (tipo) {
                case ENTRADA -> p.setStock(p.getStock() + d.getCantidad());
                case SALIDA -> {
                    validarStock(p, d.getCantidad());
                    p.setStock(p.getStock() - d.getCantidad());
                }
                case TRANSFERENCIA -> validarStock(p, d.getCantidad()); // el stock total no cambia
            }
            productoRepository.save(p);

            DetalleMovimiento det = new DetalleMovimiento();
            det.setProducto(p);
            det.setCantidad(d.getCantidad());
            m.agregarDetalle(det);
        }

        return mapper.toResponse(movimientoRepository.save(m));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoResponse> listar() {
        return movimientoRepository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MovimientoResponse obtener(Long id) {
        return movimientoRepository.findById(id).map(mapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento no encontrado con id " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoResponse> porRango(LocalDateTime desde, LocalDateTime hasta) {
        if (desde.isAfter(hasta)) {
            throw new BusinessRuleException("La fecha 'desde' no puede ser posterior a 'hasta'");
        }
        return movimientoRepository.findByFechaBetweenOrderByFechaDesc(desde, hasta)
                .stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> productosMasMovidos() {
        return movimientoRepository.productosMasMovidos();
    }

    private Bodega buscarBodega(Long id) {
        return bodegaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bodega no encontrada con id " + id));
    }

    private void validarStock(Producto p, int cantidad) {
        if (p.getStock() < cantidad) {
            throw new BusinessRuleException("Stock insuficiente para '" + p.getNombre()
                    + "': disponible " + p.getStock() + ", solicitado " + cantidad);
        }
    }

    private String usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (auth != null && auth.isAuthenticated()) ? auth.getName() : "sistema";
    }
}
