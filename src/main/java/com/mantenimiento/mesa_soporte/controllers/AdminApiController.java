/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.controllers.AdminApiController
 *  com.mantenimiento.mesa_soporte.models.Ticket
 *  com.mantenimiento.mesa_soporte.services.AdminTicketService
 *  com.mantenimiento.mesa_soporte.services.AdministradorService
 *  jakarta.servlet.http.HttpSession
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.http.ResponseEntity
 *  org.springframework.ui.Model
 *  org.springframework.web.bind.annotation.CrossOrigin
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.PutMapping
 *  org.springframework.web.bind.annotation.RequestBody
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RestController
 */
package com.mantenimiento.mesa_soporte.controllers;

import com.mantenimiento.mesa_soporte.models.Ticket;
import com.mantenimiento.mesa_soporte.services.AdminTicketService;
import com.mantenimiento.mesa_soporte.services.AdministradorService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value={"/api/admin"})
@CrossOrigin(origins={"*"})
public class AdminApiController {
    @Autowired
    private AdminTicketService adminTicketService;
    @Autowired
    private AdministradorService adminService;

    @GetMapping(value={"/tickets"})
    public ResponseEntity<?> obtenerTodosTickets(HttpSession session) {
        if (!this.validarSesionAdmin(session)) {
            return ResponseEntity.status((int)401).body(Map.of("error", "No autorizado"));
        }
        List tickets = this.adminTicketService.obtenerTodos();
        return ResponseEntity.ok((Object)tickets);
    }

    @GetMapping(value={"/tickets/estado/{estado}"})
    public ResponseEntity<?> obtenerPorEstado(@PathVariable String estado, HttpSession session) {
        if (!this.validarSesionAdmin(session)) {
            return ResponseEntity.status((int)401).body(Map.of("error", "No autorizado"));
        }
        List tickets = this.adminTicketService.obtenerPorEstado(estado);
        return ResponseEntity.ok((Object)tickets);
    }

    @GetMapping(value={"/tickets/mis-tickets"})
    public ResponseEntity<?> obtenerMisTickets(HttpSession session) {
        if (!this.validarSesionAdmin(session)) {
            return ResponseEntity.status((int)401).body(Map.of("error", "No autorizado"));
        }
        Long adminId = (Long)session.getAttribute("adminId");
        List tickets = this.adminTicketService.obtenerAsignadosA(adminId);
        return ResponseEntity.ok((Object)tickets);
    }

    @GetMapping(value={"/tickets/sin-asignar"})
    public ResponseEntity<?> obtenerSinAsignar(HttpSession session) {
        if (!this.validarSesionAdmin(session)) {
            return ResponseEntity.status((int)401).body(Map.of("error", "No autorizado"));
        }
        List tickets = this.adminTicketService.obtenerSinAsignar();
        return ResponseEntity.ok((Object)tickets);
    }

    @PutMapping(value={"/tickets/{id}/estado"})
    public ResponseEntity<?> cambiarEstado(@PathVariable Long id, @RequestBody Map<String, String> request, HttpSession session) {
        if (!this.validarSesionAdmin(session)) {
            return ResponseEntity.status((int)401).body(Map.of("error", "No autorizado"));
        }
        try {
            String nuevoEstado = request.get("estado");
            String comentario = request.get("comentario");
            Long adminId = (Long)session.getAttribute("adminId");
            if (nuevoEstado == null || nuevoEstado.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Estado requerido"));
            }
            Ticket ticket = this.adminTicketService.cambiarEstado(id, nuevoEstado, adminId, comentario);
            return ResponseEntity.ok((Object)ticket);
        }
        catch (Exception e) {
            return ResponseEntity.status((int)500).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping(value={"/tickets/{id}/asignar"})
    public ResponseEntity<?> asignarTicket(@PathVariable Long id, @RequestBody Map<String, Long> request, HttpSession session) {
        if (!this.validarSesionAdmin(session)) {
            return ResponseEntity.status((int)401).body(Map.of("error", "No autorizado"));
        }
        try {
            Long adminId = request.get("adminId");
            if (adminId == null) {
                adminId = (Long)session.getAttribute("adminId");
            }
            Ticket ticket = this.adminTicketService.asignarTicket(id, adminId);
            return ResponseEntity.ok((Object)ticket);
        }
        catch (Exception e) {
            return ResponseEntity.status((int)500).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping(value={"/tickets/{id}/tomar"})
    public ResponseEntity<?> tomarTicket(@PathVariable Long id, HttpSession session) {
        if (!this.validarSesionAdmin(session)) {
            return ResponseEntity.status((int)401).body(Map.of("error", "No autorizado"));
        }
        try {
            Long adminId = (Long)session.getAttribute("adminId");
            Ticket ticket = this.adminTicketService.asignarTicket(id, adminId);
            return ResponseEntity.ok((Object)ticket);
        }
        catch (Exception e) {
            return ResponseEntity.status((int)500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping(value={"/tickets/{id}/comentario"})
    public ResponseEntity<?> agregarComentario(@PathVariable Long id, @RequestBody Map<String, String> request, HttpSession session) {
        if (!this.validarSesionAdmin(session)) {
            return ResponseEntity.status((int)401).body(Map.of("error", "No autorizado"));
        }
        try {
            String comentario = request.get("comentario");
            Long adminId = (Long)session.getAttribute("adminId");
            if (comentario == null || comentario.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Comentario requerido"));
            }
            Ticket ticket = this.adminTicketService.agregarComentario(id, adminId, comentario);
            return ResponseEntity.ok((Object)ticket);
        }
        catch (Exception e) {
            return ResponseEntity.status((int)500).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping(value={"/tickets/{id}/prioridad"})
    public ResponseEntity<?> cambiarPrioridad(@PathVariable Long id, @RequestBody Map<String, String> request, HttpSession session) {
        if (!this.validarSesionAdmin(session)) {
            return ResponseEntity.status((int)401).body(Map.of("error", "No autorizado"));
        }
        try {
            String prioridad = request.get("prioridad");
            Long adminId = (Long)session.getAttribute("adminId");
            if (prioridad == null || prioridad.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Prioridad requerida"));
            }
            Ticket ticket = this.adminTicketService.cambiarPrioridad(id, prioridad, adminId);
            return ResponseEntity.ok((Object)ticket);
        }
        catch (Exception e) {
            return ResponseEntity.status((int)500).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping(value={"/tickets/{id}/historial"})
    public ResponseEntity<?> obtenerHistorial(@PathVariable Long id, HttpSession session) {
        if (!this.validarSesionAdmin(session)) {
            return ResponseEntity.status((int)401).body(Map.of("error", "No autorizado"));
        }
        List historial = this.adminTicketService.obtenerHistorial(id);
        return ResponseEntity.ok((Object)historial);
    }

    @GetMapping(value={"/estadisticas"})
    public String estadisticas(HttpSession session, Model model) {
        if (!this.validarSesionAdmin(session)) {
            return "redirect:/admin/login";
        }
        model.addAttribute("nombreAdmin", session.getAttribute("adminNombre"));
        return "admin_estadisticas";
    }

    @GetMapping(value={"/administradores"})
    public ResponseEntity<?> obtenerAdministradores(HttpSession session) {
        if (!this.validarSesionAdmin(session)) {
            return ResponseEntity.status((int)401).body(Map.of("error", "No autorizado"));
        }
        List admins = this.adminService.obtenerActivos();
        return ResponseEntity.ok((Object)admins);
    }

    private boolean validarSesionAdmin(HttpSession session) {
        Object adminId = session.getAttribute("adminId");
        Object tipoUsuario = session.getAttribute("tipoUsuario");
        return adminId != null && "ADMIN".equals(tipoUsuario);
    }
}

