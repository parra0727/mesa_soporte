/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.models.Administrador
 *  com.mantenimiento.mesa_soporte.models.HistorialTicket
 *  com.mantenimiento.mesa_soporte.models.Ticket
 *  com.mantenimiento.mesa_soporte.repositories.HistorialTicketRepository
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package com.mantenimiento.mesa_soporte.repositories;

import com.mantenimiento.mesa_soporte.models.Administrador;
import com.mantenimiento.mesa_soporte.models.HistorialTicket;
import com.mantenimiento.mesa_soporte.models.Ticket;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HistorialTicketRepository
extends JpaRepository<HistorialTicket, Long> {
    public List<HistorialTicket> findByTicketOrderByFechaDesc(Ticket var1);

    public List<HistorialTicket> findByTicketIdOrderByFechaDesc(Long var1);

    public List<HistorialTicket> findByAdministradorOrderByFechaDesc(Administrador var1);

    public List<HistorialTicket> findByAccionOrderByFechaDesc(String var1);

    public List<HistorialTicket> findByFechaBetween(LocalDateTime var1, LocalDateTime var2);

    public long countByTicket(Ticket var1);
}

