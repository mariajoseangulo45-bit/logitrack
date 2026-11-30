package com.logitrack.dto.request;

import com.logitrack.model.Rol;
import lombok.Data;

@Data
public class UsuarioUpdateRequest {
    /** Opcional: si es null no se cambia el rol. */
    private Rol rol;

    /** Opcional: si viene vacío no se cambia la contraseña. */
    private String password;
}
