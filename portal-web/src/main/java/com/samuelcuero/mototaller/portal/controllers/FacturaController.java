package com.samuelcuero.mototaller.portal.controllers;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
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
import com.samuelcuero.mototaller.portal.dto.DetalleFacturaDTO;
import com.samuelcuero.mototaller.portal.dto.FacturaDTO;
import com.samuelcuero.mototaller.portal.services.ClienteService;
import com.samuelcuero.mototaller.portal.services.ComunicacionMicroservicioException;
import com.samuelcuero.mototaller.portal.services.FacturaService;
import com.samuelcuero.mototaller.portal.services.MecanicoService;
import com.samuelcuero.mototaller.portal.services.ProductoService;
import com.samuelcuero.mototaller.portal.services.RegistroDuplicadoException;
import com.samuelcuero.mototaller.portal.services.ReglaNegocioException;
import com.samuelcuero.mototaller.portal.services.TipoServicioService;
import com.samuelcuero.mototaller.portal.services.VehiculoService;

@Controller
@RequestMapping("/facturas")
public class FacturaController {

    private final FacturaService facturaService;
    private final ClienteService clienteService;
    private final VehiculoService vehiculoService;
    private final MecanicoService mecanicoService;
    private final ProductoService productoService;
    private final TipoServicioService tipoServicioService;

    public FacturaController(
            FacturaService facturaService,
            ClienteService clienteService,
            VehiculoService vehiculoService,
            MecanicoService mecanicoService,
            ProductoService productoService,
            TipoServicioService tipoServicioService) {
        this.facturaService = facturaService;
        this.clienteService = clienteService;
        this.vehiculoService = vehiculoService;
        this.mecanicoService = mecanicoService;
        this.productoService = productoService;
        this.tipoServicioService = tipoServicioService;
    }

    @InitBinder("facturaDto")
    public void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields(
                "facturaId",
                "subtotal",
                "iva",
                "total",
                "inventarioSincronizado",
                "estadoSincronizacion",
                "detalleSincronizacion",
                "fechaCreacion",
                "fechaActualizacion");
    }

    @GetMapping({"", "/"})
    public String listar(@RequestParam(required = false) String filtro, Model model) {
        model.addAttribute(
                "facturas",
                filtro != null && !filtro.isBlank()
                        ? facturaService.buscar(filtro)
                        : facturaService.listar());
        model.addAttribute("filtro", filtro);
        return "facturas/index";
    }

    @GetMapping("/crear")
    public String crear(Model model) {
        FacturaDTO dto = new FacturaDTO();
        dto.setFechaFactura(LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES));
        dto.setEstado("REGISTRADA");
        asegurarAlMenosUnaFila(dto);
        model.addAttribute("facturaDto", dto);
        cargarCatalogosEstricto(model);
        return "facturas/crearFactura";
    }

    @PostMapping("/crear")
    public String guardar(
            @Valid @ModelAttribute("facturaDto") FacturaDTO dto,
            BindingResult resultado,
            Model model,
            RedirectAttributes flash) {
        if (resultado.hasErrors()) {
            asegurarAlMenosUnaFila(dto);
            cargarCatalogosTolerante(model, resultado);
            return "facturas/crearFactura";
        }
        dto.setFacturaId(null);
        FacturaDTO guardada;
        try {
            guardada = facturaService.guardar(dto);
        } catch (RegistroDuplicadoException ex) {
            resultado.rejectValue(ex.getCampo(), "duplicado", ex.getMessage());
            asegurarAlMenosUnaFila(dto);
            cargarCatalogosTolerante(model, resultado);
            return "facturas/crearFactura";
        } catch (ReglaNegocioException ex) {
            registrarErrorNegocio(resultado, ex);
            asegurarAlMenosUnaFila(dto);
            cargarCatalogosTolerante(model, resultado);
            return "facturas/crearFactura";
        } catch (ComunicacionMicroservicioException ex) {
            resultado.reject("comunicacion", ex.getMessage());
            asegurarAlMenosUnaFila(dto);
            cargarCatalogosTolerante(model, resultado);
            return "facturas/crearFactura";
        }

        if ("PENDIENTE_SINCRONIZACION".equals(guardada.getEstadoSincronizacion())) {
            flash.addFlashAttribute(
                    "mensaje",
                    "Factura registrada, pero quedó pendiente sincronizar inventario y/o kilometraje.");
            flash.addFlashAttribute("clase", "warning");
        } else {
            flash.addFlashAttribute("mensaje", "Factura registrada correctamente.");
            flash.addFlashAttribute("clase", "success");
        }
        return "redirect:/facturas/" + guardada.getFacturaId();
    }

    @GetMapping("/{id}")
    public String ver(@PathVariable Long id, Model model) {
        model.addAttribute("factura", facturaService.buscarPorId(id));
        return "facturas/verFactura";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        FacturaDTO dto = facturaService.buscarPorId(id);
        if (dto.getFechaFactura() != null) {
            dto.setFechaFactura(dto.getFechaFactura().truncatedTo(ChronoUnit.MINUTES));
        }
        asegurarAlMenosUnaFila(dto);
        model.addAttribute("facturaDto", dto);
        cargarCatalogosEstricto(model);
        return "facturas/editarFactura";
    }

    @PostMapping("/editar/{id}")
    public String actualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute("facturaDto") FacturaDTO dto,
            BindingResult resultado,
            Model model,
            RedirectAttributes flash) {
        dto.setFacturaId(id);
        if (resultado.hasErrors()) {
            asegurarAlMenosUnaFila(dto);
            cargarCatalogosTolerante(model, resultado);
            return "facturas/editarFactura";
        }
        FacturaDTO actualizada;
        try {
            actualizada = facturaService.actualizar(id, dto);
        } catch (RegistroDuplicadoException ex) {
            resultado.rejectValue(ex.getCampo(), "duplicado", ex.getMessage());
            asegurarAlMenosUnaFila(dto);
            cargarCatalogosTolerante(model, resultado);
            return "facturas/editarFactura";
        } catch (ReglaNegocioException ex) {
            registrarErrorNegocio(resultado, ex);
            asegurarAlMenosUnaFila(dto);
            cargarCatalogosTolerante(model, resultado);
            return "facturas/editarFactura";
        } catch (ComunicacionMicroservicioException ex) {
            resultado.reject("comunicacion", ex.getMessage());
            asegurarAlMenosUnaFila(dto);
            cargarCatalogosTolerante(model, resultado);
            return "facturas/editarFactura";
        }

        if ("PENDIENTE_SINCRONIZACION".equals(actualizada.getEstadoSincronizacion())) {
            flash.addFlashAttribute(
                    "mensaje",
                    "Factura actualizada, pero quedó pendiente sincronizar inventario y/o kilometraje.");
            flash.addFlashAttribute("clase", "warning");
        } else {
            flash.addFlashAttribute("mensaje", "Factura actualizada correctamente.");
            flash.addFlashAttribute("clase", "success");
        }
        return "redirect:/facturas/" + actualizada.getFacturaId();
    }

    @PostMapping("/{id}/sincronizar-kilometraje")
    public String sincronizarKilometraje(@PathVariable Long id, RedirectAttributes flash) {
        try {
            facturaService.reintentarSincronizacion(id);
            flash.addFlashAttribute(
                    "mensaje",
                    "Sincronización completada correctamente (inventario y/o kilometraje).");
            flash.addFlashAttribute("clase", "success");
        } catch (ReglaNegocioException | ComunicacionMicroservicioException ex) {
            flash.addFlashAttribute("mensaje", ex.getMessage());
            flash.addFlashAttribute("clase", "warning");
        }
        return "redirect:/facturas/" + id;
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        try {
            facturaService.eliminar(id);
            flash.addFlashAttribute("mensaje", "Factura eliminada correctamente.");
            flash.addFlashAttribute("clase", "success");
        } catch (ComunicacionMicroservicioException ex) {
            flash.addFlashAttribute("mensaje", ex.getMessage());
            flash.addFlashAttribute("clase", "danger");
        }
        return "redirect:/facturas/";
    }

    private void cargarCatalogosEstricto(Model model) {
        model.addAttribute("clientes", clienteService.listar());
        model.addAttribute("vehiculos", vehiculoService.listar());
        model.addAttribute("mecanicos", mecanicoService.listar());
        model.addAttribute("productos", productoService.listar());
        model.addAttribute("tipoServicios", tipoServicioService.listar());
    }

    private void cargarCatalogosTolerante(Model model, BindingResult resultado) {
        try {
            model.addAttribute("clientes", clienteService.listar());
            model.addAttribute("vehiculos", vehiculoService.listar());
        } catch (ComunicacionMicroservicioException ex) {
            model.addAttribute("clientes", List.of());
            model.addAttribute("vehiculos", List.of());
            resultado.reject("comunicacion.clientes", ex.getMessage());
        }
        try {
            model.addAttribute("mecanicos", mecanicoService.listar());
        } catch (ComunicacionMicroservicioException ex) {
            model.addAttribute("mecanicos", List.of());
            resultado.reject("comunicacion.mecanicos", ex.getMessage());
        }
        try {
            model.addAttribute("productos", productoService.listar());
            model.addAttribute("tipoServicios", tipoServicioService.listar());
        } catch (ComunicacionMicroservicioException ex) {
            model.addAttribute("productos", List.of());
            model.addAttribute("tipoServicios", List.of());
            resultado.reject("comunicacion.catalogo", ex.getMessage());
        }
    }

    private void asegurarAlMenosUnaFila(FacturaDTO dto) {
        if (dto.getDetalles() == null || dto.getDetalles().isEmpty()) {
            DetalleFacturaDTO inicial = new DetalleFacturaDTO();
            inicial.setTipoItem("SERVICIO");
            inicial.setCantidad(BigDecimal.ONE);
            dto.getDetalles().add(inicial);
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
