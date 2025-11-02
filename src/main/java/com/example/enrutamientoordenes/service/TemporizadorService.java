package com.example.enrutamientoordenes.service;

import com.example.enrutamientoordenes.model.entity.Historial;
import com.example.enrutamientoordenes.model.entity.OrdenArea;
import com.example.enrutamientoordenes.model.entity.Usuario;
import com.example.enrutamientoordenes.model.enums.EstadoParcial;
import com.example.enrutamientoordenes.repository.HistorialRepository;
import com.example.enrutamientoordenes.repository.OrdenAreaRepository;
import com.example.enrutamientoordenes.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio para gestionar timeouts y vencimientos de órdenes
 */
@Service
public class TemporizadorService {

    private static final Logger logger = LoggerFactory.getLogger(TemporizadorService.class);

    @Autowired
    private OrdenAreaRepository ordenAreaRepository;

    @Autowired
    private HistorialRepository historialRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Value("${app.timeout.segundos:300}")
    private int timeoutSegundos;

    @Value("${app.sla.segundos:600}")
    private int slaSegundos;

    /**
     * Verifica timeouts cada 60 segundos
     * Cron: cada minuto
     */
    @Scheduled(fixedRateString = "${app.tick.segundos:60}000")  // N_seg * 1000 ms
    @Transactional
    public void verificarTimeouts() {
        logger.debug("Tick temporizador ejecutado...");

        List<OrdenArea> ordenes = ordenAreaRepository
                .findOrdenesEnProcesoOPendientes();

        int timeoutsDetectados = 0;
        int vencidasDetectadas = 0;

        for (OrdenArea oa : ordenes) {

            // Incremento idempotente de segundos
            oa.setSegundosAcumulados(oa.getSegundosAcumulados() + timeoutSegundos);
            ordenAreaRepository.save(oa);

            // TIMEOUT -> pasa a PENDIENTE si en progreso
            if (oa.getEstadoParcial() == EstadoParcial.EN_PROGRESO
                    && oa.getSegundosAcumulados() >= timeoutSegundos
                    && oa.getSegundosAcumulados() < slaSegundos) {

                marcarComoPendiente(oa, oa.getSegundosAcumulados());
                timeoutsDetectados++;
            }

            // SLA -> VENCIDA
            if (oa.getSegundosAcumulados() >= slaSegundos
                    && oa.getEstadoParcial() != EstadoParcial.VENCIDA) {

                marcarComoVencida(oa, oa.getSegundosAcumulados());
                vencidasDetectadas++;
            }
        }

        // Recalcular estado global de cada orden afectada
        recalcularOrdenesGlobal();

        if (timeoutsDetectados > 0 || vencidasDetectadas > 0) {
            logger.info("Tick completado: {} timeouts, {} vencidas",
                    timeoutsDetectados, vencidasDetectadas);
        }
    }

    /**
     * Recalcula estado_global basado en estados parciales
     */
    private void recalcularOrdenesGlobal() {
        var ordenes = ordenAreaRepository.findDistinctOrdenes();

        for (var orden : ordenes) {
            var nuevoEstado = orden.calcularEstadoGlobal();
            if (nuevoEstado != orden.getEstadoGlobal()) {
                orden.setEstadoGlobal(nuevoEstado);
            }
        }
    }


    /**
     * Marca una orden-área como PENDIENTE por timeout
     */
    private void marcarComoPendiente(OrdenArea ordenArea, int segundosAcumulados) {
        logger.info("Timeout detectado en orden {} - área {}",
                ordenArea.getOrden().getId(),
                ordenArea.getArea().getNombre());

        ordenArea.setEstadoParcial(EstadoParcial.PENDIENTE);
        ordenArea.setSegundosAcumulados(segundosAcumulados);
        ordenAreaRepository.save(ordenArea);

        // Registrar en historial (actor = administrador del sistema)
        Usuario sistemUsuario = usuarioRepository.findById(2L)
                .orElse(ordenArea.getAsignadoA()); // Fallback al agente asignado

        Historial historial = new Historial();
        historial.setOrden(ordenArea.getOrden());
        historial.setArea(ordenArea.getArea());
        historial.setActor(sistemUsuario);
        historial.setEvento("TIMEOUT_DETECTADO");
        historial.setEstadoAnterior("EN_PROGRESO");
        historial.setEstadoNuevo("PENDIENTE");
        historial.setDetalle(String.format(
                "Sin actividad por más de %d segundos. Tiempo acumulado: %d segundos.",
                timeoutSegundos, segundosAcumulados
        ));

        historialRepository.save(historial);
    }

    /**
     * Marca una orden-área como VENCIDA por exceder SLA
     */
    private void marcarComoVencida(OrdenArea ordenArea, int segundosAcumulados) {
        logger.warn("SLA excedido en orden {} - área {}",
                ordenArea.getOrden().getId(),
                ordenArea.getArea().getNombre());

        EstadoParcial estadoAnterior = ordenArea.getEstadoParcial();
        ordenArea.setEstadoParcial(EstadoParcial.VENCIDA);
        ordenArea.setSegundosAcumulados(segundosAcumulados);
        ordenAreaRepository.save(ordenArea);

        // Registrar en historial
        Usuario sistemUsuario = usuarioRepository.findById(2L)
                .orElse(ordenArea.getAsignadoA());

        Historial historial = new Historial();
        historial.setOrden(ordenArea.getOrden());
        historial.setArea(ordenArea.getArea());
        historial.setActor(sistemUsuario);
        historial.setEvento("SLA_EXCEDIDO");
        historial.setEstadoAnterior(estadoAnterior.toString());
        historial.setEstadoNuevo("VENCIDA");
        historial.setDetalle(String.format(
                "Orden vencida. SLA de %d segundos excedido. Tiempo acumulado: %d segundos.",
                slaSegundos, segundosAcumulados
        ));

        historialRepository.save(historial);
    }

    /**
     * Obtiene estadísticas del temporizador
     */
    public String obtenerEstadisticas() {
        List<OrdenArea> ordenesPendientes = ordenAreaRepository
                .findByEstadoParcial(EstadoParcial.PENDIENTE);

        List<OrdenArea> ordenesVencidas = ordenAreaRepository
                .findByEstadoParcial(EstadoParcial.VENCIDA);

        return String.format(
                "Timeouts: %d, Vencidas: %d, Timeout configurado: %ds, SLA: %ds",
                ordenesPendientes.size(),
                ordenesVencidas.size(),
                timeoutSegundos,
                slaSegundos
        );
    }
}