/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.models.Administrador
 *  com.mantenimiento.mesa_soporte.models.Enums.EstadoTicket
 *  com.mantenimiento.mesa_soporte.models.Enums.PrioridadTicket
 *  com.mantenimiento.mesa_soporte.models.HistorialTicket
 *  com.mantenimiento.mesa_soporte.models.Ticket
 *  com.mantenimiento.mesa_soporte.repositories.AdministradorRepository
 *  com.mantenimiento.mesa_soporte.repositories.HistorialTicketRepository
 *  com.mantenimiento.mesa_soporte.repositories.TicketRepository
 *  com.mantenimiento.mesa_soporte.services.AdminTicketService
 *  com.mantenimiento.mesa_soporte.services.AdminTicketService$EstadisticasAdmin
 *  com.mantenimiento.mesa_soporte.services.EmailService
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 *  org.springframework.transaction.annotation.Transactional
 */
package com.mantenimiento.mesa_soporte.services;

import com.mantenimiento.mesa_soporte.models.Administrador;
import com.mantenimiento.mesa_soporte.models.Enums.EstadoTicket;
import com.mantenimiento.mesa_soporte.models.Enums.PrioridadTicket;
import com.mantenimiento.mesa_soporte.models.HistorialTicket;
import com.mantenimiento.mesa_soporte.models.Ticket;
import com.mantenimiento.mesa_soporte.repositories.AdministradorRepository;
import com.mantenimiento.mesa_soporte.repositories.HistorialTicketRepository;
import com.mantenimiento.mesa_soporte.repositories.TicketRepository;
import com.mantenimiento.mesa_soporte.services.AdminTicketService;
import com.mantenimiento.mesa_soporte.services.EmailService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminTicketService {
    @Autowired
    private TicketRepository ticketRepository;
    @Autowired
    private AdministradorRepository adminRepository;
    @Autowired
    private HistorialTicketRepository historialRepository;
    @Autowired
    private EmailService emailService;

    public List<Ticket> obtenerTodos() {
        return this.ticketRepository.findAllByOrderByFechaCreacionDesc();
    }

    public List<Ticket> obtenerPorEstado(String estado) {
        return this.ticketRepository.findByEstadoOrderByFechaCreacionDesc(EstadoTicket.valueOf((String)estado));
    }

    public List<Ticket> obtenerAsignadosA(Long adminId) {
        Optional admin = this.adminRepository.findById(adminId);
        if (admin.isEmpty()) {
            return List.of();
        }
        return this.ticketRepository.findByAdminAsignadoOrderByFechaCreacionDesc((Administrador)admin.get());
    }

    public List<Ticket> obtenerSinAsignar() {
        return this.ticketRepository.findByAdminAsignadoIsNullOrderByFechaCreacionDesc();
    }

    @Transactional
    public Ticket cambiarEstado(Long ticketId, String nuevoEstado, Long adminId, String comentario) {
        Optional ticketOpt = this.ticketRepository.findById((Object)ticketId);
        Optional adminOpt = this.adminRepository.findById(adminId);
        if (ticketOpt.isEmpty() || adminOpt.isEmpty()) {
            throw new RuntimeException("Ticket o Administrador no encontrado");
        }
        Ticket ticket = (Ticket)ticketOpt.get();
        Administrador admin = (Administrador)adminOpt.get();
        String estadoAnterior = String.valueOf(ticket.getEstado());
        ticket.setEstado(EstadoTicket.valueOf((String)nuevoEstado));
        ticket.setFechaActualizacion(LocalDateTime.now());
        if (comentario != null && !comentario.isEmpty()) {
            ticket.setComentarioAdmin(comentario);
        }
        this.ticketRepository.save((Object)ticket);
        HistorialTicket historial = new HistorialTicket(ticket, admin, "ESTADO_CAMBIADO");
        historial.setEstadoAnterior(estadoAnterior);
        historial.setEstadoNuevo(nuevoEstado);
        historial.setComentario(comentario);
        this.historialRepository.save((Object)historial);
        this.emailService.notificarCambioEstado(ticket, estadoAnterior, nuevoEstado);
        return ticket;
    }

    @Transactional
    public Ticket asignarTicket(Long ticketId, Long adminId) {
        Optional ticketOpt = this.ticketRepository.findById((Object)ticketId);
        Optional adminOpt = this.adminRepository.findById(adminId);
        if (ticketOpt.isEmpty() || adminOpt.isEmpty()) {
            throw new RuntimeException("Ticket o Administrador no encontrado");
        }
        Ticket ticket = (Ticket)ticketOpt.get();
        Administrador admin = (Administrador)adminOpt.get();
        ticket.setAdmin(admin);
        ticket.setFechaAsignacion(LocalDateTime.now());
        ticket.setFechaActualizacion(LocalDateTime.now());
        if ("ABIERTO".equals(ticket.getEstado())) {
            ticket.setEstado(EstadoTicket.valueOf((String)"EN_PROCESO"));
        }
        this.ticketRepository.save((Object)ticket);
        HistorialTicket historial = new HistorialTicket(ticket, admin, "ASIGNADO");
        historial.setComentario("Ticket asignado a " + admin.getNombre());
        this.historialRepository.save((Object)historial);
        this.emailService.notificarAsignacion(ticket, admin);
        return ticket;
    }

    @Transactional
    public Ticket agregarComentario(Long ticketId, Long adminId, String comentario) {
        Optional ticketOpt = this.ticketRepository.findById((Object)ticketId);
        Optional adminOpt = this.adminRepository.findById(adminId);
        if (ticketOpt.isEmpty() || adminOpt.isEmpty()) {
            throw new RuntimeException("Ticket o Administrador no encontrado");
        }
        Ticket ticket = (Ticket)ticketOpt.get();
        Administrador admin = (Administrador)adminOpt.get();
        ticket.setComentarioAdmin(comentario);
        ticket.setFechaActualizacion(LocalDateTime.now());
        this.ticketRepository.save((Object)ticket);
        HistorialTicket historial = new HistorialTicket(ticket, admin, "COMENTARIO");
        historial.setComentario(comentario);
        this.historialRepository.save((Object)historial);
        this.emailService.enviarRespuestaAdmin(ticket, comentario);
        return ticket;
    }

    @Transactional
    public Ticket cambiarPrioridad(Long ticketId, String nuevaPrioridad, Long adminId) {
        Optional ticketOpt = this.ticketRepository.findById((Object)ticketId);
        Optional adminOpt = this.adminRepository.findById(adminId);
        if (ticketOpt.isEmpty() || adminOpt.isEmpty()) {
            throw new RuntimeException("Ticket o Administrador no encontrado");
        }
        Ticket ticket = (Ticket)ticketOpt.get();
        Administrador admin = (Administrador)adminOpt.get();
        String prioridadAnterior = String.valueOf(ticket.getPrioridad());
        ticket.setPrioridad(PrioridadTicket.valueOf((String)nuevaPrioridad));
        ticket.setFechaActualizacion(LocalDateTime.now());
        this.ticketRepository.save((Object)ticket);
        HistorialTicket historial = new HistorialTicket(ticket, admin, "PRIORIDAD_CAMBIADA");
        historial.setComentario("Prioridad cambiada de " + prioridadAnterior + " a " + nuevaPrioridad);
        this.historialRepository.save((Object)historial);
        return ticket;
    }

    public List<HistorialTicket> obtenerHistorial(Long ticketId) {
        return this.historialRepository.findByTicketIdOrderByFechaDesc(ticketId);
    }

    public EstadisticasAdmin obtenerEstadisticas() {
        EstadisticasAdmin stats = new EstadisticasAdmin();
        stats.totalTickets = this.ticketRepository.count();
        stats.ticketsAbiertos = this.ticketRepository.countByEstado(EstadoTicket.valueOf((String)"ABIERTO"));
        stats.ticketsEnProceso = this.ticketRepository.countByEstado(EstadoTicket.valueOf((String)"EN_PROCESO"));
        stats.ticketsResueltos = this.ticketRepository.countByEstado(EstadoTicket.valueOf((String)"RESUELTO"));
        stats.ticketsCerrados = this.ticketRepository.countByEstado(EstadoTicket.valueOf((String)"CERRADO"));
        stats.ticketsSinAsignar = this.ticketRepository.countByAdminAsignadoIsNull();
        return stats;
    }
}

