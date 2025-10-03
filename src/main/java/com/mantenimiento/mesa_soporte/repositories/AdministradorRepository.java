/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.models.Administrador
 *  com.mantenimiento.mesa_soporte.repositories.AdministradorRepository
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package com.mantenimiento.mesa_soporte.repositories;

import com.mantenimiento.mesa_soporte.models.Administrador;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdministradorRepository
extends JpaRepository<Administrador, Long> {
    public Optional<Administrador> findByUsuario(String var1);

    public Optional<Administrador> findById(Long var1);

    public Optional<Administrador> findByEmail(String var1);

    public Optional<Administrador> findByUsuarioAndPassword(String var1, String var2);

    public boolean existsByUsuario(String var1);

    public boolean existsByEmail(String var1);

    public List<Administrador> findByActivoTrue();
}

