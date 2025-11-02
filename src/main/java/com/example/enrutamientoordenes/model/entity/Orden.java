package com.example.enrutamientoordenes.model.entity;

import com.example.enrutamientoordenes.model.enums.EstadoGlobal;
import com.example.enrutamientoordenes.model.enums.EstadoParcial;
import com.example.enrutamientoordenes.model.enums.PrioridadOrden;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ordenes")
public class Orden {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creador_id", nullable = false)
    private Usuario creador;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_global", nullable = false, length = 30)
    private EstadoGlobal estadoGlobal = EstadoGlobal.NUEVA;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PrioridadOrden prioridad = PrioridadOrden.MEDIA;

    @Column(name = "creada_en", nullable = false, updatable = false)
    private LocalDateTime creadaEn;

    @Column(name = "actualizada_en", nullable = false)
    private LocalDateTime actualizadaEn;

    @Column(name = "cerrada_en")
    private LocalDateTime cerradaEn;

    // Relaciones
    @OneToMany(mappedBy = "orden", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrdenArea> asignacionesArea = new ArrayList<>();

    @OneToMany(mappedBy = "orden", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Historial> historial = new ArrayList<>();

    // Constructores
    public Orden() {
    }

    public Orden(String titulo, String descripcion, Usuario creador, PrioridadOrden prioridad) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.creador = creador;
        this.prioridad = prioridad;
    }

    // Lifecycle
    @PrePersist
    protected void onCreate() {
        this.creadaEn = LocalDateTime.now();
        this.actualizadaEn = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.actualizadaEn = LocalDateTime.now();
    }

    // Métodos de negocio
    public void cerrar() {
        this.cerradaEn = LocalDateTime.now();
        this.estadoGlobal = EstadoGlobal.CERRADA;
    }

    public void completar() {
        this.cerradaEn = LocalDateTime.now();
        this.estadoGlobal = EstadoGlobal.COMPLETADA;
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

    public Usuario getCreador() {
        return creador;
    }

    public void setCreador(Usuario creador) {
        this.creador = creador;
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

    public List<OrdenArea> getAsignacionesArea() {
        return asignacionesArea;
    }

    public void setAsignacionesArea(List<OrdenArea> asignacionesArea) {
        this.asignacionesArea = asignacionesArea;
    }

    public List<Historial> getHistorial() {
        return historial;
    }

    public void setHistorial(List<Historial> historial) {
        this.historial = historial;
    }



    @Override
    public String toString() {
        return "Orden{" +
                "id=" + id +
                ", titulo='" + titulo + '\'' +
                ", estadoGlobal=" + estadoGlobal +
                ", prioridad=" + prioridad +
                ", creadaEn=" + creadaEn +
                '}';
    }
    /**
     * Calcula el estado global basado en los estados parciales de las áreas
     *
     * Reglas:
     * - NUEVA: Sin áreas asignadas
     * - VENCIDA: Al menos una área VENCIDA
     * - EN_PROCESO: Al menos una área EN_PROGRESO, ASIGNADA o PENDIENTE
     * - COMPLETADA: Todas las áreas COMPLETADAS
     * - CERRADA: Al menos una área CERRADA_SIN_SOLUCION
     * - PARCIALMENTE_COMPLETADA: Algunas completadas, otras no
     */
    public EstadoGlobal calcularEstadoGlobal() {
        // Si no hay áreas asignadas
        if (asignacionesArea == null || asignacionesArea.isEmpty()) {
            return EstadoGlobal.NUEVA;
        }

        // Contar estados
        boolean todasCompletadas = true;
        boolean algunaVencida = false;
        boolean algunaCerrada = false;
        boolean algunaEnProgreso = false;
        boolean algunaCompletada = false;

        for (OrdenArea oa : asignacionesArea) {
            EstadoParcial estado = oa.getEstadoParcial();

            if (estado == EstadoParcial.VENCIDA) {
                algunaVencida = true;
                todasCompletadas = false;
            } else if (estado == EstadoParcial.CERRADA_SIN_SOLUCION) {
                algunaCerrada = true;
                todasCompletadas = false;
            } else if (estado == EstadoParcial.EN_PROGRESO ||
                    estado == EstadoParcial.ASIGNADA ||
                    estado == EstadoParcial.PENDIENTE) {
                algunaEnProgreso = true;
                todasCompletadas = false;
            } else if (estado == EstadoParcial.COMPLETADA) {
                algunaCompletada = true;
            } else {
                todasCompletadas = false;
            }
        }

        // Aplicar reglas de prioridad
        if (algunaVencida) {
            return EstadoGlobal.VENCIDA;
        }

        if (algunaCerrada) {
            return EstadoGlobal.CERRADA;
        }

        if (todasCompletadas) {
            return EstadoGlobal.COMPLETADA;
        }

        if (algunaEnProgreso) {
            return EstadoGlobal.EN_PROCESO;
        }

        if (algunaCompletada) {
            return EstadoGlobal.PARCIALMENTE_COMPLETADA;
        }

        return EstadoGlobal.NUEVA;
    }


}