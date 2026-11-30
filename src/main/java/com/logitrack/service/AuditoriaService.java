package com.logitrack.service;

import com.logitrack.model.Auditoria;
import com.logitrack.model.TipoOperacion;
import com.logitrack.repository.AuditoriaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditoriaService {

    private final AuditoriaRepository repository;

    public AuditoriaService(AuditoriaRepository repository) {
        this.repository = repository;
    }

    public List<Auditoria> listar() {
        return repository.findAllByOrderByFechaHoraDesc();
    }

    public List<Auditoria> porUsuario(String usuario) {
        return repository.findByUsuarioOrderByFechaHoraDesc(usuario);
    }

    public List<Auditoria> porTipo(TipoOperacion tipo) {
        return repository.findByTipoOperacionOrderByFechaHoraDesc(tipo);
    }
}
