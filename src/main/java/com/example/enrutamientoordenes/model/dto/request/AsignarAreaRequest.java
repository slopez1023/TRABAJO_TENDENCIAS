package com.example.enrutamientoordenes.model.dto.request;

import jakarta.validation.constraints.NotNull;

public class AsignarAreaRequest {

    @NotNull(message = "El ID del área es obligatorio")
    private Long areaId;

    private String observaciones;

    // Constructores
    public AsignarAreaRequest() {
    }

    public AsignarAreaRequest(Long areaId, String observaciones) {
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