package com.samuelcuero.mototaller.portal.controllers;

import jakarta.validation.Valid;
import java.util.List;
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
import com.samuelcuero.mototaller.portal.dto.VehiculoDTO;
import com.samuelcuero.mototaller.portal.services.ClienteService;
import com.samuelcuero.mototaller.portal.services.ComunicacionMicroservicioException;
import com.samuelcuero.mototaller.portal.services.RegistroDuplicadoException;
import com.samuelcuero.mototaller.portal.services.ReglaNegocioException;
import com.samuelcuero.mototaller.portal.services.VehiculoService;

@Controller
@RequestMapping("/vehiculos")
public class VehiculoController {

    private final VehiculoService vehiculoService;
    private final ClienteService clienteService;

    public VehiculoController(VehiculoService vehiculoService, ClienteService clienteService) {
        this.vehiculoService = vehiculoService;
        this.clienteService = clienteService;
    }

    @InitBinder("vehiculoDto")
    public void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields(
                "vehiculoId", "clienteNombre", "clienteDocumento", "fechaCreacion", "fechaActualizacion");
    }

    @GetMapping({"", "/"})
    public String listar(@RequestParam(required = false) String filtro, Model model) {
        model.addAttribute(
                "vehiculos",
                filtro != null && !filtro.isBlank()
                        ? vehiculoService.buscar(filtro)
                        : vehiculoService.listar());
        model.addAttribute("filtro", filtro);
        return "vehiculos/index";
    }

    @GetMapping("/crear")
    public String crear(Model model) {
        VehiculoDTO dto = new VehiculoDTO();
        dto.setEstado(Boolean.TRUE);
        dto.setKilometrajeActual(0);
        model.addAttribute("vehiculoDto", dto);
        model.addAttribute("clientes", clienteService.listar());
        return "vehiculos/crearVehiculo";
    }

    @PostMapping("/crear")
    public String guardar(
            @Valid @ModelAttribute("vehiculoDto") VehiculoDTO dto,
            BindingResult resultado,
            Model model,
            RedirectAttributes flash) {
        if (dto.getEstado() == null) {
            dto.setEstado(Boolean.TRUE);
        }
        if (resultado.hasErrors()) {
            cargarClientesSeguro(model, resultado);
            return "vehiculos/crearVehiculo";
        }
        dto.setVehiculoId(null);
        try {
            vehiculoService.guardar(dto);
        } catch (RegistroDuplicadoException ex) {
            resultado.rejectValue(ex.getCampo(), "duplicado", ex.getMessage());
            cargarClientesSeguro(model, resultado);
            return "vehiculos/crearVehiculo";
        } catch (ReglaNegocioException ex) {
            registrarErrorNegocio(resultado, ex);
            cargarClientesSeguro(model, resultado);
            return "vehiculos/crearVehiculo";
        } catch (ComunicacionMicroservicioException ex) {
            resultado.reject("comunicacion", ex.getMessage());
            cargarClientesSeguro(model, resultado);
            return "vehiculos/crearVehiculo";
        }

        flash.addFlashAttribute("mensaje", "Vehículo creado correctamente.");
        flash.addFlashAttribute("clase", "success");
        return "redirect:/vehiculos/";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("vehiculoDto", vehiculoService.buscarPorId(id));
        model.addAttribute("clientes", clienteService.listar());
        return "vehiculos/editarVehiculo";
    }

    @PostMapping("/editar/{id}")
    public String actualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute("vehiculoDto") VehiculoDTO dto,
            BindingResult resultado,
            Model model,
            RedirectAttributes flash) {
        dto.setVehiculoId(id);
        if (resultado.hasErrors()) {
            cargarClientesSeguro(model, resultado);
            return "vehiculos/editarVehiculo";
        }
        try {
            vehiculoService.actualizar(id, dto);
        } catch (RegistroDuplicadoException ex) {
            resultado.rejectValue(ex.getCampo(), "duplicado", ex.getMessage());
            cargarClientesSeguro(model, resultado);
            return "vehiculos/editarVehiculo";
        } catch (ReglaNegocioException ex) {
            registrarErrorNegocio(resultado, ex);
            cargarClientesSeguro(model, resultado);
            return "vehiculos/editarVehiculo";
        } catch (ComunicacionMicroservicioException ex) {
            resultado.reject("comunicacion", ex.getMessage());
            cargarClientesSeguro(model, resultado);
            return "vehiculos/editarVehiculo";
        }

        flash.addFlashAttribute("mensaje", "Vehículo actualizado correctamente.");
        flash.addFlashAttribute("clase", "success");
        return "redirect:/vehiculos/";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        try {
            vehiculoService.eliminar(id);
            flash.addFlashAttribute("mensaje", "Vehículo eliminado correctamente.");
            flash.addFlashAttribute("clase", "success");
        } catch (ReglaNegocioException ex) {
            flash.addFlashAttribute("mensaje", ex.getMessage());
            flash.addFlashAttribute("clase", "warning");
        } catch (ComunicacionMicroservicioException ex) {
            flash.addFlashAttribute("mensaje", ex.getMessage());
            flash.addFlashAttribute("clase", "danger");
        }
        return "redirect:/vehiculos/";
    }

    private void cargarClientesSeguro(Model model, BindingResult resultado) {
        try {
            model.addAttribute("clientes", clienteService.listar());
        } catch (ComunicacionMicroservicioException ex) {
            model.addAttribute("clientes", List.of());
            resultado.reject("comunicacion.clientes", ex.getMessage());
        }
    }

    private void registrarErrorNegocio(BindingResult resultado, ReglaNegocioException ex) {
        if (ex.getCampo() != null && !ex.getCampo().isBlank()) {
            resultado.rejectValue(ex.getCampo(), "regla", ex.getMessage());
        } else {
            resultado.reject("regla", ex.getMessage());
        }
    }
}
