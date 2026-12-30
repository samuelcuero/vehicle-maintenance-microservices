package com.samuelcuero.mototaller.portal.controllers;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PrincipalController {

    @GetMapping("/principal")
    public String principal(@AuthenticationPrincipal UserDetails usuario, Model model) {
        if (usuario != null) {
            model.addAttribute("nombreUsuario", usuario.getUsername());
        }
        return "principal";
    }
}
