/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.controllers.PanelController
 *  com.mantenimiento.mesa_soporte.models.Usuarios
 *  jakarta.servlet.http.HttpSession
 *  org.springframework.stereotype.Controller
 *  org.springframework.ui.Model
 *  org.springframework.web.bind.annotation.GetMapping
 *  org.springframework.web.bind.annotation.RequestMapping
 */
package com.mantenimiento.mesa_soporte.controllers;

import com.mantenimiento.mesa_soporte.models.Usuarios;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping(value={"/panel_estudiantes"})
public class PanelController {
    private boolean validarSesion(HttpSession session, Model model) {
        Usuarios usuario = (Usuarios)session.getAttribute("usuario");
        if (usuario == null) {
            model.addAttribute("abrirLogin", (Object)true);
            return false;
        }
        model.addAttribute("nombreUsuario", (Object)usuario.getNombre());
        model.addAttribute("usuarioId", (Object)usuario.getId());
        return true;
    }

    @GetMapping
    public String mostrarPanel(HttpSession session, Model model) {
        if (!this.validarSesion(session, model)) {
            return "index";
        }
        return "panel_estudiantes_home";
    }

    @GetMapping(value={"/nuevo-ticket"})
    public String nuevoTicket(HttpSession session, Model model) {
        if (!this.validarSesion(session, model)) {
            return "redirect:/";
        }
        return "panel_nuevo_ticket";
    }

    @GetMapping(value={"/mis-tickets"})
    public String misTickets(HttpSession session, Model model) {
        if (!this.validarSesion(session, model)) {
            return "redirect:/";
        }
        return "panel_mis_tickets";
    }

    @GetMapping(value={"/faqs"})
    public String faqs(HttpSession session, Model model) {
        if (!this.validarSesion(session, model)) {
            return "redirect:/";
        }
        return "panel_faqs";
    }

    @GetMapping(value={"/stats"})
    public String stats(HttpSession session, Model model) {
        if (!this.validarSesion(session, model)) {
            return "redirect:/";
        }
        return "panel_stats";
    }
}

