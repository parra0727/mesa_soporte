/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.models.NotificacionEmail
 *  com.mantenimiento.mesa_soporte.models.Ticket
 *  com.mantenimiento.mesa_soporte.repositories.NotificacionEmailRepository
 *  org.springframework.data.jpa.repository.JpaRepository
 *  org.springframework.stereotype.Repository
 */
package com.mantenimiento.mesa_soporte.repositories;

import com.mantenimiento.mesa_soporte.models.NotificacionEmail;
import com.mantenimiento.mesa_soporte.models.Ticket;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificacionEmailRepository
extends JpaRepository<NotificacionEmail, Long> {
    public List<NotificacionEmail> findByTicketOrderByFechaCreacionDesc(Ticket var1);

    public List<NotificacionEmail> findByTicketIdOrderByFechaCreacionDesc(Long var1);

    public List<NotificacionEmail> findByEnviadoFalseAndIntentosEnvioLessThan(Integer var1);

    public List<NotificacionEmail> findByDestinatario(String var1);

    public List<NotificacionEmail> findByTipo(String var1);

    public List<NotificacionEmail> findByFechaCreacionBetween(LocalDateTime var1, LocalDateTime var2);

    public long countByEnviado(Boolean var1);

    public long countByTicket(Ticket var1);
}

