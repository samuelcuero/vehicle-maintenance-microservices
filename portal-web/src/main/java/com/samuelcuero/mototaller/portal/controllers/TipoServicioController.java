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
import com.samuelcuero.mototaller.portal.dto.TipoServicioDTO;
import com.samuelcuero.mototaller.portal.services.ComunicacionMicroservicioException;
import com.samuelcuero.mototaller.portal.services.RegistroDuplicadoException;
import com.samuelcuero.mototaller.portal.services.ReglaNegocioException;
import com.samuelcuero.mototaller.portal.services.TipoServicioService;

@Controller
@RequestMapping("/tipo-servicios")
public class TipoServicioController {

    private final TipoServicioService tipoServicioService;

    public TipoServicioController(TipoServicioService tipoServicioService) {
        this.tipoServicioService = tipoServicioService;
    }

    @InitBinder("tipoServicioDto")
    public void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields("tipoServicioId", "fechaCreacion", "fechaActualizacion");
    }

    @GetMapping({"", "/"})
    public String listar(@RequestParam(required = false) String filtro, Model model) {
        model.addAttribute(
                "tipoServicios",
                filtro != null && !filtro.isBlank()
                        ? tipoServicioService.buscar(filtro)
                        : tipoServicioService.listar());
        model.addAttribute("filtro", filtro);
        return "tipo-servicios/index";
    }

    @GetMapping("/crear")
    public String crear(Model model) {
        TipoServicioDTO dto = new TipoServicioDTO();
        dto.setEstado(Boolean.TRUE);
        model.addAttribute("tipoServicioDto", dto);
        return "tipo-servicios/crearTipoServicio";
    }

    @PostMapping("/crear")
    public String guardar(
            @Valid @ModelAttribute("tipoServicioDto") TipoServicioDTO dto,
            BindingResult resultado,
            RedirectAttributes flash) {
        if (dto.getEstado() == null) {
            dto.setEstado(Boolean.TRUE);
        }
        if (resultado.hasErrors()) {
            return "tipo-servicios/crearTipoServicio";
        }
        dto.setTipoServicioId(null);
        try {
            tipoServicioService.guardar(dto);
        } catch (RegistroDuplicadoException ex) {
            resultado.rejectValue(ex.getCampo(), "duplicado", ex.getMessage());
            return "tipo-servicios/crearTipoServicio";
        } catch (ReglaNegocioException ex) {
            registrarErrorNegocio(resultado, ex);
            return "tipo-servicios/crearTipoServicio";
        } catch (ComunicacionMicroservicioException ex) {
            resultado.reject("comunicacion", ex.getMessage());
            return "tipo-servicios/crearTipoServicio";
        }

        flash.addFlashAttribute("mensaje", "Tipo de servicio creado correctamente.");
        flash.addFlashAttribute("clase", "success");
        return "redirect:/tipo-servicios/";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("tipoServicioDto", tipoServicioService.buscarPorId(id));
        return "tipo-servicios/editarTipoServicio";
    }

    @PostMapping("/editar/{id}")
    public String actualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute("tipoServicioDto") TipoServicioDTO dto,
            BindingResult resultado,
            RedirectAttributes flash) {
        dto.setTipoServicioId(id);
        if (resultado.hasErrors()) {
            return "tipo-servicios/editarTipoServicio";
        }
        try {
            tipoServicioService.actualizar(id, dto);
        } catch (RegistroDuplicadoException ex) {
            resultado.rejectValue(ex.getCampo(), "duplicado", ex.getMessage());
            return "tipo-servicios/editarTipoServicio";
        } catch (ReglaNegocioException ex) {
            registrarErrorNegocio(resultado, ex);
            return "tipo-servicios/editarTipoServicio";
        } catch (ComunicacionMicroservicioException ex) {
            resultado.reject("comunicacion", ex.getMessage());
            return "tipo-servicios/editarTipoServicio";
        }

        flash.addFlashAttribute("mensaje", "Tipo de servicio actualizado correctamente.");
        flash.addFlashAttribute("clase", "success");
        return "redirect:/tipo-servicios/";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        try {
            tipoServicioService.eliminar(id);
            flash.addFlashAttribute("mensaje", "Tipo de servicio eliminado correctamente.");
            flash.addFlashAttribute("clase", "success");
        } catch (ReglaNegocioException ex) {
            flash.addFlashAttribute("mensaje", ex.getMessage());
            flash.addFlashAttribute("clase", "warning");
        } catch (ComunicacionMicroservicioException ex) {
            flash.addFlashAttribute("mensaje", ex.getMessage());
            flash.addFlashAttribute("clase", "danger");
        }
        return "redirect:/tipo-servicios/";
    }

    private void registrarErrorNegocio(BindingResult resultado, ReglaNegocioException ex) {
        if (ex.getCampo() != null && !ex.getCampo().isBlank()) {
            resultado.rejectValue(ex.getCampo(), "regla", ex.getMessage());
        } else {
            resultado.reject("regla", ex.getMessage());
        }
    }
}
