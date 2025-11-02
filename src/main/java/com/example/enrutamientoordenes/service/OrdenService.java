package com.example.enrutamientoordenes.service;

import com.example.enrutamientoordenes.model.dto.request.*;
import com.example.enrutamientoordenes.model.dto.response.*;
import com.example.enrutamientoordenes.model.entity.*;
import com.example.enrutamientoordenes.model.enums.EstadoGlobal;
import com.example.enrutamientoordenes.model.enums.EstadoParcial;
import com.example.enrutamientoordenes.repository.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrdenService {

    @Autowired
    private OrdenRepository ordenRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AreaRepository areaRepository;

    @Autowired
    private OrdenAreaRepository ordenAreaRepository;

    @Autowired
    private HistorialRepository historialRepository;

    // =========================================================================
    // CRUD BÁSICO
    // =========================================================================

    public OrdenResponse crearOrden(CrearOrdenRequest request) {
        // Validar que el creador existe
        Usuario creador = usuarioRepository.findById(request.getCreadorId())
                .orElseThrow(() -> new EntityNotFoundException("Usuario creador no encontrado"));

        // Crear orden
        Orden orden = new Orden();
        orden.setTitulo(request.getTitulo());
        orden.setDescripcion(request.getDescripcion());
        orden.setCreador(creador);
        orden.setPrioridad(request.getPrioridad());
        orden.setEstadoGlobal(EstadoGlobal.NUEVA);

        orden = ordenRepository.save(orden);

        // Registrar en historial
        registrarHistorial(orden, null, creador, "ORDEN_CREADA",
                null, "NUEVA", "Orden creada por " + creador.getNombre());

        return convertirAOrdenResponse(orden);
    }

    @Transactional(readOnly = true)
    public List<OrdenResponse> listarOrdenes() {
        return ordenRepository.findAll().stream()
                .map(this::convertirAOrdenResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrdenDetalleResponse obtenerDetalle(Long ordenId) {
        Orden orden = ordenRepository.findById(ordenId)
                .orElseThrow(() -> new EntityNotFoundException("Orden no encontrada"));

        return convertirAOrdenDetalleResponse(orden);
    }

    // =========================================================================
    // ASIGNACIÓN DE ÁREAS Y AGENTES
    // =========================================================================

    public OrdenDetalleResponse asignarArea(Long ordenId, AsignarAreaRequest request, Long actorId) {
        Orden orden = ordenRepository.findById(ordenId)
                .orElseThrow(() -> new EntityNotFoundException("Orden no encontrada"));

        Area area = areaRepository.findById(request.getAreaId())
                .orElseThrow(() -> new EntityNotFoundException("Área no encontrada"));

        Usuario actor = usuarioRepository.findById(actorId)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));

        // Verificar si ya está asignada
        if (ordenAreaRepository.findByOrdenIdAndAreaId(ordenId, request.getAreaId()).isPresent()) {
            throw new IllegalStateException("El área ya está asignada a esta orden");
        }

        // Crear asignación
        OrdenArea ordenArea = new OrdenArea();
        ordenArea.setOrden(orden);
        ordenArea.setArea(area);
        ordenArea.setEstadoParcial(EstadoParcial.NUEVA);
        ordenArea.setObservaciones(request.getObservaciones());

        ordenAreaRepository.save(ordenArea);

        // Actualizar estado global si es necesario
        if (orden.getEstadoGlobal() == EstadoGlobal.NUEVA) {
            orden.setEstadoGlobal(EstadoGlobal.EN_PROCESO);
        }

        // Registrar en historial
        registrarHistorial(orden, area, actor, "AREA_ASIGNADA",
                null, null, "Orden asignada al área " + area.getNombre());

        return convertirAOrdenDetalleResponse(orden);
    }

    public OrdenDetalleResponse asignarAgente(Long ordenId, AsignarAgenteRequest request, Long actorId) {
        OrdenArea ordenArea = ordenAreaRepository.findByOrdenIdAndAreaId(ordenId, request.getAreaId())
                .orElseThrow(() -> new EntityNotFoundException("Asignación área-orden no encontrada"));

        Usuario agente = usuarioRepository.findById(request.getAgenteId())
                .orElseThrow(() -> new EntityNotFoundException("Agente no encontrado"));

        Usuario actor = usuarioRepository.findById(actorId)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));

        // Validar que el agente pertenece al área
        if (agente.getArea() == null || !agente.getArea().getId().equals(request.getAreaId())) {
            throw new IllegalArgumentException("El agente no pertenece al área especificada");
        }

        // Asignar agente
        ordenArea.setAsignadoA(agente);
        ordenArea.setEstadoParcial(EstadoParcial.ASIGNADA);
        ordenAreaRepository.save(ordenArea);

        // Registrar en historial
        registrarHistorial(ordenArea.getOrden(), ordenArea.getArea(), actor,
                "AGENTE_ASIGNADO", "NUEVA", "ASIGNADA",
                "Asignado a agente " + agente.getNombre());

        return convertirAOrdenDetalleResponse(ordenArea.getOrden());
    }

    // =========================================================================
    // CAMBIOS DE ESTADO
    // =========================================================================

    public OrdenDetalleResponse iniciarTrabajo(Long ordenId, CambiarEstadoRequest request, Long agenteId) {
        OrdenArea ordenArea = ordenAreaRepository.findByOrdenIdAndAreaId(ordenId, request.getAreaId())
                .orElseThrow(() -> new EntityNotFoundException("Asignación área-orden no encontrada"));

        Usuario agente = usuarioRepository.findById(agenteId)
                .orElseThrow(() -> new EntityNotFoundException("Agente no encontrado"));

        // Validar que el agente puede iniciar
        if (ordenArea.getAsignadoA() == null || !ordenArea.getAsignadoA().getId().equals(agenteId)) {
            throw new IllegalArgumentException("Solo el agente asignado puede iniciar el trabajo");
        }

        // Iniciar trabajo
        ordenArea.iniciar(agente);
        ordenAreaRepository.save(ordenArea);

        // Registrar en historial
        registrarHistorial(ordenArea.getOrden(), ordenArea.getArea(), agente,
                "TRABAJO_INICIADO", ordenArea.getEstadoParcial().toString(), "EN_PROGRESO",
                request.getObservaciones() != null ? request.getObservaciones() : "Trabajo iniciado");

        return convertirAOrdenDetalleResponse(ordenArea.getOrden());
    }

    public OrdenDetalleResponse pausarTrabajo(Long ordenId, CambiarEstadoRequest request, Long agenteId) {
        OrdenArea ordenArea = ordenAreaRepository.findByOrdenIdAndAreaId(ordenId, request.getAreaId())
                .orElseThrow(() -> new EntityNotFoundException("Asignación área-orden no encontrada"));

        Usuario agente = usuarioRepository.findById(agenteId)
                .orElseThrow(() -> new EntityNotFoundException("Agente no encontrado"));

        // Pausar trabajo
        ordenArea.pausar();
        ordenAreaRepository.save(ordenArea);

        // Registrar en historial
        registrarHistorial(ordenArea.getOrden(), ordenArea.getArea(), agente,
                "TRABAJO_PAUSADO", "EN_PROGRESO", "PENDIENTE",
                request.getObservaciones() != null ? request.getObservaciones() : "Trabajo pausado");

        return convertirAOrdenDetalleResponse(ordenArea.getOrden());
    }

    public OrdenDetalleResponse completarTrabajo(Long ordenId, CambiarEstadoRequest request, Long agenteId) {
        OrdenArea ordenArea = ordenAreaRepository.findByOrdenIdAndAreaId(ordenId, request.getAreaId())
                .orElseThrow(() -> new EntityNotFoundException("Asignación área-orden no encontrada"));

        Usuario agente = usuarioRepository.findById(agenteId)
                .orElseThrow(() -> new EntityNotFoundException("Agente no encontrado"));

        // Completar trabajo
        ordenArea.completar(request.getObservaciones());
        ordenAreaRepository.save(ordenArea);

        // Actualizar estado global de la orden
        actualizarEstadoGlobalOrden(ordenArea.getOrden());

        // Registrar en historial
        registrarHistorial(ordenArea.getOrden(), ordenArea.getArea(), agente,
                "TRABAJO_COMPLETADO", "EN_PROGRESO", "COMPLETADA",
                request.getObservaciones() != null ? request.getObservaciones() : "Trabajo completado");

        return convertirAOrdenDetalleResponse(ordenArea.getOrden());
    }

    public OrdenDetalleResponse cerrarSinSolucion(Long ordenId, CambiarEstadoRequest request, Long agenteId) {
        OrdenArea ordenArea = ordenAreaRepository.findByOrdenIdAndAreaId(ordenId, request.getAreaId())
                .orElseThrow(() -> new EntityNotFoundException("Asignación área-orden no encontrada"));

        Usuario agente = usuarioRepository.findById(agenteId)
                .orElseThrow(() -> new EntityNotFoundException("Agente no encontrado"));

        if (request.getObservaciones() == null || request.getObservaciones().isEmpty()) {
            throw new IllegalArgumentException("Debe especificar el motivo del cierre sin solución");
        }

        // Cerrar sin solución
        ordenArea.cerrarSinSolucion(request.getObservaciones());
        ordenAreaRepository.save(ordenArea);

        // Actualizar estado global
        actualizarEstadoGlobalOrden(ordenArea.getOrden());

        // Registrar en historial
        registrarHistorial(ordenArea.getOrden(), ordenArea.getArea(), agente,
                "CERRADA_SIN_SOLUCION", "EN_PROGRESO", "CERRADA_SIN_SOLUCION",
                request.getObservaciones());

        return convertirAOrdenDetalleResponse(ordenArea.getOrden());
    }

    // =========================================================================
    // HISTORIAL
    // =========================================================================

    @Transactional(readOnly = true)
    public List<HistorialResponse> obtenerHistorial(Long ordenId) {
        List<Historial> historial = historialRepository.findByOrdenIdOrderByTimestampAsc(ordenId);
        return historial.stream()
                .map(this::convertirAHistorialResponse)
                .collect(Collectors.toList());
    }

    // =========================================================================
    // CONSULTAS ESPECIALES
    // =========================================================================

    @Transactional(readOnly = true)
    public List<OrdenResponse> obtenerOrdenesActivas() {
        return ordenRepository.findOrdenesActivas().stream()
                .map(this::convertirAOrdenResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OrdenResponse> obtenerOrdenesPorArea(Long areaId) {
        List<OrdenArea> ordenesArea = ordenAreaRepository.findByAreaId(areaId);

        return ordenesArea.stream()
                .map(oa -> convertirAOrdenResponse(oa.getOrden()))
                .distinct()
                .collect(Collectors.toList());
    }

    // =========================================================================
    // MÉTODOS AUXILIARES
    // =========================================================================

    private void registrarHistorial(Orden orden, Area area, Usuario actor,
                                    String evento, String estadoAnterior,
                                    String estadoNuevo, String detalle) {
        Historial historial = new Historial();
        historial.setOrden(orden);
        historial.setArea(area);
        historial.setActor(actor);
        historial.setEvento(evento);
        historial.setEstadoAnterior(estadoAnterior);
        historial.setEstadoNuevo(estadoNuevo);
        historial.setDetalle(detalle);

        historialRepository.save(historial);
    }

    private void actualizarEstadoGlobalOrden(Orden orden) {
        List<OrdenArea> asignaciones = ordenAreaRepository.findByOrdenId(orden.getId());

        if (asignaciones.isEmpty()) {
            return;
        }

        long completadas = asignaciones.stream()
                .filter(oa -> oa.getEstadoParcial() == EstadoParcial.COMPLETADA)
                .count();

        long cerradasSinSolucion = asignaciones.stream()
                .filter(oa -> oa.getEstadoParcial() == EstadoParcial.CERRADA_SIN_SOLUCION)
                .count();

        if (completadas == asignaciones.size()) {
            orden.completar();
        } else if (completadas + cerradasSinSolucion == asignaciones.size()) {
            orden.cerrar();
        } else if (completadas > 0) {
            orden.setEstadoGlobal(EstadoGlobal.PARCIALMENTE_COMPLETADA);
        }

        ordenRepository.save(orden);
    }

    private OrdenResponse convertirAOrdenResponse(Orden orden) {
        OrdenResponse response = new OrdenResponse();
        response.setId(orden.getId());
        response.setTitulo(orden.getTitulo());
        response.setDescripcion(orden.getDescripcion());
        response.setEstadoGlobal(orden.getEstadoGlobal());
        response.setPrioridad(orden.getPrioridad());
        response.setCreadorNombre(orden.getCreador().getNombre());
        response.setCreadaEn(orden.getCreadaEn());
        response.setActualizadaEn(orden.getActualizadaEn());
        response.setAreasAsignadas(orden.getAsignacionesArea().size());

        return response;
    }

    private OrdenDetalleResponse convertirAOrdenDetalleResponse(Orden orden) {
        OrdenDetalleResponse response = new OrdenDetalleResponse();
        response.setId(orden.getId());
        response.setTitulo(orden.getTitulo());
        response.setDescripcion(orden.getDescripcion());
        response.setEstadoGlobal(orden.getEstadoGlobal());
        response.setPrioridad(orden.getPrioridad());
        response.setCreadorNombre(orden.getCreador().getNombre());
        response.setCreadorEmail(orden.getCreador().getEmail());
        response.setCreadaEn(orden.getCreadaEn());
        response.setActualizadaEn(orden.getActualizadaEn());
        response.setCerradaEn(orden.getCerradaEn());

        // Mapear áreas asignadas
        List<OrdenDetalleResponse.AsignacionAreaInfo> areas = orden.getAsignacionesArea().stream()
                .map(oa -> {
                    OrdenDetalleResponse.AsignacionAreaInfo info = new OrdenDetalleResponse.AsignacionAreaInfo();
                    info.setAreaId(oa.getArea().getId());
                    info.setAreaNombre(oa.getArea().getNombre());
                    info.setEstadoParcial(oa.getEstadoParcial());
                    info.setAgenteNombre(oa.getAsignadoA() != null ? oa.getAsignadoA().getNombre() : null);
                    info.setSegundosAcumulados(oa.getSegundosAcumulados());
                    info.setIniciadaEn(oa.getIniciadaEn());
                    info.setCompletadaEn(oa.getCompletadaEn());
                    info.setObservaciones(oa.getObservaciones());
                    return info;
                })
                .collect(Collectors.toList());

        response.setAreas(areas);

        return response;
    }

    private HistorialResponse convertirAHistorialResponse(Historial historial) {
        HistorialResponse response = new HistorialResponse();
        response.setId(historial.getId());
        response.setEvento(historial.getEvento());
        response.setEstadoAnterior(historial.getEstadoAnterior());
        response.setEstadoNuevo(historial.getEstadoNuevo());
        response.setDetalle(historial.getDetalle());
        response.setActorNombre(historial.getActor().getNombre());
        response.setAreaNombre(historial.getArea() != null ? historial.getArea().getNombre() : null);
        response.setTimestamp(historial.getTimestamp());

        return response;
    }
}