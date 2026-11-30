package com.logitrack.service.imp;

import com.logitrack.auth.LoginRequest;
import com.logitrack.auth.LoginResponse;
import com.logitrack.auth.RegisterRequest;
import com.logitrack.model.Usuario;
import com.logitrack.security.JwtUtil;
import com.logitrack.service.AuthService;
import com.logitrack.service.UsuarioService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioService usuarioService;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(AuthenticationManager authenticationManager,
                           UsuarioService usuarioService, JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.usuarioService = usuarioService;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        // Lanza BadCredentialsException si las credenciales son incorrectas
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        Usuario u = usuarioService.buscarPorUsername(request.getUsername());
        return respuesta(u);
    }

    @Override
    public LoginResponse register(RegisterRequest request) {
        Usuario u = usuarioService.crear(request.getUsername(), request.getPassword(), request.getRol());
        return respuesta(u);
    }

    private LoginResponse respuesta(Usuario u) {
        String token = jwtUtil.generarToken(u.getUsername(), u.getRol().name());
        return new LoginResponse(token, u.getUsername(), u.getRol().name());
    }
}
