package com.logitrack.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.logitrack.model.listener.AuditoriaListener;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.Setter;

/**
 * Superclase de las entidades que deben quedar registradas en la tabla de auditorías.
 */
@MappedSuperclass
@EntityListeners(AuditoriaListener.class)
public abstract class Auditable {

    /** Foto del estado al cargar la entidad; sirve como "valores anteriores" en un UPDATE. */
    @Transient
    @JsonIgnore
    @Getter
    @Setter
    private String estadoPrevio;

    public abstract Long getId();

    /** Descripción textual de los valores actuales de la entidad. */
    public abstract String descripcionAuditoria();
}
