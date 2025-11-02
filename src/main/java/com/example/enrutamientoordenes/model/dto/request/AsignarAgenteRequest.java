package com.example.enrutamientoordenes.model.dto.request;

import jakarta.validation.constraints.NotNull;

public class AsignarAgenteRequest {

    @NotNull(message = "El ID del área es obligatorio")
    private Long areaId;

    @NotNull(message = "El ID del agente es obligatorio")
    private Long agenteId;

    // Constructores
    public AsignarAgenteRequest() {
    }

    public AsignarAgenteRequest(Long areaId, Long agenteId) {
        this.areaId = areaId;
        this.agenteId = agenteId;
    }

    // Getters y Setters
    public Long getAreaId() {
        return areaId;
    }

    public void setAreaId(Long areaId) {
        this.areaId = areaId;
    }

    public Long getAgenteId() {
        return agenteId;
    }

    public void setAgenteId(Long agenteId) {
        this.agenteId = agenteId;
    }
}