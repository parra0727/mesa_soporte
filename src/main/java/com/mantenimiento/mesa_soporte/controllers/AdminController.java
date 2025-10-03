/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.controllers.AdminController
 *  com.mantenimiento.mesa_soporte.models.Administrador
 *  com.mantenimiento.mesa_soporte.services.AdministradorService
 *  jakarta.servlet.http.HttpSession
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.stereotype.Controller
 *  org.springframework.ui.Model
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.PathVariable
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.bind.annotation.RequestMapping
 *  org.springframework.web.bind.annotation.RequestParam
 */
package com.mantenimiento.mesa_soporte.controllers;

import com.mantenimiento.mesa_soporte.models.Administrador;
import com.mantenimiento.mesa_soporte.services.AdministradorService;
import jakarta.servlet.http.HttpSession;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping(value={"/admin"})
public class AdminController {
    @Autowired
    private AdministradorService adminService;

    @PostMapping(value={"/login"})
    public String login(@RequestParam String usuario, @RequestParam String password, HttpSession session, Model model) {
        Optional admin = this.adminService.login(usuario, password);
        if (admin.isPresent()) {
            Administrador a = (Administrador)admin.get();
            session.setAttribute("adminId", (Object)a.getId());
            session.setAttribute("adminNombre", (Object)a.getNombre());
            session.setAttribute("tipoUsuario", (Object)"ADMIN");
            return "redirect:/admin/dashboard";
        }
        model.addAttribute("error", (Object)"Credenciales inv\u00e1lidas");
        return "redirect:/?error=admin";
    }

    @GetMapping(value={"/dashboard"})
    public String dashboard(HttpSession session, Model model) {
        if (!this.validarSesionAdmin(session)) {
            return "redirect:/";
        }
        model.addAttribute("nombreAdmin", session.getAttribute("adminNombre"));
        return "admin_dashboard";
    }

    @GetMapping(value={"/tickets"})
    public String tickets(HttpSession session, Model model) {
        if (!this.validarSesionAdmin(session)) {
            return "redirect:/";
        }
        model.addAttribute("nombreAdmin", session.getAttribute("adminNombre"));
        return "admin_tickets";
    }

    @GetMapping(value={"/login"})
    public String loginPage(HttpSession session) {
        if (this.validarSesionAdmin(session)) {
            return "redirect:/admin/dashboard";
        }
        return "admin_login";
    }

    @GetMapping(value={"/ticket/{id}/historial"})
    public String ticketHistorial(@PathVariable Long id, HttpSession session, Model model) {
        if (!this.validarSesionAdmin(session)) {
            return "redirect:/";
        }
        model.addAttribute("nombreAdmin", session.getAttribute("adminNombre"));
        model.addAttribute("ticketId", (Object)id);
        return "admin_ticket_historial";
    }

    @GetMapping(value={"/estadisticas"})
    public String estadisticas(HttpSession session, Model model) {
        if (!this.validarSesionAdmin(session)) {
            return "redirect:/admin/login";
        }
        model.addAttribute("nombreAdmin", session.getAttribute("adminNombre"));
        return "admin_estadisticas";
    }

    @GetMapping(value={"/logout"})
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    private boolean validarSesionAdmin(HttpSession session) {
        Object adminId = session.getAttribute("adminId");
        Object tipoUsuario = session.getAttribute("tipoUsuario");
        return adminId != null && "ADMIN".equals(tipoUsuario);
    }
}

