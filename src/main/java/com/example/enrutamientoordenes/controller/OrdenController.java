package com.example.enrutamientoordenes.controller;

import com.example.enrutamientoordenes.model.dto.request.*;
import com.example.enrutamientoordenes.model.dto.response.*;
import com.example.enrutamientoordenes.service.OrdenService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para gestión de órdenes
 * Base URL: /api/ordenes
 */
@RestController
@RequestMapping("/api/ordenes")
@CrossOrigin(origins = "*")
public class OrdenController {

    @Autowired
    private OrdenService ordenService;

    // =========================================================================
    // CRUD BÁSICO
    // =========================================================================

    /**
     * Crear una nueva orden
     * POST /api/ordenes
     */
    @PostMapping
    public ResponseEntity<OrdenResponse> crearOrden(@Valid @RequestBody CrearOrdenRequest request) {
        OrdenResponse response = ordenService.crearOrden(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Listar todas las órdenes
     * GET /api/ordenes
     */
    @GetMapping
    public ResponseEntity<List<OrdenResponse>> listarOrdenes() {
        List<OrdenResponse> ordenes = ordenService.listarOrdenes();
        return ResponseEntity.ok(ordenes);
    }

    /**
     * Obtener detalle de una orden
     * GET /api/ordenes/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrdenDetalleResponse> obtenerDetalle(@PathVariable Long id) {
        OrdenDetalleResponse detalle = ordenService.obtenerDetalle(id);
        return ResponseEntity.ok(detalle);
    }

    // =========================================================================
    // ASIGNACIÓN
    // =========================================================================

    /**
     * Asignar un área a una orden
     * POST /api/ordenes/{id}/asignar-area
     */
    @PostMapping("/{id}/asignar-area")
    public ResponseEntity<OrdenDetalleResponse> asignarArea(
            @PathVariable Long id,
            @Valid @RequestBody AsignarAreaRequest request,
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long actorId) {

        OrdenDetalleResponse response = ordenService.asignarArea(id, request, actorId);
        return ResponseEntity.ok(response);
    }

    /**
     * Asignar un agente a un área de una orden
     * POST /api/ordenes/{id}/asignar-agente
     */
    @PostMapping("/{id}/asignar-agente")
    public ResponseEntity<OrdenDetalleResponse> asignarAgente(
            @PathVariable Long id,
            @Valid @RequestBody AsignarAgenteRequest request,
            @RequestHeader(value = "X-User-Id", defaultValue = "1") Long actorId) {

        OrdenDetalleResponse response = ordenService.asignarAgente(id, request, actorId);
        return ResponseEntity.ok(response);
    }

    // =========================================================================
    // GESTIÓN DE ESTADOS
    // =========================================================================

    /**
     * Iniciar trabajo en un área de la orden
     * PUT /api/ordenes/{id}/iniciar
     */
    @PutMapping("/{id}/iniciar")
    public ResponseEntity<OrdenDetalleResponse> iniciarTrabajo(
            @PathVariable Long id,
            @Valid @RequestBody CambiarEstadoRequest request,
            @RequestHeader(value = "X-User-Id", defaultValue = "3") Long agenteId) {

        OrdenDetalleResponse response = ordenService.iniciarTrabajo(id, request, agenteId);
        return ResponseEntity.ok(response);
    }

    /**
     * Pausar trabajo en un área de la orden
     * PUT /api/ordenes/{id}/pausar
     */
    @PutMapping("/{id}/pausar")
    public ResponseEntity<OrdenDetalleResponse> pausarTrabajo(
            @PathVariable Long id,
            @Valid @RequestBody CambiarEstadoRequest request,
            @RequestHeader(value = "X-User-Id", defaultValue = "3") Long agenteId) {

        OrdenDetalleResponse response = ordenService.pausarTrabajo(id, request, agenteId);
        return ResponseEntity.ok(response);
    }

    /**
     * Completar trabajo en un área de la orden
     * PUT /api/ordenes/{id}/completar
     */
    @PutMapping("/{id}/completar")
    public ResponseEntity<OrdenDetalleResponse> completarTrabajo(
            @PathVariable Long id,
            @Valid @RequestBody CambiarEstadoRequest request,
            @RequestHeader(value = "X-User-Id", defaultValue = "3") Long agenteId) {

        OrdenDetalleResponse response = ordenService.completarTrabajo(id, request, agenteId);
        return ResponseEntity.ok(response);
    }

    /**
     * Cerrar orden sin solución
     * PUT /api/ordenes/{id}/cerrar-sin-solucion
     */
    @PutMapping("/{id}/cerrar-sin-solucion")
    public ResponseEntity<OrdenDetalleResponse> cerrarSinSolucion(
            @PathVariable Long id,
            @Valid @RequestBody CambiarEstadoRequest request,
            @RequestHeader(value = "X-User-Id", defaultValue = "3") Long agenteId) {

        OrdenDetalleResponse response = ordenService.cerrarSinSolucion(id, request, agenteId);
        return ResponseEntity.ok(response);
    }

    // =========================================================================
    // HISTORIAL
    // =========================================================================

    /**
     * Obtener historial completo de una orden
     * GET /api/ordenes/{id}/historial
     */
    @GetMapping("/{id}/historial")
    public ResponseEntity<List<HistorialResponse>> obtenerHistorial(@PathVariable Long id) {
        List<HistorialResponse> historial = ordenService.obtenerHistorial(id);
        return ResponseEntity.ok(historial);
    }

    // =========================================================================
    // CONSULTAS ESPECIALES
    // =========================================================================

    /**
     * Obtener órdenes activas (no completadas ni cerradas)
     * GET /api/ordenes/activas
     */
    @GetMapping("/activas")
    public ResponseEntity<List<OrdenResponse>> obtenerOrdenesActivas() {
        List<OrdenResponse> ordenes = ordenService.obtenerOrdenesActivas();
        return ResponseEntity.ok(ordenes);
    }

    /**
     * Obtener órdenes de un área específica
     * GET /api/ordenes/por-area/{areaId}
     */
    @GetMapping("/por-area/{areaId}")
    public ResponseEntity<List<OrdenResponse>> obtenerOrdenesPorArea(@PathVariable Long areaId) {
        List<OrdenResponse> ordenes = ordenService.obtenerOrdenesPorArea(areaId);
        return ResponseEntity.ok(ordenes);
    }
}