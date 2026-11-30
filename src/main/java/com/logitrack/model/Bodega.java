package com.logitrack.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "bodegas")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Bodega extends Auditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 150)
    private String ubicacion;

    @Column(nullable = false)
    private Integer capacidad;

    @Column(nullable = false, length = 100)
    private String encargado;

    @Override
    public String descripcionAuditoria() {
        return "Bodega{id=" + id + ", nombre='" + nombre + "', ubicacion='" + ubicacion
                + "', capacidad=" + capacidad + ", encargado='" + encargado + "'}";
    }
}
