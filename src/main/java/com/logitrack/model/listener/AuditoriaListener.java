package com.logitrack.model.listener;

import com.logitrack.config.ApplicationContextHolder;
import com.logitrack.model.Auditable;
import com.logitrack.model.TipoOperacion;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PreRemove;
import jakarta.persistence.PreUpdate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * Registra automáticamente INSERTAR / ACTUALIZAR / BORRAR en la tabla "auditorias".
 * Usa JdbcTemplate para no manipular el contexto de persistencia de Hibernate
 * mientras se está haciendo flush.
 */
public class AuditoriaListener {

    @PostLoad
    public void alCargar(Object entity) {
        if (entity instanceof Auditable a) {
            a.setEstadoPrevio(a.descripcionAuditoria());
        }
    }

    @PostPersist
    public void despuesDeInsertar(Object entity) {
        if (entity instanceof Auditable a) {
            registrar(TipoOperacion.INSERTAR, a, null, a.descripcionAuditoria());
        }
    }

    @PreUpdate
    public void antesDeActualizar(Object entity) {
        if (entity instanceof Auditable a) {
            registrar(TipoOperacion.ACTUALIZAR, a, a.getEstadoPrevio(), a.descripcionAuditoria());
            a.setEstadoPrevio(a.descripcionAuditoria());
        }
    }

    @PreRemove
    public void antesDeBorrar(Object entity) {
        if (entity instanceof Auditable a) {
            registrar(TipoOperacion.BORRAR, a, a.descripcionAuditoria(), null);
        }
    }

    private void registrar(TipoOperacion tipo, Auditable entidad, String anteriores, String nuevos) {
        JdbcTemplate jdbc = ApplicationContextHolder.getBean(JdbcTemplate.class);
        if (jdbc == null) return;
        jdbc.update(
            "INSERT INTO auditorias (tipo_operacion, fecha_hora, usuario, entidad_afectada, valores_anteriores, valores_nuevos) "
                + "VALUES (?, ?, ?, ?, ?, ?)",
            tipo.name(),
            Timestamp.valueOf(LocalDateTime.now()),
            usuarioActual(),
            entidad.getClass().getSimpleName(),
            anteriores,
            nuevos);
    }

    private String usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName()))
                ? auth.getName() : "sistema";
    }
}
