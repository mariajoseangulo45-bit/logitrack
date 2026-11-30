package com.logitrack.mapper;

import com.logitrack.dto.request.ProductoRequest;
import com.logitrack.dto.response.ProductoResponse;
import com.logitrack.model.Producto;
import org.springframework.stereotype.Component;

@Component
public class ProductoMapper {

    public Producto toEntity(ProductoRequest r) {
        Producto p = new Producto();
        aplicar(p, r);
        return p;
    }

    public void aplicar(Producto p, ProductoRequest r) {
        p.setNombre(r.getNombre());
        p.setCategoria(r.getCategoria());
        p.setStock(r.getStock());
        p.setPrecio(r.getPrecio());
    }

    public ProductoResponse toResponse(Producto p) {
        return new ProductoResponse(p.getId(), p.getNombre(), p.getCategoria(), p.getStock(), p.getPrecio());
    }
}
