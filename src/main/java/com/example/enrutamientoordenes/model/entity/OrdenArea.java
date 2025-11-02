package com.example.enrutamientoordenes.model.entity;

import com.example.enrutamientoordenes.model.enums.EstadoParcial;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "orden_area", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"orden_id", "area_id"})
})
public class OrdenArea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "orden_id", nullable = false)
    private Orden orden;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "area_id", nullable = false)
    private Area area;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asignada_a")
    private Usuario asignadoA;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_parcial", nullable = false, length = 30)
    private EstadoParcial estadoParcial = EstadoParcial.NUEVA;

    @Column(name = "segundos_acumulados", nullable = false)
    private Integer segundosAcumulados = 0;

    @Column(name = "iniciada_en")
    private LocalDateTime iniciadaEn;

    @Column(name = "completada_en")
    private LocalDateTime completadaEn;

    @Column(columnDefinition = "TEXT")
    private String observaciones;

    // Constructores
    public OrdenArea() {
    }

    public OrdenArea(Orden orden, Area area) {
        this.orden = orden;
        this.area = area;
    }

    // Métodos de negocio
    public void iniciar(Usuario agente) {
        this.asignadoA = agente;
        this.estadoParcial = EstadoParcial.EN_PROGRESO;
        this.iniciadaEn = LocalDateTime.now();
    }

    public void completar(String observaciones) {
        this.estadoParcial = EstadoParcial.COMPLETADA;
        this.completadaEn = LocalDateTime.now();
        this.observaciones = observaciones;
    }

    public void pausar() {
        this.estadoParcial = EstadoParcial.PENDIENTE;
    }

    public void marcarVencida() {
        this.estadoParcial = EstadoParcial.VENCIDA;
    }

    public void cerrarSinSolucion(String motivo) {
        this.estadoParcial = EstadoParcial.CERRADA_SIN_SOLUCION;
        this.completadaEn = LocalDateTime.now();
        this.observaciones = motivo;
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Orden getOrden() {
        return orden;
    }

    public void setOrden(Orden orden) {
        this.orden = orden;
    }

    public Area getArea() {
        return area;
    }

    public void setArea(Area area) {
        this.area = area;
    }

    public Usuario getAsignadoA() {
        return asignadoA;
    }

    public void setAsignadoA(Usuario asignadoA) {
        this.asignadoA = asignadoA;
    }

    public EstadoParcial getEstadoParcial() {
        return estadoParcial;
    }

    public void setEstadoParcial(EstadoParcial estadoParcial) {
        this.estadoParcial = estadoParcial;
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

    @Override
    public String toString() {
        return "OrdenArea{" +
                "id=" + id +
                ", estadoParcial=" + estadoParcial +
                ", segundosAcumulados=" + segundosAcumulados +
                '}';
    }
}