package com.samuelcuero.mototaller.portal.controllers;

import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.samuelcuero.mototaller.portal.dto.RegistroUsuarioDto;
import com.samuelcuero.mototaller.portal.services.RegistroDuplicadoException;
import com.samuelcuero.mototaller.portal.services.UsuarioService;

@Controller
public class RegistroUsuarioController {

    private final UsuarioService usuarioService;

    public RegistroUsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/registro")
    public String formulario(Model model) {
        if (!model.containsAttribute("registroUsuarioDto")) {
            model.addAttribute("registroUsuarioDto", new RegistroUsuarioDto());
        }
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(
            @Valid @ModelAttribute("registroUsuarioDto") RegistroUsuarioDto registro,
            BindingResult resultado,
            RedirectAttributes redirectAttributes) {
        if (resultado.hasErrors()) {
            return "registro";
        }

        try {
            usuarioService.registrar(registro);
        } catch (RegistroDuplicadoException ex) {
            resultado.rejectValue(ex.getCampo(), "duplicado", ex.getMessage());
            return "registro";
        } catch (DataIntegrityViolationException ex) {
            resultado.reject("registro.duplicado", "El login o el correo ya están registrados.");
            return "registro";
        }

        redirectAttributes.addFlashAttribute("registroExitoso", true);
        return "redirect:/registro?exito";
    }
}
