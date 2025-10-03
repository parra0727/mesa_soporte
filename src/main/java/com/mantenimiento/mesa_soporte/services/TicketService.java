/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.dto.EstadisticasUsuarioDTO
 *  com.mantenimiento.mesa_soporte.models.Administrador
 *  com.mantenimiento.mesa_soporte.models.Enums.CategoriaTicket
 *  com.mantenimiento.mesa_soporte.models.Enums.EstadoTicket
 *  com.mantenimiento.mesa_soporte.models.Enums.PrioridadTicket
 *  com.mantenimiento.mesa_soporte.models.Ticket
 *  com.mantenimiento.mesa_soporte.models.Usuarios
 *  com.mantenimiento.mesa_soporte.repositories.TicketRepository
 *  com.mantenimiento.mesa_soporte.services.GroqService
 *  com.mantenimiento.mesa_soporte.services.TicketService
 *  com.mantenimiento.mesa_soporte.services.TicketService$EstadisticasTickets
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Service
 */
package com.mantenimiento.mesa_soporte.services;

import com.mantenimiento.mesa_soporte.dto.EstadisticasUsuarioDTO;
import com.mantenimiento.mesa_soporte.models.Administrador;
import com.mantenimiento.mesa_soporte.models.Enums.CategoriaTicket;
import com.mantenimiento.mesa_soporte.models.Enums.EstadoTicket;
import com.mantenimiento.mesa_soporte.models.Enums.PrioridadTicket;
import com.mantenimiento.mesa_soporte.models.Ticket;
import com.mantenimiento.mesa_soporte.models.Usuarios;
import com.mantenimiento.mesa_soporte.repositories.TicketRepository;
import com.mantenimiento.mesa_soporte.services.GroqService;
import com.mantenimiento.mesa_soporte.services.TicketService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TicketService {
    @Autowired
    private TicketRepository ticketRepository;
    @Autowired
    private GroqService groqService;

    public Ticket crearTicket(String titulo, String descripcion, Usuarios usuario) {
        System.out.println("\ud83d\udcdd Creando nuevo ticket...");
        System.out.println("   Usuario: " + usuario.getNombre());
        System.out.println("   T\u00edtulo: " + titulo);
        Ticket ticket = new Ticket(titulo, descripcion, usuario);
        ticket = (Ticket)this.ticketRepository.save((Object)ticket);
        System.out.println("\u2705 Ticket guardado con ID: " + ticket.getId());
        this.clasificarTicketConIA(ticket);
        return ticket;
    }

    private void clasificarTicketConIA(Ticket ticket) {
        try {
            System.out.println("\n\ud83e\udd16 ========== INICIANDO CLASIFICACI\u00d3N CON IA ==========");
            System.out.println("Ticket ID: " + ticket.getId());
            System.out.println("\ud83d\udd0d Enviando a IA para clasificaci\u00f3n...");
            String categoriaStr = this.groqService.clasificarTicket(ticket.getTitulo(), ticket.getDescripcion());
            System.out.println("\ud83d\udccb Categor\u00eda detectada por IA: " + categoriaStr);
            CategoriaTicket categoria = CategoriaTicket.valueOf((String)categoriaStr);
            ticket.setCategoria(categoria);
            System.out.println("\u2699\ufe0f Ajustando prioridad...");
            if (categoria == CategoriaTicket.CASO_3) {
                ticket.setPrioridad(PrioridadTicket.ALTA);
                System.out.println("   \u2192 Prioridad: ALTA (Hardware)");
            } else if (categoria == CategoriaTicket.CASO_2) {
                ticket.setPrioridad(PrioridadTicket.MEDIA);
                System.out.println("   \u2192 Prioridad: MEDIA (Software)");
            } else {
                ticket.setPrioridad(PrioridadTicket.BAJA);
                System.out.println("   \u2192 Prioridad: BAJA (FAQ)");
            }
            System.out.println("\ud83d\udcac Generando respuesta autom\u00e1tica del bot...");
            String respuestaBot = this.groqService.generarRespuestaAutomatica(ticket.getTitulo(), ticket.getDescripcion(), categoriaStr);
            System.out.println("\n\ud83e\udd16 RESPUESTA DEL BOT:");
            System.out.println("\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500");
            System.out.println(respuestaBot);
            System.out.println("\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\n");
            ticket.setFechaActualizacion(LocalDateTime.now());
            this.ticketRepository.save((Object)ticket);
            System.out.println("\u2705 Ticket clasificado y actualizado exitosamente");
            System.out.println("========== FIN CLASIFICACI\u00d3N ==========\n");
        }
        catch (Exception e) {
            System.err.println("\u274c ERROR AL CLASIFICAR TICKET:");
            System.err.println("   Mensaje: " + e.getMessage());
            e.printStackTrace();
            ticket.setCategoria(CategoriaTicket.SIN_CLASIFICAR);
            ticket.setPrioridad(PrioridadTicket.MEDIA);
            this.ticketRepository.save((Object)ticket);
            System.out.println("\u26a0\ufe0f Ticket marcado como SIN_CLASIFICAR para revisi\u00f3n manual");
        }
    }

    public List<Ticket> obtenerTicketsDeUsuario(Usuarios usuario) {
        System.out.println("\ud83d\udccb Obteniendo tickets del usuario: " + usuario.getNombre());
        List tickets = this.ticketRepository.findByUsuario(usuario);
        System.out.println("   Encontrados: " + tickets.size() + " tickets");
        return tickets;
    }

    public List<Ticket> obtenerTodosLosTickets() {
        System.out.println("\ud83d\udccb Obteniendo todos los tickets...");
        List tickets = this.ticketRepository.findAll();
        System.out.println("   Total: " + tickets.size() + " tickets");
        return tickets;
    }

    public Optional<Ticket> obtenerTicketPorId(Long id) {
        System.out.println("\ud83d\udd0d Buscando ticket con ID: " + id);
        Optional ticket = this.ticketRepository.findById((Object)id);
        if (ticket.isPresent()) {
            System.out.println("   \u2705 Ticket encontrado");
        } else {
            System.out.println("   \u274c Ticket no encontrado");
        }
        return ticket;
    }

    public List<Ticket> obtenerTicketsPorEstado(EstadoTicket estado) {
        System.out.println("\ud83d\udccb Obteniendo tickets con estado: " + String.valueOf(estado));
        List tickets = this.ticketRepository.findByEstado(estado);
        System.out.println("   Encontrados: " + tickets.size() + " tickets");
        return tickets;
    }

    public List<Ticket> obtenerTicketsPorCategoria(CategoriaTicket categoria) {
        System.out.println("\ud83d\udccb Obteniendo tickets de categor\u00eda: " + String.valueOf(categoria));
        List tickets = this.ticketRepository.findByCategoria(categoria);
        System.out.println("   Encontrados: " + tickets.size() + " tickets");
        return tickets;
    }

    public List<Ticket> obtenerTicketsDeUsuarioPorEstado(Usuarios usuario, EstadoTicket estado) {
        System.out.println("\ud83d\udccb Obteniendo tickets de " + usuario.getNombre() + " con estado: " + String.valueOf(estado));
        List tickets = this.ticketRepository.findByUsuarioAndEstado(usuario, estado);
        System.out.println("   Encontrados: " + tickets.size() + " tickets");
        return tickets;
    }

    public List<Ticket> obtenerTicketsAsignadosATecnico(Administrador tecnico) {
        System.out.println("\ud83d\udccb Obteniendo tickets asignados al t\u00e9cnico: " + tecnico.getNombre());
        List tickets = this.ticketRepository.findByAdminAsignado(tecnico);
        System.out.println("   Encontrados: " + tickets.size() + " tickets");
        return tickets;
    }

    public long contarTicketsAbiertosPorUsuario(Usuarios usuario) {
        long count = this.ticketRepository.countByUsuarioAndEstado(usuario, EstadoTicket.ABIERTO);
        System.out.println("\ud83d\udcca Usuario " + usuario.getNombre() + " tiene " + count + " tickets abiertos");
        return count;
    }

    public Ticket actualizarEstado(Long ticketId, EstadoTicket nuevoEstado) {
        System.out.println("\ud83d\udd04 Actualizando estado del ticket " + ticketId + " a: " + String.valueOf(nuevoEstado));
        Optional ticketOpt = this.ticketRepository.findById((Object)ticketId);
        if (ticketOpt.isPresent()) {
            Ticket ticket = (Ticket)ticketOpt.get();
            EstadoTicket estadoAnterior = EstadoTicket.valueOf((String)String.valueOf(ticket.getEstado()));
            ticket.setEstado(nuevoEstado);
            ticket.setFechaActualizacion(LocalDateTime.now());
            Ticket ticketActualizado = (Ticket)this.ticketRepository.save((Object)ticket);
            System.out.println("   \u2705 Estado actualizado: " + String.valueOf(estadoAnterior) + " \u2192 " + String.valueOf(nuevoEstado));
            return ticketActualizado;
        }
        System.out.println("   \u274c Ticket no encontrado");
        return null;
    }

    public Ticket asignarTecnico(Long ticketId, Administrador tecnico) {
        System.out.println("\ud83d\udc68\u200d\ud83d\udcbb Asignando t\u00e9cnico al ticket " + ticketId);
        System.out.println("   T\u00e9cnico: " + tecnico.getNombre());
        Optional ticketOpt = this.ticketRepository.findById((Object)ticketId);
        if (ticketOpt.isPresent()) {
            Ticket ticket = (Ticket)ticketOpt.get();
            ticket.setAdmin(tecnico);
            ticket.setEstado(EstadoTicket.EN_PROCESO);
            ticket.setFechaActualizacion(LocalDateTime.now());
            Ticket ticketActualizado = (Ticket)this.ticketRepository.save((Object)ticket);
            System.out.println("   \u2705 T\u00e9cnico asignado exitosamente");
            return ticketActualizado;
        }
        System.out.println("   \u274c Ticket no encontrado");
        return null;
    }

    public Ticket reasignarCategoria(Long ticketId, CategoriaTicket nuevaCategoria) {
        System.out.println("\ud83d\udd04 Reasignando categor\u00eda del ticket " + ticketId + " a: " + String.valueOf(nuevaCategoria));
        Optional ticketOpt = this.ticketRepository.findById((Object)ticketId);
        if (ticketOpt.isPresent()) {
            Ticket ticket = (Ticket)ticketOpt.get();
            CategoriaTicket categoriaAnterior = CategoriaTicket.valueOf((String)String.valueOf(ticket.getCategoria()));
            ticket.setCategoria(nuevaCategoria);
            ticket.setFechaActualizacion(LocalDateTime.now());
            if (nuevaCategoria == CategoriaTicket.CASO_3) {
                ticket.setPrioridad(PrioridadTicket.ALTA);
            } else if (nuevaCategoria == CategoriaTicket.CASO_2) {
                ticket.setPrioridad(PrioridadTicket.MEDIA);
            } else {
                ticket.setPrioridad(PrioridadTicket.BAJA);
            }
            Ticket ticketActualizado = (Ticket)this.ticketRepository.save((Object)ticket);
            System.out.println("   \u2705 Categor\u00eda actualizada: " + String.valueOf(categoriaAnterior) + " \u2192 " + String.valueOf(nuevaCategoria));
            return ticketActualizado;
        }
        System.out.println("   \u274c Ticket no encontrado");
        return null;
    }

    public Ticket cerrarTicket(Long ticketId) {
        System.out.println("\ud83d\udd12 Cerrando ticket " + ticketId);
        Optional ticketOpt = this.ticketRepository.findById((Object)ticketId);
        if (ticketOpt.isPresent()) {
            Ticket ticket = (Ticket)ticketOpt.get();
            ticket.setEstado(EstadoTicket.CERRADO);
            ticket.setFechaActualizacion(LocalDateTime.now());
            Ticket ticketActualizado = (Ticket)this.ticketRepository.save((Object)ticket);
            System.out.println("   \u2705 Ticket cerrado exitosamente");
            return ticketActualizado;
        }
        System.out.println("   \u274c Ticket no encontrado");
        return null;
    }

    public boolean eliminarTicket(Long ticketId) {
        System.out.println("\ud83d\uddd1\ufe0f Eliminando ticket " + ticketId);
        Optional ticketOpt = this.ticketRepository.findById((Object)ticketId);
        if (ticketOpt.isPresent()) {
            this.ticketRepository.deleteById((Object)ticketId);
            System.out.println("   \u2705 Ticket eliminado");
            return true;
        }
        System.out.println("   \u274c Ticket no encontrado");
        return false;
    }

    public EstadisticasTickets obtenerEstadisticas() {
        System.out.println("\ud83d\udcca Generando estad\u00edsticas...");
        List todosLosTickets = this.ticketRepository.findAll();
        long totalTickets = todosLosTickets.size();
        long ticketsAbiertos = todosLosTickets.stream().filter(t -> t.getEstado().equals((Object)EstadoTicket.ABIERTO)).count();
        long ticketsEnProceso = todosLosTickets.stream().filter(t -> t.getEstado().equals((Object)EstadoTicket.EN_PROCESO)).count();
        long ticketsCerrados = todosLosTickets.stream().filter(t -> t.getEstado().equals((Object)EstadoTicket.CERRADO)).count();
        long caso1 = todosLosTickets.stream().filter(t -> t.getCategoria().equals((Object)CategoriaTicket.CASO_1)).count();
        long caso2 = todosLosTickets.stream().filter(t -> t.getCategoria().equals((Object)CategoriaTicket.CASO_2)).count();
        long caso3 = todosLosTickets.stream().filter(t -> t.getCategoria().equals((Object)CategoriaTicket.CASO_3)).count();
        EstadisticasTickets stats = new EstadisticasTickets(totalTickets, ticketsAbiertos, ticketsEnProceso, ticketsCerrados, caso1, caso2, caso3);
        System.out.println("   \ud83d\udcc8 Estad\u00edsticas generadas:");
        System.out.println("      Total: " + totalTickets);
        System.out.println("      Abiertos: " + ticketsAbiertos);
        System.out.println("      En proceso: " + ticketsEnProceso);
        System.out.println("      Cerrados: " + ticketsCerrados);
        return stats;
    }

    public EstadisticasUsuarioDTO obtenerEstadisticasUsuario(Usuarios usuario) {
        List tickets = this.ticketRepository.findByUsuario(usuario);
        EstadisticasUsuarioDTO stats = new EstadisticasUsuarioDTO();
        stats.setTotalTickets((long)tickets.size());
        stats.setTicketsAbiertos(tickets.stream().filter(t -> t.getEstado().equals((Object)EstadoTicket.ABIERTO)).count());
        stats.setTicketsEnProceso(tickets.stream().filter(t -> t.getEstado().equals((Object)EstadoTicket.EN_PROCESO)).count());
        stats.setTicketsCerrados(tickets.stream().filter(t -> t.getEstado().equals((Object)EstadoTicket.CERRADO)).count());
        stats.setTicketsResueltos(tickets.stream().filter(t -> t.getEstado().equals((Object)EstadoTicket.RESUELTO)).count());
        stats.setTicketsCaso1(tickets.stream().filter(t -> t.getCategoria().equals((Object)CategoriaTicket.CASO_1)).count());
        stats.setTicketsCaso2(tickets.stream().filter(t -> t.getCategoria().equals((Object)CategoriaTicket.CASO_2)).count());
        stats.setTicketsCaso3(tickets.stream().filter(t -> t.getCategoria().equals((Object)CategoriaTicket.CASO_3)).count());
        return stats;
    }
}

