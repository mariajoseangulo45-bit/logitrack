package com.logitrack.controller;

import com.logitrack.dto.response.ProductoResponse;
import com.logitrack.service.BodegaService;
import com.logitrack.service.MovimientoService;
import com.logitrack.service.ProductoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reportes")
@Tag(name = "Reportes")
public class ReporteController {

    private final BodegaService bodegaService;
    private final ProductoService productoService;
    private final MovimientoService movimientoService;

    public ReporteController(BodegaService bodegaService, ProductoService productoService,
                             MovimientoService movimientoService) {
        this.bodegaService = bodegaService;
        this.productoService = productoService;
        this.movimientoService = movimientoService;
    }

    @GetMapping("/resumen")
    public Map<String, Object> resumen() {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("totalBodegas", bodegaService.listar().size());
        r.put("totalProductos", productoService.listar().size());
        r.put("totalMovimientos", movimientoService.listar().size());
        List<ProductoResponse> bajo = productoService.stockBajo();
        r.put("productosConStockBajo", bajo.size());

        List<Map<String, Object>> top = movimientoService.productosMasMovidos().stream()
                .limit(5)
                .map(fila -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("producto", fila[0]);
                    m.put("totalMovido", fila[1]);
                    return m;
                }).toList();
        r.put("productosMasMovidos", top);
        return r;
    }

    @GetMapping("/productos-mas-movidos")
    public List<Map<String, Object>> productosMasMovidos() {
        return movimientoService.productosMasMovidos().stream().map(fila -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("producto", fila[0]);
            m.put("totalMovido", fila[1]);
            return m;
        }).toList();
    }
}
