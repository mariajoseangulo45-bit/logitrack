package com.logitrack.dto.response;

import com.logitrack.model.Rol;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class UsuarioResponse {
    private Long id;
    private String username;
    private Rol rol;
}
