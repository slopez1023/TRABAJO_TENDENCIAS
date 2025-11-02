package com.example.enrutamientoordenes.model.dto.response;

import com.example.enrutamientoordenes.model.enums.EstadoGlobal;
import com.example.enrutamientoordenes.model.enums.EstadoParcial;
import com.example.enrutamientoordenes.model.enums.PrioridadOrden;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrdenDetalleResponse {

    private Long id;
    private String titulo;
    private String descripcion;
    private EstadoGlobal estadoGlobal;
    private PrioridadOrden prioridad;
    private String creadorNombre;
    private String creadorEmail;
    private LocalDateTime creadaEn;
    private LocalDateTime actualizadaEn;
    private LocalDateTime cerradaEn;
    private List<AsignacionAreaInfo> areas = new ArrayList<>();

    // Clase interna para información de áreas
    public static class AsignacionAreaInfo {
        private Long areaId;
        private String areaNombre;
        private EstadoParcial estadoParcial;
        private String agenteNombre;
        private Integer segundosAcumulados;
        private LocalDateTime iniciadaEn;
        private LocalDateTime completadaEn;
        private String observaciones;

        // Getters y Setters
        public Long getAreaId() {
            return areaId;
        }

        public void setAreaId(Long areaId) {
            this.areaId = areaId;
        }

        public String getAreaNombre() {
            return areaNombre;
        }

        public void setAreaNombre(String areaNombre) {
            this.areaNombre = areaNombre;
        }

        public EstadoParcial getEstadoParcial() {
            return estadoParcial;
        }

        public void setEstadoParcial(EstadoParcial estadoParcial) {
            this.estadoParcial = estadoParcial;
        }

        public String getAgenteNombre() {
            return agenteNombre;
        }

        public void setAgenteNombre(String agenteNombre) {
            this.agenteNombre = agenteNombre;
        }

        public Integer getSegundosAcumulados() {
            return segundosAcumulados;
        }

        public void setSegundosAcumulados(Integer segundosAcumulados) {
            this.segundosAcumulados = segundosAcumulados;
        }

        public LocalDateTime getIniciadaEn() {
            return iniciadaEn;
        }

        public void setIniciadaEn(LocalDateTime iniciadaEn) {
            this.iniciadaEn = iniciadaEn;
        }

        public LocalDateTime getCompletadaEn() {
            return completadaEn;
        }

        public void setCompletadaEn(LocalDateTime completadaEn) {
            this.completadaEn = completadaEn;
        }

        public String getObservaciones() {
            return observaciones;
        }

        public void setObservaciones(String observaciones) {
            this.observaciones = observaciones;
        }
    }

    // Getters y Setters principales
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

    public String getCreadorEmail() {
        return creadorEmail;
    }

    public void setCreadorEmail(String creadorEmail) {
        this.creadorEmail = creadorEmail;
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

    public LocalDateTime getCerradaEn() {
        return cerradaEn;
    }

    public void setCerradaEn(LocalDateTime cerradaEn) {
        this.cerradaEn = cerradaEn;
    }

    public List<AsignacionAreaInfo> getAreas() {
        return areas;
    }

    public void setAreas(List<AsignacionAreaInfo> areas) {
        this.areas = areas;
    }
}