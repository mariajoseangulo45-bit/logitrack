package com.logitrack.service;

import com.logitrack.dto.request.UsuarioUpdateRequest;
import com.logitrack.dto.response.UsuarioResponse;
import com.logitrack.exception.BusinessRuleException;
import com.logitrack.exception.ResourceNotFoundException;
import com.logitrack.model.Rol;
import com.logitrack.model.Usuario;
import com.logitrack.repository.UsuarioRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario crear(String username, String passwordPlano, Rol rol) {
        if (repository.existsByUsername(username)) {
            throw new BusinessRuleException("El usuario '" + username + "' ya existe");
        }
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setPassword(passwordEncoder.encode(passwordPlano));
        u.setRol(rol == null ? Rol.EMPLEADO : rol);
        return repository.save(u);
    }

    public Usuario buscarPorUsername(String username) {
        return repository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + username));
    }

    public List<UsuarioResponse> listar() {
        return repository.findAll().stream().map(this::aRespuesta).toList();
    }

    public UsuarioResponse actualizar(Long id, UsuarioUpdateRequest req) {
        Usuario u = buscarPorId(id);

        if (req.getRol() != null && req.getRol() != u.getRol()) {
            if (u.getRol() == Rol.ADMIN) {
                validarNoEsUltimoAdmin();
            }
            u.setRol(req.getRol());
        }
        if (req.getPassword() != null && !req.getPassword().isBlank()) {
            if (req.getPassword().length() < 4) {
                throw new BusinessRuleException("La contraseña debe tener al menos 4 caracteres");
            }
            u.setPassword(passwordEncoder.encode(req.getPassword()));
        }
        return aRespuesta(repository.save(u));
    }

    public void eliminar(Long id) {
        Usuario u = buscarPorId(id);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && u.getUsername().equals(auth.getName())) {
            throw new BusinessRuleException("No puedes eliminar tu propio usuario");
        }
        if (u.getRol() == Rol.ADMIN) {
            validarNoEsUltimoAdmin();
        }
        repository.delete(u);
    }

    private Usuario buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id " + id));
    }

    private void validarNoEsUltimoAdmin() {
        if (repository.countByRol(Rol.ADMIN) <= 1) {
            throw new BusinessRuleException("Debe existir al menos un administrador");
        }
    }

    private UsuarioResponse aRespuesta(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getUsername(), u.getRol());
    }
}
