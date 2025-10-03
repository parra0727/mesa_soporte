/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.dto.LoginUsuarioDTO
 *  jakarta.validation.constraints.Email
 *  jakarta.validation.constraints.NotBlank
 */
package com.mantenimiento.mesa_soporte.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class LoginUsuarioDTO {
    @NotBlank(message="El correo es obligatorio")
    @Email(message="El correo no es v\u00e1lido")
    private @NotBlank(message="El correo es obligatorio") @Email(message="El correo no es v\u00e1lido") String email_user;
    @NotBlank(message="La contrase\u00f1a es obligatoria")
    private @NotBlank(message="La contrase\u00f1a es obligatoria") String password;

    public String getPassword() {
        return this.password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail_user() {
        return this.email_user;
    }

    public void setEmail_user(String email_user) {
        this.email_user = email_user;
    }
}

