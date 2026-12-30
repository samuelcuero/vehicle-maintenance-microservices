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
import com.samuelcuero.mototaller.portal.dto.ClienteDTO;
import com.samuelcuero.mototaller.portal.services.ClienteService;
import com.samuelcuero.mototaller.portal.services.ComunicacionMicroservicioException;
import com.samuelcuero.mototaller.portal.services.RegistroDuplicadoException;
import com.samuelcuero.mototaller.portal.services.ReglaNegocioException;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @InitBinder("clienteDto")
    public void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields("clienteId", "fechaCreacion", "fechaActualizacion");
    }

    @GetMapping({"", "/"})
    public String listar(@RequestParam(required = false) String filtro, Model model) {
        model.addAttribute(
                "clientes",
                filtro != null && !filtro.isBlank()
                        ? clienteService.buscar(filtro)
                        : clienteService.listar());
        model.addAttribute("filtro", filtro);
        return "clientes/index";
    }

    @GetMapping("/crear")
    public String crear(Model model) {
        ClienteDTO dto = new ClienteDTO();
        dto.setEstado(Boolean.TRUE);
        model.addAttribute("clienteDto", dto);
        return "clientes/crearCliente";
    }

    @PostMapping("/crear")
    public String guardar(
            @Valid @ModelAttribute("clienteDto") ClienteDTO dto,
            BindingResult resultado,
            RedirectAttributes flash) {
        if (dto.getEstado() == null) {
            dto.setEstado(Boolean.TRUE);
        }
        if (resultado.hasErrors()) {
            return "clientes/crearCliente";
        }
        dto.setClienteId(null);
        try {
            clienteService.guardar(dto);
        } catch (RegistroDuplicadoException ex) {
            resultado.rejectValue(ex.getCampo(), "duplicado", ex.getMessage());
            return "clientes/crearCliente";
        } catch (ReglaNegocioException ex) {
            registrarErrorNegocio(resultado, ex);
            return "clientes/crearCliente";
        } catch (ComunicacionMicroservicioException ex) {
            resultado.reject("comunicacion", ex.getMessage());
            return "clientes/crearCliente";
        }

        flash.addFlashAttribute("mensaje", "Cliente creado correctamente.");
        flash.addFlashAttribute("clase", "success");
        return "redirect:/clientes/";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("clienteDto", clienteService.buscarPorId(id));
        return "clientes/editarCliente";
    }

    @PostMapping("/editar/{id}")
    public String actualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute("clienteDto") ClienteDTO dto,
            BindingResult resultado,
            RedirectAttributes flash) {
        dto.setClienteId(id);
        if (resultado.hasErrors()) {
            return "clientes/editarCliente";
        }
        try {
            clienteService.actualizar(id, dto);
        } catch (RegistroDuplicadoException ex) {
            resultado.rejectValue(ex.getCampo(), "duplicado", ex.getMessage());
            return "clientes/editarCliente";
        } catch (ReglaNegocioException ex) {
            registrarErrorNegocio(resultado, ex);
            return "clientes/editarCliente";
        } catch (ComunicacionMicroservicioException ex) {
            resultado.reject("comunicacion", ex.getMessage());
            return "clientes/editarCliente";
        }

        flash.addFlashAttribute("mensaje", "Cliente actualizado correctamente.");
        flash.addFlashAttribute("clase", "success");
        return "redirect:/clientes/";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        try {
            clienteService.eliminar(id);
            flash.addFlashAttribute("mensaje", "Cliente eliminado correctamente.");
            flash.addFlashAttribute("clase", "success");
        } catch (ReglaNegocioException ex) {
            flash.addFlashAttribute("mensaje", ex.getMessage());
            flash.addFlashAttribute("clase", "warning");
        } catch (ComunicacionMicroservicioException ex) {
            flash.addFlashAttribute("mensaje", ex.getMessage());
            flash.addFlashAttribute("clase", "danger");
        }
        return "redirect:/clientes/";
    }

    private void registrarErrorNegocio(BindingResult resultado, ReglaNegocioException ex) {
        if (ex.getCampo() != null && !ex.getCampo().isBlank()) {
            resultado.rejectValue(ex.getCampo(), "regla", ex.getMessage());
        } else {
            resultado.reject("regla", ex.getMessage());
        }
    }
}
