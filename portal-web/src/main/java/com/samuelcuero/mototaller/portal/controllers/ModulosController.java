package com.samuelcuero.mototaller.portal.controllers;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import com.samuelcuero.mototaller.portal.services.DashboardService;

@Controller
public class ModulosController {

    private final DashboardService dashboardService;

    public ModulosController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping({"/modulos", "/modulos/"})
    public String index(@AuthenticationPrincipal UserDetails usuario, Model model) {
        if (usuario != null) {
            model.addAttribute("nombreUsuario", usuario.getUsername());
        }
        model.addAttribute("resumen", dashboardService.obtenerResumen());
        return "modulos/index";
    }
}
