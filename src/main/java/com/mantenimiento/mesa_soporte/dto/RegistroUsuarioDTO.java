/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.dto.RegistroUsuarioDTO
 *  jakarta.validation.constraints.Email
 *  jakarta.validation.constraints.NotBlank
 */
package com.mantenimiento.mesa_soporte.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class RegistroUsuarioDTO {
    @NotBlank
    private String nombre;
    @Email
    private String email;
    @NotBlank
    private String telefono;
    @NotBlank
    private String password;
    @NotBlank
    private String confirmpassword;
    private String ciudad;

    public String getCiudad() {
        return this.ciudad;
    }

    public String getconfirmpassword() {
        return this.confirmpassword;
    }

    public void setconfirmpassword(String confirmpassword) {
        this.confirmpassword = confirmpassword;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public String getPassword() {
        return this.password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getTelefono() {
        return this.telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return this.email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNombre() {
        return this.nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}

