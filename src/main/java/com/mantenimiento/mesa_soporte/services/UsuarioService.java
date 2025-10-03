/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.dto.RegistroUsuarioDTO
 *  com.mantenimiento.mesa_soporte.exceptions.EmailDuplicadoException
 *  com.mantenimiento.mesa_soporte.exceptions.TelefonoDuplicadoException
 *  com.mantenimiento.mesa_soporte.models.Usuarios
 *  com.mantenimiento.mesa_soporte.services.UsuarioService
 */
package com.mantenimiento.mesa_soporte.services;

import com.mantenimiento.mesa_soporte.dto.RegistroUsuarioDTO;
import com.mantenimiento.mesa_soporte.exceptions.EmailDuplicadoException;
import com.mantenimiento.mesa_soporte.exceptions.TelefonoDuplicadoException;
import com.mantenimiento.mesa_soporte.models.Usuarios;

public interface UsuarioService {
    public Usuarios registrarUsuario(RegistroUsuarioDTO var1) throws EmailDuplicadoException, TelefonoDuplicadoException;

    public Usuarios validarLogin(String var1, String var2);
}

