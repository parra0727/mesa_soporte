/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.controllers.UsuarioController
 *  com.mantenimiento.mesa_soporte.dto.LoginUsuarioDTO
 *  com.mantenimiento.mesa_soporte.dto.RegistroUsuarioDTO
 *  com.mantenimiento.mesa_soporte.exceptions.EmailDuplicadoException
 *  com.mantenimiento.mesa_soporte.exceptions.PasswordNoCoincideException
 *  com.mantenimiento.mesa_soporte.exceptions.TelefonoDuplicadoException
 *  com.mantenimiento.mesa_soporte.models.Usuarios
 *  com.mantenimiento.mesa_soporte.services.UsuarioService
 *  jakarta.servlet.http.HttpSession
 *  jakarta.validation.Valid
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.stereotype.Controller
 *  org.springframework.ui.Model
 *  org.springframework.validation.BindingResult
 *  org.springframework.web.bind.annotation.ModelAttribute
 *  org.springframework.web.bind.annotation.PostMapping
 *  org.springframework.web.servlet.mvc.support.RedirectAttributes
 */
package com.mantenimiento.mesa_soporte.controllers;

import com.mantenimiento.mesa_soporte.dto.LoginUsuarioDTO;
import com.mantenimiento.mesa_soporte.dto.RegistroUsuarioDTO;
import com.mantenimiento.mesa_soporte.exceptions.EmailDuplicadoException;
import com.mantenimiento.mesa_soporte.exceptions.PasswordNoCoincideException;
import com.mantenimiento.mesa_soporte.exceptions.TelefonoDuplicadoException;
import com.mantenimiento.mesa_soporte.models.Usuarios;
import com.mantenimiento.mesa_soporte.services.UsuarioService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UsuarioController<Usuario> {
    private final UsuarioService usuarioService;
    private static final Logger logger = LoggerFactory.getLogger(UsuarioController.class);

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping(value={"/usuarios/registro"})
    public String registrarUsuario(@Valid @ModelAttribute(value="registroUsuarioDTO") RegistroUsuarioDTO registroUsuarioDTO, BindingResult result, RedirectAttributes attr, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("registroUsuarioDTO", (Object)registroUsuarioDTO);
            model.addAttribute("abrirRegistro", (Object)true);
            return "index";
        }
        try {
            this.usuarioService.registrarUsuario(registroUsuarioDTO);
            attr.addFlashAttribute("success", (Object)"Usuario guardado exitosamente \u2705");
            attr.addFlashAttribute("abrirLogin", (Object)true);
            logger.info("Registro OK para email={}- flash abrirLogin=true", (Object)registroUsuarioDTO.getEmail());
            return "redirect:/";
        }
        catch (EmailDuplicadoException | PasswordNoCoincideException | TelefonoDuplicadoException ex) {
            model.addAttribute("error", (Object)ex.getMessage());
            model.addAttribute("registroUsuarioDTO", (Object)registroUsuarioDTO);
            model.addAttribute("abrirRegistro", (Object)true);
            return "index";
        }
    }

    @PostMapping(value={"/usuarios/login"})
    public String loginUsuario(@Valid @ModelAttribute(value="loginUsuarioDTO") LoginUsuarioDTO loginUsuarioDTO, BindingResult bindingResult, Model model, HttpSession session, RedirectAttributes attr) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("abrirLogin", (Object)true);
            return "index";
        }
        if (!model.containsAttribute("registroUsuarioDTO")) {
            model.addAttribute("registroUsuarioDTO", (Object)new RegistroUsuarioDTO());
        }
        try {
            Usuarios usuario = this.usuarioService.validarLogin(loginUsuarioDTO.getEmail_user(), loginUsuarioDTO.getPassword());
            if (usuario != null) {
                session.setAttribute("usuario", (Object)usuario);
                attr.addFlashAttribute("success", (Object)("Bienvenido " + usuario.getNombre()));
                return "redirect:/panel_estudiantes";
            }
            model.addAttribute("error", (Object)"Usuario o contrase\u00f1a incorrecta");
            model.addAttribute("abrirLogin", (Object)true);
            return "index";
        }
        catch (Exception e) {
            model.addAttribute("error", (Object)e.getMessage());
            model.addAttribute("abrirLogin", (Object)true);
            return "index";
        }
    }
}

