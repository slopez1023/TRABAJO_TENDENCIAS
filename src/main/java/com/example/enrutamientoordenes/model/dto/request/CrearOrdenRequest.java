package com.example.enrutamientoordenes.model.dto.request;

import com.example.enrutamientoordenes.model.enums.PrioridadOrden;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CrearOrdenRequest {

    @NotBlank(message = "El título es obligatorio")
    @Size(max = 255, message = "El título no puede exceder 255 caracteres")
    private String titulo;

    @Size(max = 5000, message = "La descripción no puede exceder 5000 caracteres")
    private String descripcion;

    @NotNull(message = "El ID del creador es obligatorio")
    private Long creadorId;

    @NotNull(message = "La prioridad es obligatoria")
    private PrioridadOrden prioridad;

    // Constructores
    public CrearOrdenRequest() {
    }

    public CrearOrdenRequest(String titulo, String descripcion, Long creadorId, PrioridadOrden prioridad) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.creadorId = creadorId;
        this.prioridad = prioridad;
    }

    // Getters y Setters
    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Long getCreadorId() {
        return creadorId;
    }

    public void setCreadorId(Long creadorId) {
        this.creadorId = creadorId;
    }

    public PrioridadOrden getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(PrioridadOrden prioridad) {
        this.prioridad = prioridad;
    }
}