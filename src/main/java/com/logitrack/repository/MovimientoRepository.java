package com.logitrack.repository;

import com.logitrack.model.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    List<Movimiento> findByFechaBetweenOrderByFechaDesc(LocalDateTime desde, LocalDateTime hasta);

    /** Devuelve filas [nombreProducto, totalMovido] ordenadas de mayor a menor. */
    @Query("SELECT d.producto.nombre, SUM(d.cantidad) FROM DetalleMovimiento d " +
           "GROUP BY d.producto.nombre ORDER BY SUM(d.cantidad) DESC")
    List<Object[]> productosMasMovidos();
}
