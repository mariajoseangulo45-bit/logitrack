package com.logitrack.config;

import com.logitrack.model.Bodega;
import com.logitrack.model.Producto;
import com.logitrack.model.Rol;
import com.logitrack.repository.BodegaRepository;
import com.logitrack.repository.ProductoRepository;
import com.logitrack.repository.UsuarioRepository;
import com.logitrack.service.UsuarioService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Carga datos iniciales la primera vez que arranca la aplicación:
 *  - usuarios: admin / admin123  y  empleado1 / empleado123
 *  - algunas bodegas y productos de ejemplo
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;
    private final BodegaRepository bodegaRepository;
    private final ProductoRepository productoRepository;

    public DataInitializer(UsuarioService usuarioService, UsuarioRepository usuarioRepository,
                           BodegaRepository bodegaRepository, ProductoRepository productoRepository) {
        this.usuarioService = usuarioService;
        this.usuarioRepository = usuarioRepository;
        this.bodegaRepository = bodegaRepository;
        this.productoRepository = productoRepository;
    }

    @Override
    public void run(String... args) {
        if (!usuarioRepository.existsByUsername("admin")) {
            usuarioService.crear("admin", "admin123", Rol.ADMIN);
        }
        if (!usuarioRepository.existsByUsername("empleado1")) {
            usuarioService.crear("empleado1", "empleado123", Rol.EMPLEADO);
        }
        if (bodegaRepository.count() == 0) {
            bodegaRepository.save(new Bodega(null, "Bodega Norte", "Bogotá - Zona Industrial", 1000, "Carlos Pérez"));
            bodegaRepository.save(new Bodega(null, "Bodega Sur", "Medellín - Guayabal", 800, "Ana Gómez"));
            bodegaRepository.save(new Bodega(null, "Bodega Centro", "Cali - Yumbo", 600, "Luis Torres"));
        }
        if (productoRepository.count() == 0) {
            productoRepository.save(new Producto(null, "Caja Cartón Grande", "Empaques", 150, 2500.0));
            productoRepository.save(new Producto(null, "Cinta Adhesiva", "Empaques", 8, 1800.0));
            productoRepository.save(new Producto(null, "Guantes Industriales", "Seguridad", 45, 12000.0));
            productoRepository.save(new Producto(null, "Casco Protector", "Seguridad", 5, 45000.0));
            productoRepository.save(new Producto(null, "Estiba Plástica", "Logística", 30, 85000.0));
        }
    }
}
