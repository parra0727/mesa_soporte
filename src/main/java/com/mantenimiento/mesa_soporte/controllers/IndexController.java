/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.controllers.IndexController
 *  com.mantenimiento.mesa_soporte.dto.LoginUsuarioDTO
 *  com.mantenimiento.mesa_soporte.dto.RegistroUsuarioDTO
 *  org.springframework.stereotype.Controller
 *  org.springframework.ui.Model
 *  org.springframework.web.bind.annotation.GetMapping
 */
package com.mantenimiento.mesa_soporte.controllers;

import com.mantenimiento.mesa_soporte.dto.LoginUsuarioDTO;
import com.mantenimiento.mesa_soporte.dto.RegistroUsuarioDTO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class IndexController {
    @GetMapping(value={"/"})
    public String index(Model model) {
        if (!model.containsAttribute("registroUsuarioDTO")) {
            model.addAttribute("registroUsuarioDTO", (Object)new RegistroUsuarioDTO());
        }
        if (!model.containsAttribute("loginUsuarioDTO")) {
            model.addAttribute("loginUsuarioDTO", (Object)new LoginUsuarioDTO());
        }
        model.addAttribute("success", null);
        model.addAttribute("error", null);
        return "index";
    }
}

