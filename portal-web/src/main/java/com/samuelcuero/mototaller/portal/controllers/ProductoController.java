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
import com.samuelcuero.mototaller.portal.dto.ProductoDTO;
import com.samuelcuero.mototaller.portal.services.ComunicacionMicroservicioException;
import com.samuelcuero.mototaller.portal.services.ProductoService;
import com.samuelcuero.mototaller.portal.services.RegistroDuplicadoException;
import com.samuelcuero.mototaller.portal.services.ReglaNegocioException;

@Controller
@RequestMapping("/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @InitBinder("productoDto")
    public void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields("productoId", "fechaCreacion");
    }

    @GetMapping({"", "/"})
    public String listar(@RequestParam(required = false) String filtro, Model model) {
        model.addAttribute(
                "productos",
                filtro != null && !filtro.isBlank()
                        ? productoService.buscar(filtro)
                        : productoService.listar());
        model.addAttribute("filtro", filtro);
        return "productos/index";
    }

    @GetMapping("/crear")
    public String crear(Model model) {
        ProductoDTO dto = new ProductoDTO();
        dto.setEstado("ACTIVO");
        dto.setCategoria("Repuestos");
        dto.setUnidadMedida("UNIDAD");
        dto.setUbicacionAlmacen("Bodega Principal");
        dto.setStockActual(0.0);
        model.addAttribute("productoDto", dto);
        return "productos/crearProducto";
    }

    @PostMapping("/crear")
    public String guardar(
            @Valid @ModelAttribute("productoDto") ProductoDTO dto,
            BindingResult resultado,
            RedirectAttributes flash) {
        if (dto.getEstado() == null || dto.getEstado().isBlank()) {
            dto.setEstado("ACTIVO");
        }
        if (resultado.hasErrors()) {
            return "productos/crearProducto";
        }
        dto.setProductoId(null);
        try {
            productoService.guardar(dto);
        } catch (RegistroDuplicadoException ex) {
            resultado.rejectValue(ex.getCampo(), "duplicado", ex.getMessage());
            return "productos/crearProducto";
        } catch (ReglaNegocioException ex) {
            registrarErrorNegocio(resultado, ex);
            return "productos/crearProducto";
        } catch (ComunicacionMicroservicioException ex) {
            resultado.reject("comunicacion", ex.getMessage());
            return "productos/crearProducto";
        }

        flash.addFlashAttribute("mensaje", "Producto creado correctamente.");
        flash.addFlashAttribute("clase", "success");
        return "redirect:/productos/";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("productoDto", productoService.buscarPorId(id));
        return "productos/editarProducto";
    }

    @PostMapping("/editar/{id}")
    public String actualizar(
            @PathVariable Long id,
            @Valid @ModelAttribute("productoDto") ProductoDTO dto,
            BindingResult resultado,
            RedirectAttributes flash) {
        dto.setProductoId(id);
        if (resultado.hasErrors()) {
            return "productos/editarProducto";
        }
        try {
            productoService.actualizar(id, dto);
        } catch (RegistroDuplicadoException ex) {
            resultado.rejectValue(ex.getCampo(), "duplicado", ex.getMessage());
            return "productos/editarProducto";
        } catch (ReglaNegocioException ex) {
            registrarErrorNegocio(resultado, ex);
            return "productos/editarProducto";
        } catch (ComunicacionMicroservicioException ex) {
            resultado.reject("comunicacion", ex.getMessage());
            return "productos/editarProducto";
        }

        flash.addFlashAttribute("mensaje", "Producto actualizado correctamente.");
        flash.addFlashAttribute("clase", "success");
        return "redirect:/productos/";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        try {
            productoService.eliminar(id);
            flash.addFlashAttribute("mensaje", "Producto eliminado correctamente.");
            flash.addFlashAttribute("clase", "success");
        } catch (ReglaNegocioException ex) {
            flash.addFlashAttribute("mensaje", ex.getMessage());
            flash.addFlashAttribute("clase", "warning");
        } catch (ComunicacionMicroservicioException ex) {
            flash.addFlashAttribute("mensaje", ex.getMessage());
            flash.addFlashAttribute("clase", "danger");
        }
        return "redirect:/productos/";
    }

    private void registrarErrorNegocio(BindingResult resultado, ReglaNegocioException ex) {
        if (ex.getCampo() != null && !ex.getCampo().isBlank()) {
            resultado.rejectValue(ex.getCampo(), "regla", ex.getMessage());
        } else {
            resultado.reject("regla", ex.getMessage());
        }
    }
}
