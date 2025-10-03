/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.models.Usuarios
 *  com.mantenimiento.mesa_soporte.repositories.UsuarioRepository
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package com.mantenimiento.mesa_soporte.repositories;

import com.mantenimiento.mesa_soporte.models.Usuarios;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository
extends JpaRepository<Usuarios, Long> {
    public Optional<Usuarios> findByEmail(String var1);

    public Optional<Usuarios> findByTelefono(String var1);

    public boolean existsByEmail(String var1);

    public boolean existsByTelefono(String var1);
}

