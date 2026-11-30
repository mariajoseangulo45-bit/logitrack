package com.logitrack.controller;

import com.logitrack.model.Auditoria;
import com.logitrack.model.TipoOperacion;
import com.logitrack.service.AuditoriaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/auditorias")
@Tag(name = "Auditorías")
public class AuditoriaController {

    private final AuditoriaService service;

    public AuditoriaController(AuditoriaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Auditoria> listar() {
        return service.listar();
    }

    @GetMapping("/usuario/{usuario}")
    public List<Auditoria> porUsuario(@PathVariable String usuario) {
        return service.porUsuario(usuario);
    }

    @GetMapping("/tipo/{tipo}")
    public List<Auditoria> porTipo(@PathVariable TipoOperacion tipo) {
        return service.porTipo(tipo);
    }
}
