/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.models.Administrador
 *  com.mantenimiento.mesa_soporte.models.Enums.CategoriaTicket
 *  com.mantenimiento.mesa_soporte.models.Enums.EstadoTicket
 *  com.mantenimiento.mesa_soporte.models.Ticket
 *  com.mantenimiento.mesa_soporte.models.Usuarios
 *  com.mantenimiento.mesa_soporte.repositories.TicketRepository
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package com.mantenimiento.mesa_soporte.repositories;

import com.mantenimiento.mesa_soporte.models.Administrador;
import com.mantenimiento.mesa_soporte.models.Enums.CategoriaTicket;
import com.mantenimiento.mesa_soporte.models.Enums.EstadoTicket;
import com.mantenimiento.mesa_soporte.models.Ticket;
import com.mantenimiento.mesa_soporte.models.Usuarios;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TicketRepository
extends JpaRepository<Ticket, Long> {
    public List<Ticket> findByUsuario(Usuarios var1);

    public List<Ticket> findByEstado(EstadoTicket var1);

    public List<Ticket> findByCategoria(CategoriaTicket var1);

    public List<Ticket> findByUsuarioAndEstado(Usuarios var1, EstadoTicket var2);

    public List<Ticket> findByAdminAsignado(Administrador var1);

    public long countByUsuarioAndEstado(Usuarios var1, EstadoTicket var2);

    public List<Ticket> findByAdminAsignadoIdOrderByFechaCreacionDesc(Long var1);

    public List<Ticket> findAllByOrderByFechaCreacionDesc();

    public List<Ticket> findByEstadoOrderByFechaCreacionDesc(EstadoTicket var1);

    public List<Ticket> findByAdminAsignadoOrderByFechaCreacionDesc(Administrador var1);

    public List<Ticket> findByAdminAsignadoIsNullOrderByFechaCreacionDesc();

    public long countByEstado(EstadoTicket var1);

    public long countByAdminAsignadoIsNull();
}

