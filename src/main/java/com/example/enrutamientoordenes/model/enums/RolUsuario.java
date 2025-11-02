package com.example.enrutamientoordenes.model.enums;

/**
 * Roles de usuario en el sistema
 */
public enum RolUsuario {
    /**
     * Usuario que crea órdenes y asigna áreas/personas
     */
    DESPACHADOR,

    /**
     * Usuario que gestiona órdenes asignadas a su área
     */
    AGENTE,

    /**
     * Usuario con permisos de administración del sistema
     */
    ADMINISTRADOR
}