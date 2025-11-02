package com.example.enrutamientoordenes.model.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CambiarEstadoRequest {

    @NotNull(message = "El ID del área es obligatorio")
    private Long areaId;

    @Size(max = 1000, message = "Las observaciones no pueden exceder 1000 caracteres")
    private String observaciones;

    // Constructores
    public CambiarEstadoRequest() {
    }

    public CambiarEstadoRequest(Long areaId, String observaciones) {
        this.areaId = areaId;
        this.observaciones = observaciones;
    }

    // Getters y Setters
    public Long getAreaId() {
        return areaId;
    }

    public void setAreaId(Long areaId) {
        this.areaId = areaId;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}