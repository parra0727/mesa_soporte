/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.models.Administrador
 *  com.mantenimiento.mesa_soporte.repositories.AdministradorRepository
 *  com.mantenimiento.mesa_soporte.services.AdministradorService
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.mantenimiento.mesa_soporte.services;

import com.mantenimiento.mesa_soporte.models.Administrador;
import com.mantenimiento.mesa_soporte.repositories.AdministradorRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AdministradorService {
    @Autowired
    private AdministradorRepository adminRepository;

    public Optional<Administrador> login(String usuario, String password) {
        Administrador a;
        Optional admin = this.adminRepository.findByUsuarioAndPassword(usuario, password);
        if (admin.isPresent() && (a = (Administrador)admin.get()).getActivo().booleanValue()) {
            a.actualizarUltimoAcceso();
            this.adminRepository.save((Object)a);
            return Optional.of(a);
        }
        return Optional.empty();
    }

    public List<Administrador> obtenerActivos() {
        return this.adminRepository.findByActivoTrue();
    }

    public Optional<Administrador> obtenerPorId(Long id) {
        return this.adminRepository.findById(id);
    }

    public Optional<Administrador> obtenerPorUsuario(String usuario) {
        return this.adminRepository.findByUsuario(usuario);
    }

    public Administrador crear(String usuario, String password, String nombre, String email) {
        if (this.adminRepository.existsByUsuario(usuario)) {
            throw new RuntimeException("El usuario ya existe");
        }
        if (this.adminRepository.existsByEmail(email)) {
            throw new RuntimeException("El email ya existe");
        }
        Administrador admin = new Administrador(usuario, password, nombre, email);
        return (Administrador)this.adminRepository.save((Object)admin);
    }

    public void actualizarUltimoAcceso(Long adminId) {
        Optional admin = this.adminRepository.findById(adminId);
        if (admin.isPresent()) {
            Administrador a = (Administrador)admin.get();
            a.actualizarUltimoAcceso();
            this.adminRepository.save((Object)a);
        }
    }

    public void desactivar(Long adminId) {
        Optional admin = this.adminRepository.findById(adminId);
        if (admin.isPresent()) {
            Administrador a = (Administrador)admin.get();
            a.setActivo(Boolean.valueOf(false));
            this.adminRepository.save((Object)a);
        }
    }

    public boolean existeUsuario(String usuario) {
        return this.adminRepository.existsByUsuario(usuario);
    }
}

