package com.example.enrutamientoordenes.model.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "areas")
public class Area {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "sla_segundos", nullable = false)
    private Integer slaSegundos = 600;

    @Column(nullable = false)
    private Boolean activa = true;

    @Column(name = "creada_en", nullable = false, updatable = false)
    private LocalDateTime creadaEn;

    // Relaciones
    @OneToMany(mappedBy = "area", cascade = CascadeType.ALL)
    private List<Usuario> usuarios = new ArrayList<>();

    @OneToMany(mappedBy = "area", cascade = CascadeType.ALL)
    private List<OrdenArea> ordenesArea = new ArrayList<>();

    // Constructor
    public Area() {
    }

    public Area(String nombre, String descripcion, Integer slaSegundos) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.slaSegundos = slaSegundos;
    }

    // Lifecycle callbacks
    @PrePersist
    protected void onCreate() {
        this.creadaEn = LocalDateTime.now();
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getSlaSegundos() {
        return slaSegundos;
    }

    public void setSlaSegundos(Integer slaSegundos) {
        this.slaSegundos = slaSegundos;
    }

    public Boolean getActiva() {
        return activa;
    }

    public void setActiva(Boolean activa) {
        this.activa = activa;
    }

    public LocalDateTime getCreadaEn() {
        return creadaEn;
    }

    public void setCreadaEn(LocalDateTime creadaEn) {
        this.creadaEn = creadaEn;
    }

    public List<Usuario> getUsuarios() {
        return usuarios;
    }

    public void setUsuarios(List<Usuario> usuarios) {
        this.usuarios = usuarios;
    }

    public List<OrdenArea> getOrdenesArea() {
        return ordenesArea;
    }

    public void setOrdenesArea(List<OrdenArea> ordenesArea) {
        this.ordenesArea = ordenesArea;
    }

    @Override
    public String toString() {
        return "Area{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", slaSegundos=" + slaSegundos +
                ", activa=" + activa +
                '}';
    }
}