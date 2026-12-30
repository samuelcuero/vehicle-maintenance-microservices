package com.samuelcuero.mototaller.catalogo.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Representa un movimiento relativo de inventario sobre un producto.
 * - Valores negativos descuentan stock (ej. emisión de factura).
 * - Valores positivos reponen o devuelven stock (ej. anulación/eliminación de factura).
 */
public record AjusteStockItemDTO(
        @NotNull(message = "El identificador del producto es obligatorio.")
        Long productoId,
        @NotNull(message = "La cantidad de ajuste es obligatoria.")
        Double cantidadDelta) {
}
