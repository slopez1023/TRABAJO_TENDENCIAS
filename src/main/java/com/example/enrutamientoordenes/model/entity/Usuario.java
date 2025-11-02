package com.example.enrutamientoordenes.model.entity;

import com.example.enrutamientoordenes.model.enums.RolUsuario;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RolUsuario rol;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "area_id")
    private Area area;

    @Column(nullable = false)
    private Boolean activo = true;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private LocalDateTime creadoEn;

    // Relaciones
    @OneToMany(mappedBy = "creador", cascade = CascadeType.ALL)
    private List<Orden> ordenesCreadas = new ArrayList<>();

    @OneToMany(mappedBy = "asignadoA", cascade = CascadeType.ALL)
    private List<OrdenArea> ordenesAsignadas = new ArrayList<>();

    @OneToMany(mappedBy = "actor", cascade = CascadeType.ALL)
    private List<Historial> historialAcciones = new ArrayList<>();

    // Constructores
    public Usuario() {
    }

    public Usuario(String nombre, String email, String passwordHash, RolUsuario rol) {
        this.nombre = nombre;
        this.email = email;
        this.passwordHash = passwordHash;
        this.rol = rol;
    }

    // Lifecycle
    @PrePersist
    protected void onCreate() {
        this.creadoEn = LocalDateTime.now();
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public RolUsuario getRol() {
        return rol;
    }

    public void setRol(RolUsuario rol) {
        this.rol = rol;
    }

    public Area getArea() {
        return area;
    }

    public void setArea(Area area) {
        this.area = area;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }

    public void setCreadoEn(LocalDateTime creadoEn) {
        this.creadoEn = creadoEn;
    }

    public List<Orden> getOrdenesCreadas() {
        return ordenesCreadas;
    }

    public void setOrdenesCreadas(List<Orden> ordenesCreadas) {
        this.ordenesCreadas = ordenesCreadas;
    }

    public List<OrdenArea> getOrdenesAsignadas() {
        return ordenesAsignadas;
    }

    public void setOrdenesAsignadas(List<OrdenArea> ordenesAsignadas) {
        this.ordenesAsignadas = ordenesAsignadas;
    }

    public List<Historial> getHistorialAcciones() {
        return historialAcciones;
    }

    public void setHistorialAcciones(List<Historial> historialAcciones) {
        this.historialAcciones = historialAcciones;
    }

    @Override
    public String toString() {
        return "Usuario{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", email='" + email + '\'' +
                ", rol=" + rol +
                ", activo=" + activo +
                '}';
    }
}