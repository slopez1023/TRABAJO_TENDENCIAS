package com.example.enrutamientoordenes.model.enums;

/**
 * Estados parciales de una orden en un área específica
 */
public enum EstadoParcial {
    /**
     * Orden recién creada, sin asignar
     */
    NUEVA,

    /**
     * Orden asignada a un agente pero no iniciada
     */
    ASIGNADA,

    /**
     * Orden en proceso de trabajo activo
     */
    EN_PROGRESO,

    /**
     * Orden pausada por inactividad (timeout)
     */
    PENDIENTE,

    /**
     * Orden finalizada exitosamente en esta área
     */
    COMPLETADA,

    /**
     * Orden cerrada sin resolver el problema
     */
    CERRADA_SIN_SOLUCION,

    /**
     * Orden que excedió el tiempo de SLA
     */
    VENCIDA
}