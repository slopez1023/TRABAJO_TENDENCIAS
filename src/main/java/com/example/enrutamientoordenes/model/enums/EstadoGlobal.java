package com.example.enrutamientoordenes.model.enums;

/**
 * Estados globales de una orden considerando todas las áreas
 */
public enum EstadoGlobal {
    /**
     * Orden recién creada, sin actividad
     */
    NUEVA,

    /**
     * Orden en proceso en al menos un área
     */
    EN_PROCESO,

    /**
     * Orden completada en algunas áreas pero pendiente en otras
     */
    PARCIALMENTE_COMPLETADA,

    /**
     * Orden finalizada exitosamente en todas las áreas
     */
    COMPLETADA,

    /**
     * Orden cerrada administrativamente
     */
    CERRADA,

    /**
     * Orden que excedió el SLA global
     */
    VENCIDA
}
