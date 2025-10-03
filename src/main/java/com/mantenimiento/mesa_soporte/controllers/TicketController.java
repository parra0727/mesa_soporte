/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.controllers.TicketController
 *  com.mantenimiento.mesa_soporte.controllers.TicketController$ErrorResponse
 *  com.mantenimiento.mesa_soporte.dto.CrearTicketDTO
 *  com.mantenimiento.mesa_soporte.dto.EstadisticasUsuarioDTO
 *  com.mantenimiento.mesa_soporte.dto.TicketResponseDTO
 *  com.mantenimiento.mesa_soporte.models.Administrador
 *  com.mantenimiento.mesa_soporte.models.Enums.CategoriaTicket
 *  com.mantenimiento.mesa_soporte.models.Enums.EstadoTicket
 *  com.mantenimiento.mesa_soporte.models.Ticket
 *  com.mantenimiento.mesa_soporte.models.Usuarios
 *  com.mantenimiento.mesa_soporte.repositories.AdministradorRepository
 *  com.mantenimiento.mesa_soporte.repositories.UsuarioRepository
 *  com.mantenimiento.mesa_soporte.services.TicketService
 *  com.mantenimiento.mesa_soporte.services.TicketService$EstadisticasTickets
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.http.HttpStatus
 *  org.springframework.http.HttpStatusCode
 *  org.springframework.http.ResponseEntity
 *  org.springframework.web.bind.annotation.CrossOrigin
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.PutMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 *  org.springframework.web.bind.annotation.RestController
 */
package com.mantenimiento.mesa_soporte.controllers;

import com.mantenimiento.mesa_soporte.controllers.TicketController;
import com.mantenimiento.mesa_soporte.dto.CrearTicketDTO;
import com.mantenimiento.mesa_soporte.dto.EstadisticasUsuarioDTO;
import com.mantenimiento.mesa_soporte.dto.TicketResponseDTO;
import com.mantenimiento.mesa_soporte.models.Administrador;
import com.mantenimiento.mesa_soporte.models.Enums.CategoriaTicket;
import com.mantenimiento.mesa_soporte.models.Enums.EstadoTicket;
import com.mantenimiento.mesa_soporte.models.Ticket;
import com.mantenimiento.mesa_soporte.models.Usuarios;
import com.mantenimiento.mesa_soporte.repositories.AdministradorRepository;
import com.mantenimiento.mesa_soporte.repositories.UsuarioRepository;
import com.mantenimiento.mesa_soporte.services.TicketService;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/tickets"})
@CrossOrigin(origins={"*"})
public class TicketController {
    @Autowired
    private TicketService ticketService;
    @Autowired
    private AdministradorRepository administradorRepository;
    @Autowired
    private UsuarioRepository usuarioRepository;

    @PostMapping
    public ResponseEntity<?> crearTicket(@RequestBody CrearTicketDTO dto) {
        try {
            System.out.println("\n\ud83c\udfaf ========== NUEVA PETICI\u00d3N: CREAR TICKET ==========");
            System.out.println("\ud83d\udce5 Datos recibidos: " + String.valueOf(dto));
            if (dto.getTitulo() == null || dto.getTitulo().trim().isEmpty()) {
                return ResponseEntity.badRequest().body((Object)new ErrorResponse("El t\u00edtulo es obligatorio"));
            }
            if (dto.getDescripcion() == null || dto.getDescripcion().trim().isEmpty()) {
                return ResponseEntity.badRequest().body((Object)new ErrorResponse("La descripci\u00f3n es obligatoria"));
            }
            if (dto.getUsuarioId() == null) {
                return ResponseEntity.badRequest().body((Object)new ErrorResponse("El ID del usuario es obligatorio"));
            }
            Optional usuarioOpt = this.usuarioRepository.findById((Object)dto.getUsuarioId());
            if (!usuarioOpt.isPresent()) {
                return ResponseEntity.badRequest().body((Object)new ErrorResponse("Usuario no encontrado"));
            }
            Usuarios usuario = (Usuarios)usuarioOpt.get();
            Ticket ticket = this.ticketService.crearTicket(dto.getTitulo(), dto.getDescripcion(), usuario);
            TicketResponseDTO response = new TicketResponseDTO(ticket);
            System.out.println("\u2705 Ticket creado exitosamente: ID=" + ticket.getId());
            System.out.println("========== FIN PETICI\u00d3N ==========\n");
            return ResponseEntity.status((HttpStatusCode)HttpStatus.CREATED).body((Object)response);
        }
        catch (Exception e) {
            System.err.println("\u274c Error al crear ticket: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status((HttpStatusCode)HttpStatus.INTERNAL_SERVER_ERROR).body((Object)new ErrorResponse("Error al crear el ticket: " + e.getMessage()));
        }
    }

    @GetMapping(value={"/usuario/{usuarioId}"})
    public ResponseEntity<?> obtenerTicketsDeUsuario(@PathVariable Long usuarioId) {
        try {
            Optional usuarioOpt = this.usuarioRepository.findById((Object)usuarioId);
            if (!usuarioOpt.isPresent()) {
                return ResponseEntity.badRequest().body((Object)new ErrorResponse("Usuario no encontrado"));
            }
            List tickets = this.ticketService.obtenerTicketsDeUsuario((Usuarios)usuarioOpt.get());
            List response = tickets.stream().map(TicketResponseDTO::new).collect(Collectors.toList());
            return ResponseEntity.ok(response);
        }
        catch (Exception e) {
            return ResponseEntity.status((HttpStatusCode)HttpStatus.INTERNAL_SERVER_ERROR).body((Object)new ErrorResponse("Error al obtener tickets: " + e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> obtenerTodosLosTickets() {
        try {
            List tickets = this.ticketService.obtenerTodosLosTickets();
            List response = tickets.stream().map(TicketResponseDTO::new).collect(Collectors.toList());
            return ResponseEntity.ok(response);
        }
        catch (Exception e) {
            return ResponseEntity.status((HttpStatusCode)HttpStatus.INTERNAL_SERVER_ERROR).body((Object)new ErrorResponse("Error al obtener tickets: " + e.getMessage()));
        }
    }

    @GetMapping(value={"/{id}"})
    public ResponseEntity<?> obtenerTicketPorId(@PathVariable Long id) {
        try {
            Optional ticketOpt = this.ticketService.obtenerTicketPorId(id);
            if (!ticketOpt.isPresent()) {
                return ResponseEntity.status((HttpStatusCode)HttpStatus.NOT_FOUND).body((Object)new ErrorResponse("Ticket no encontrado"));
            }
            TicketResponseDTO response = new TicketResponseDTO((Ticket)ticketOpt.get());
            return ResponseEntity.ok((Object)response);
        }
        catch (Exception e) {
            return ResponseEntity.status((HttpStatusCode)HttpStatus.INTERNAL_SERVER_ERROR).body((Object)new ErrorResponse("Error al obtener ticket: " + e.getMessage()));
        }
    }

    @GetMapping(value={"/estado/{estado}"})
    public ResponseEntity<?> obtenerTicketsPorEstado(@PathVariable String estado) {
        try {
            EstadoTicket estadoEnum = EstadoTicket.valueOf((String)estado.toUpperCase());
            List tickets = this.ticketService.obtenerTicketsPorEstado(estadoEnum);
            List response = tickets.stream().map(TicketResponseDTO::new).collect(Collectors.toList());
            return ResponseEntity.ok(response);
        }
        catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body((Object)new ErrorResponse("Estado inv\u00e1lido. Valores: ABIERTO, EN_PROCESO, ESPERANDO_USUARIO, RESUELTO, CERRADO"));
        }
        catch (Exception e) {
            return ResponseEntity.status((HttpStatusCode)HttpStatus.INTERNAL_SERVER_ERROR).body((Object)new ErrorResponse("Error al obtener tickets: " + e.getMessage()));
        }
    }

    @GetMapping(value={"/categoria/{categoria}"})
    public ResponseEntity<?> obtenerTicketsPorCategoria(@PathVariable String categoria) {
        try {
            CategoriaTicket categoriaEnum = CategoriaTicket.valueOf((String)categoria.toUpperCase());
            List tickets = this.ticketService.obtenerTicketsPorCategoria(categoriaEnum);
            List response = tickets.stream().map(TicketResponseDTO::new).collect(Collectors.toList());
            return ResponseEntity.ok(response);
        }
        catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body((Object)new ErrorResponse("Categor\u00eda inv\u00e1lida. Valores: CASO_1, CASO_2, CASO_3, SIN_CLASIFICAR"));
        }
        catch (Exception e) {
            return ResponseEntity.status((HttpStatusCode)HttpStatus.INTERNAL_SERVER_ERROR).body((Object)new ErrorResponse("Error al obtener tickets: " + e.getMessage()));
        }
    }

    @PutMapping(value={"/{id}/estado"})
    public ResponseEntity<?> actualizarEstado(@PathVariable Long id, @RequestParam String estado) {
        try {
            EstadoTicket estadoEnum = EstadoTicket.valueOf((String)estado.toUpperCase());
            Ticket ticket = this.ticketService.actualizarEstado(id, estadoEnum);
            if (ticket == null) {
                return ResponseEntity.status((HttpStatusCode)HttpStatus.NOT_FOUND).body((Object)new ErrorResponse("Ticket no encontrado"));
            }
            TicketResponseDTO response = new TicketResponseDTO(ticket);
            return ResponseEntity.ok((Object)response);
        }
        catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body((Object)new ErrorResponse("Estado inv\u00e1lido"));
        }
        catch (Exception e) {
            return ResponseEntity.status((HttpStatusCode)HttpStatus.INTERNAL_SERVER_ERROR).body((Object)new ErrorResponse("Error al actualizar estado: " + e.getMessage()));
        }
    }

    @PutMapping(value={"/{id}/asignar-tecnico"})
    public ResponseEntity<?> asignarTecnico(@PathVariable Long id, @RequestParam Long tecnicoId) {
        try {
            Optional tecnicoOpt = this.administradorRepository.findById(tecnicoId);
            if (!tecnicoOpt.isPresent()) {
                return ResponseEntity.badRequest().body((Object)new ErrorResponse("T\u00e9cnico no encontrado"));
            }
            Ticket ticket = this.ticketService.asignarTecnico(id, (Administrador)tecnicoOpt.get());
            if (ticket == null) {
                return ResponseEntity.status((HttpStatusCode)HttpStatus.NOT_FOUND).body((Object)new ErrorResponse("Ticket no encontrado"));
            }
            TicketResponseDTO response = new TicketResponseDTO(ticket);
            return ResponseEntity.ok((Object)response);
        }
        catch (Exception e) {
            return ResponseEntity.status((HttpStatusCode)HttpStatus.INTERNAL_SERVER_ERROR).body((Object)new ErrorResponse("Error al asignar t\u00e9cnico: " + e.getMessage()));
        }
    }

    @PutMapping(value={"/{id}/cerrar"})
    public ResponseEntity<?> cerrarTicket(@PathVariable Long id) {
        try {
            Ticket ticket = this.ticketService.cerrarTicket(id);
            if (ticket == null) {
                return ResponseEntity.status((HttpStatusCode)HttpStatus.NOT_FOUND).body((Object)new ErrorResponse("Ticket no encontrado"));
            }
            TicketResponseDTO response = new TicketResponseDTO(ticket);
            return ResponseEntity.ok((Object)response);
        }
        catch (Exception e) {
            return ResponseEntity.status((HttpStatusCode)HttpStatus.INTERNAL_SERVER_ERROR).body((Object)new ErrorResponse("Error al cerrar ticket: " + e.getMessage()));
        }
    }

    @GetMapping(value={"/estadisticas/general"})
    public ResponseEntity<?> obtenerEstadisticas() {
        try {
            TicketService.EstadisticasTickets stats = this.ticketService.obtenerEstadisticas();
            return ResponseEntity.ok((Object)stats);
        }
        catch (Exception e) {
            return ResponseEntity.status((HttpStatusCode)HttpStatus.INTERNAL_SERVER_ERROR).body((Object)new ErrorResponse("Error al obtener estad\u00edsticas: " + e.getMessage()));
        }
    }

    @GetMapping(value={"/estadisticas/usuario/{usuarioId}"})
    public ResponseEntity<?> obtenerEstadisticasUsuario(@PathVariable Long usuarioId) {
        try {
            Optional usuarioOpt = this.usuarioRepository.findById((Object)usuarioId);
            if (!usuarioOpt.isPresent()) {
                return ResponseEntity.badRequest().body((Object)new ErrorResponse("Usuario no encontrado"));
            }
            EstadisticasUsuarioDTO stats = this.ticketService.obtenerEstadisticasUsuario((Usuarios)usuarioOpt.get());
            return ResponseEntity.ok((Object)stats);
        }
        catch (Exception e) {
            return ResponseEntity.status((HttpStatusCode)HttpStatus.INTERNAL_SERVER_ERROR).body((Object)new ErrorResponse("Error al obtener estad\u00edsticas: " + e.getMessage()));
        }
    }
}

