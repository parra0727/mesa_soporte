/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.dto.RegistroUsuarioDTO
 *  com.mantenimiento.mesa_soporte.exceptions.EmailDuplicadoException
 *  com.mantenimiento.mesa_soporte.exceptions.PasswordNoCoincideException
 *  com.mantenimiento.mesa_soporte.exceptions.TelefonoDuplicadoException
 *  com.mantenimiento.mesa_soporte.models.Usuarios
 *  com.mantenimiento.mesa_soporte.repositories.UsuarioRepository
 *  com.mantenimiento.mesa_soporte.services.UsuarioService
 *  com.mantenimiento.mesa_soporte.services.UsuarioServiceImpl
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
 *  org.springframework.stereotype.Service
 */
package com.mantenimiento.mesa_soporte.services;

import com.mantenimiento.mesa_soporte.dto.RegistroUsuarioDTO;
import com.mantenimiento.mesa_soporte.exceptions.EmailDuplicadoException;
import com.mantenimiento.mesa_soporte.exceptions.PasswordNoCoincideException;
import com.mantenimiento.mesa_soporte.exceptions.TelefonoDuplicadoException;
import com.mantenimiento.mesa_soporte.models.Usuarios;
import com.mantenimiento.mesa_soporte.repositories.UsuarioRepository;
import com.mantenimiento.mesa_soporte.services.UsuarioService;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioServiceImpl
implements UsuarioService {
    private final UsuarioRepository usuarioRepository;
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Usuarios registrarUsuario(RegistroUsuarioDTO usuarioDTO) throws EmailDuplicadoException, TelefonoDuplicadoException {
        if (this.usuarioRepository.existsByEmail(usuarioDTO.getEmail())) {
            throw new EmailDuplicadoException("El email ingresado se encuentra en uso!");
        }
        if (this.usuarioRepository.existsByTelefono(usuarioDTO.getTelefono())) {
            throw new TelefonoDuplicadoException("El telefono ingresado se encuentra en uso!");
        }
        if (!usuarioDTO.getPassword().equals(usuarioDTO.getconfirmpassword())) {
            throw new PasswordNoCoincideException("Las contrase\u00f1as no coinciden");
        }
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password_encriptado = encoder.encode((CharSequence)usuarioDTO.getPassword());
        Usuarios usuario = new Usuarios(usuarioDTO.getNombre(), usuarioDTO.getEmail(), usuarioDTO.getTelefono(), usuarioDTO.getCiudad(), password_encriptado);
        return (Usuarios)this.usuarioRepository.save((Object)usuario);
    }

    public Usuarios validarLogin(String email_user, String password) {
        Usuarios usuario;
        Optional optionalUsuario = this.usuarioRepository.findByEmail(email_user);
        if (optionalUsuario.isPresent() && this.passwordEncoder.matches((CharSequence)password, (usuario = (Usuarios)optionalUsuario.get()).getPassword())) {
            return usuario;
        }
        return null;
    }
}

