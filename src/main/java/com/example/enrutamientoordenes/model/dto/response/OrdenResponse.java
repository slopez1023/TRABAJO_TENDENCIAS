package com.example.enrutamientoordenes.model.dto.response;

import com.example.enrutamientoordenes.model.enums.EstadoGlobal;
import com.example.enrutamientoordenes.model.enums.PrioridadOrden;

import java.time.LocalDateTime;

public class OrdenResponse {

    private Long id;
    private String titulo;
    private String descripcion;
    private EstadoGlobal estadoGlobal;
    private PrioridadOrden prioridad;
    private String creadorNombre;
    private LocalDateTime creadaEn;
    private LocalDateTime actualizadaEn;
    private Integer areasAsignadas;

    // Constructores
    public OrdenResponse() {
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public EstadoGlobal getEstadoGlobal() {
        return estadoGlobal;
    }

    public void setEstadoGlobal(EstadoGlobal estadoGlobal) {
        this.estadoGlobal = estadoGlobal;
    }

    public PrioridadOrden getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(PrioridadOrden prioridad) {
        this.prioridad = prioridad;
    }

    public String getCreadorNombre() {
        return creadorNombre;
    }

    public void setCreadorNombre(String creadorNombre) {
        this.creadorNombre = creadorNombre;
    }

    public LocalDateTime getCreadaEn() {
        return creadaEn;
    }

    public void setCreadaEn(LocalDateTime creadaEn) {
        this.creadaEn = creadaEn;
    }

    public LocalDateTime getActualizadaEn() {
        return actualizadaEn;
    }

    public void setActualizadaEn(LocalDateTime actualizadaEn) {
        this.actualizadaEn = actualizadaEn;
    }

    public Integer getAreasAsignadas() {
        return areasAsignadas;
    }

    public void setAreasAsignadas(Integer areasAsignadas) {
        this.areasAsignadas = areasAsignadas;
    }
}