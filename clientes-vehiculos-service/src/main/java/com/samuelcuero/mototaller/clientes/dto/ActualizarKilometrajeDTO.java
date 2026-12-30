package com.samuelcuero.mototaller.clientes.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class ActualizarKilometrajeDTO {

    @NotNull(message = "El kilometraje actual es obligatorio.")
    @Min(value = 0, message = "El kilometraje actual no puede ser negativo.")
    private Integer kilometrajeActual;

    public ActualizarKilometrajeDTO() {
    }

    public ActualizarKilometrajeDTO(Integer kilometrajeActual) {
        this.kilometrajeActual = kilometrajeActual;
    }

    public Integer getKilometrajeActual() {
        return kilometrajeActual;
    }

    public void setKilometrajeActual(Integer kilometrajeActual) {
        this.kilometrajeActual = kilometrajeActual;
    }
}
