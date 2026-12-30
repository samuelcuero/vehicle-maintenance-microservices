package com.samuelcuero.mototaller.portal.controllers;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.samuelcuero.mototaller.portal.dto.MecanicoDTO;
import com.samuelcuero.mototaller.portal.services.ComunicacionMicroservicioException;
import com.samuelcuero.mototaller.portal.services.MecanicoService;
import com.samuelcuero.mototaller.portal.services.RegistroDuplicadoException;
import com.samuelcuero.mototaller.portal.services.ReglaNegocioException;

@Controller
@RequestMapping("/mecanicos")
public class MecanicoController {

    private final MecanicoService mecanicoService;

    public MecanicoController(MecanicoService mecanicoService) {
        this.mecanicoService = mecanicoService;
    }

    @InitBinder("mecanicoDto")
    public void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields("mecanicoId", "fechaCreacion", "fechaActualizacion");
    }

    @GetMapping({"", "/"})
    public String listar(@RequestParam(required = false) String filtro, Model model) {
        model.addAttribute(
                "mecanicos",
                filtro != null && !filtro.isBlank()
                        ? mecanicoService.buscar(filtro)
                        : mecanicoService.listar());
        model.addAttribute("filtro", filtro);
        return "mecanicos/index";
    }

    @GetMapping("/crear")
    public String crear(Model model) {
        MecanicoDTO dto = new MecanicoDTO();
        dto.setEstado(Boolean.TRUE);
        model.addAttribute("mecanicoDto", dto);
        return "mecanicos/crearMecanico";
    }

    @PostMapping("/crear")
    public String guardar(
            @Valid @ModelAttribute("mecanicoDto") MecanicoDTO dto,
            BindingResult resultado,
            RedirectAttributes flash) {
        if (dto.getEstado() == null) {
            dto.setEstado(Boolean.TRUE);
        }
        if (resultado.hasErrors()) {
            return "mecanicos/crearMecanico";
        }
        dto.setMecanicoId(null);
        try {
            mecanicoService.guardar(dto);
        } catch (RegistroDuplicadoException ex) {
            resultado.rejectValue(ex.getCampo(), "duplicado", ex.getMessage());
            return "mecanicos/crearMecanico";
        } catch (ReglaNegocioException ex) {
            registrarErrorNegocio(resultado, ex);
            return "mecanicos/crearMecanico";
        } catch (ComunicacionMicroservicioException ex) {
            resultado.reject("comunicacion", ex.getMessage());
            return "mecanicos/crearMecanico";
        }

        flash.addFlashAttribute("mensaje", "Mecánico creado correctamente.");
        flash.addFlashAttribute("clase", "success");
        return "redirect:/mecanicos/";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("mecanicoDto", mecanicoService.buscarPorId(id));
        return "mecanicos/editarMecanico";
    }

    @PostMapping("/editar/{id}")
    public String actualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute("mecanicoDto") MecanicoDTO dto,
            BindingResult resultado,
            RedirectAttributes flash) {
        dto.setMecanicoId(id);
        if (resultado.hasErrors()) {
            return "mecanicos/editarMecanico";
        }
        try {
            mecanicoService.actualizar(id, dto);
        } catch (RegistroDuplicadoException ex) {
            resultado.rejectValue(ex.getCampo(), "duplicado", ex.getMessage());
            return "mecanicos/editarMecanico";
        } catch (ReglaNegocioException ex) {
            registrarErrorNegocio(resultado, ex);
            return "mecanicos/editarMecanico";
        } catch (ComunicacionMicroservicioException ex) {
            resultado.reject("comunicacion", ex.getMessage());
            return "mecanicos/editarMecanico";
        }

        flash.addFlashAttribute("mensaje", "Mecánico actualizado correctamente.");
        flash.addFlashAttribute("clase", "success");
        return "redirect:/mecanicos/";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        try {
            mecanicoService.eliminar(id);
            flash.addFlashAttribute("mensaje", "Mecánico eliminado correctamente.");
            flash.addFlashAttribute("clase", "success");
        } catch (ReglaNegocioException ex) {
            flash.addFlashAttribute("mensaje", ex.getMessage());
            flash.addFlashAttribute("clase", "warning");
        } catch (ComunicacionMicroservicioException ex) {
            flash.addFlashAttribute("mensaje", ex.getMessage());
            flash.addFlashAttribute("clase", "danger");
        }
        return "redirect:/mecanicos/";
    }

    private void registrarErrorNegocio(BindingResult resultado, ReglaNegocioException ex) {
        if (ex.getCampo() != null && !ex.getCampo().isBlank()) {
            resultado.rejectValue(ex.getCampo(), "regla", ex.getMessage());
        } else {
            resultado.reject("regla", ex.getMessage());
        }
    }
}
