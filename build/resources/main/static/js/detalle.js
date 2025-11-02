/**
 * Lógica para la página de detalle de orden
 */

// Estado global
let ordenActual = null;
let historialActual = [];
let accionPendiente = null;

// Elementos DOM
const loadingState = document.getElementById('loadingState');
const errorState = document.getElementById('errorState');
const errorMessage = document.getElementById('errorMessage');
const detalleContent = document.getElementById('detalleContent');
const btnRefrescar = document.getElementById('btnRefrescar');

// Modal de confirmación
const modalConfirmar = new bootstrap.Modal(document.getElementById('modalConfirmar'));
const modalConfirmarTitle = document.getElementById('modalConfirmarTitle');
const modalConfirmarMessage = document.getElementById('modalConfirmarMessage');
const observacionesContainer = document.getElementById('observacionesContainer');
const observacionesInput = document.getElementById('observaciones');
const btnConfirmarAccion = document.getElementById('btnConfirmarAccion');
const errorAccion = document.getElementById('errorAccion');

// =============================================================================
// INICIALIZACIÓN
// =============================================================================

document.addEventListener('DOMContentLoaded', () => {
    const ordenId = obtenerOrdenIdDeURL();

    if (!ordenId) {
        mostrarError('ID de orden no válido');
        return;
    }

    inicializarEventListeners();
    cargarDetalle(ordenId);

    // Auto-refresh cada 30 segundos
    setInterval(() => {
        if (ordenActual) {
            cargarDetalle(ordenActual.id, true);
        }
    }, 30000);
});

function inicializarEventListeners() {
    btnRefrescar.addEventListener('click', () => {
        if (ordenActual) {
            cargarDetalle(ordenActual.id);
            mostrarToast('Actualizando...', 'info');
        }
    });

    btnConfirmarAccion.addEventListener('click', ejecutarAccionPendiente);
}

function obtenerOrdenIdDeURL() {
    const params = new URLSearchParams(window.location.search);
    return params.get('id');
}

// =============================================================================
// CARGA DE DATOS
// =============================================================================

async function cargarDetalle(ordenId, silencioso = false) {
    try {
        if (!silencioso) {
            mostrarCargando(true);
        }

        const [detalle, historial] = await Promise.all([
            apiClient.obtenerDetalleOrden(ordenId),
            apiClient.obtenerHistorial(ordenId)
        ]);

        ordenActual = detalle;
        historialActual = historial;

        renderizarDetalle(detalle);
        renderizarHistorial(historial);

        mostrarCargando(false);

    } catch (error) {
        console.error('Error al cargar detalle:', error);
        mostrarError('Error al cargar la orden: ' + (error.message || error));
    }
}

// =============================================================================
// RENDERIZADO
// =============================================================================

function renderizarDetalle(detalle) {
    // Header
    document.getElementById('ordenTitulo').textContent = detalle.titulo;

    const badgeEstado = document.getElementById('badgeEstado');
    badgeEstado.textContent = formatearEstado(detalle.estadoGlobal);
    badgeEstado.className = `badge ${getBadgeClaseEstado(detalle.estadoGlobal)}`;

    const badgePrioridad = document.getElementById('badgePrioridad');
    badgePrioridad.textContent = detalle.prioridad;
    badgePrioridad.className = `badge ${getBadgeClasePrioridad(detalle.prioridad)}`;

    document.getElementById('ordenDescripcion').textContent =
        detalle.descripcion || 'Sin descripción';

    // Información general
    document.getElementById('creadorNombre').textContent = detalle.creadorNombre;
    document.getElementById('creadorEmail').textContent = detalle.creadorEmail;
    document.getElementById('fechaCreacion').textContent = formatearFecha(detalle.creadaEn);
    document.getElementById('fechaActualizacion').textContent = formatearFecha(detalle.actualizadaEn);
    document.getElementById('totalAreas').textContent = detalle.areas.length;

    // Áreas
    renderizarAreas(detalle.areas);
}

function renderizarAreas(areas) {
    const container = document.getElementById('areasContainer');
    const noAreasMessage = document.getElementById('noAreasMessage');

    if (!areas || areas.length === 0) {
        container.innerHTML = '';
        noAreasMessage.classList.remove('d-none');
        return;
    }

    noAreasMessage.classList.add('d-none');

    container.innerHTML = areas.map((area, index) =>
        crearTarjetaArea(area, index)
    ).join('');

    // Agregar event listeners
    areas.forEach((area, index) => {
        agregarEventListenersArea(area, index);
    });
}

function crearTarjetaArea(area, index) {
    const tiempoTranscurrido = calcularTiempoTranscurrido(area);
    const porcentajeSLA = calcularPorcentajeSLA(area);
    const claseProgreso = porcentajeSLA > 80 ? 'danger' : porcentajeSLA > 50 ? 'warning' : '';

    return `
        <div class="area-item" id="area-${index}">
            <div class="area-header" onclick="toggleArea(${index})">
                <div class="d-flex justify-content-between align-items-start">
                    <div class="flex-grow-1">
                        <h5 class="area-title">
                            <i class="bi bi-diagram-3"></i>
                            ${escapeHtml(area.areaNombre)}
                        </h5>
                        <div class="area-meta">
                            <div class="area-meta-item">
                                <i class="bi bi-flag"></i>
                                <span class="badge ${getBadgeClaseEstado(area.estadoParcial)}">
                                    ${formatearEstado(area.estadoParcial)}
                                </span>
                            </div>
                            ${area.agenteNombre ? `
                                <div class="area-meta-item">
                                    <i class="bi bi-person"></i>
                                    <span>${escapeHtml(area.agenteNombre)}</span>
                                </div>
                            ` : `
                                <div class="area-meta-item text-warning">
                                    <i class="bi bi-exclamation-triangle"></i>
                                    <span>Sin agente asignado</span>
                                </div>
                            `}
                            ${area.iniciadaEn ? `
                                <div class="area-meta-item">
                                    <i class="bi bi-clock"></i>
                                    <span>${formatearTiempo(tiempoTranscurrido)}</span>
                                </div>
                            ` : ''}
                        </div>
                    </div>
                    <i class="bi bi-chevron-down" id="chevron-${index}"></i>
                </div>
            </div>
            
            <div class="area-body d-none" id="body-${index}">
                ${area.iniciadaEn && area.estadoParcial !== 'COMPLETADA' &&
    area.estadoParcial !== 'CERRADA_SIN_SOLUCION' ? `
                    <div class="progress-info">
                        <div class="d-flex justify-content-between mb-2">
                            <span><strong>Progreso SLA</strong></span>
                            <span class="text-muted">${porcentajeSLA.toFixed(0)}%</span>
                        </div>
                        <div class="progress-bar-custom">
                            <div class="progress-fill ${claseProgreso}" 
                                 style="width: ${Math.min(porcentajeSLA, 100)}%">
                            </div>
                        </div>
                        <small class="text-muted mt-1 d-block">
                            Tiempo acumulado: ${formatearTiempo(area.segundosAcumulados)}
                        </small>
                    </div>
                ` : ''}
                
                ${area.observaciones ? `
                    <div class="alert alert-info">
                        <i class="bi bi-chat-left-text"></i>
                        <strong>Observaciones:</strong><br>
                        ${escapeHtml(area.observaciones)}
                    </div>
                ` : ''}
                
                <div class="area-actions">
                    ${generarBotonesAccion(area)}
                </div>
                
                ${area.completadaEn ? `
                    <div class="mt-3">
                        <small class="text-muted">
                            <i class="bi bi-check-circle"></i>
                            Completada el ${formatearFecha(area.completadaEn)}
                        </small>
                    </div>
                ` : ''}
            </div>
        </div>
    `;
}

function generarBotonesAccion(area) {
    const botones = [];

    // Botón: Asignar Agente
    if (!area.agenteNombre && area.estadoParcial === 'NUEVA') {
        botones.push(`
            <button class="btn btn-action btn-primary btn-sm" 
                    onclick="asignarAgente(${area.areaId})">
                <i class="bi bi-person-plus"></i> Asignar Agente
            </button>
        `);
    }

    // Botón: Iniciar
    if (area.estadoParcial === 'ASIGNADA' || area.estadoParcial === 'PENDIENTE') {
        botones.push(`
            <button class="btn btn-action btn-iniciar btn-sm" 
                    onclick="iniciarTrabajo(${area.areaId})">
                <i class="bi bi-play-fill"></i> Iniciar Trabajo
            </button>
        `);
    }

    // Botón: Pausar
    if (area.estadoParcial === 'EN_PROGRESO') {
        botones.push(`
            <button class="btn btn-action btn-pausar btn-sm" 
                    onclick="pausarTrabajo(${area.areaId})">
                <i class="bi bi-pause-fill"></i> Pausar
            </button>
        `);
    }

    // Botón: Completar
    if (area.estadoParcial === 'EN_PROGRESO' || area.estadoParcial === 'PENDIENTE') {
        botones.push(`
            <button class="btn btn-action btn-completar btn-sm" 
                    onclick="completarTrabajo(${area.areaId})">
                <i class="bi bi-check-circle-fill"></i> Completar
            </button>
        `);
    }

    // Botón: Cerrar sin solución
    if (area.estadoParcial === 'EN_PROGRESO' || area.estadoParcial === 'PENDIENTE') {
        botones.push(`
            <button class="btn btn-action btn-cerrar btn-sm" 
                    onclick="cerrarSinSolucion(${area.areaId})">
                <i class="bi bi-x-circle-fill"></i> Cerrar sin Solución
            </button>
        `);
    }

    return botones.length > 0 ? botones.join('') :
        '<small class="text-muted">No hay acciones disponibles</small>';
}

// ============================================================================
// HISTORIAL (VERSIÓN RESTAURADA + RESALTADO SEGURO)
// ============================================================================

/**
 * Devuelve una clase para resaltar el evento según su tipo.
 * No lanza errores si `evento` es null/undefined.
 */
function getClaseEvento(evento) {
    if (!evento) return '';

    const e = String(evento).toUpperCase();

    if (e.includes('TIMEOUT') || e.includes('ESCALADO')) {
        return 'timeline-event-critical'; // clase CSS que definiremos en detalle.css
    }
    if (e.includes('ERROR') || e.includes('FALLO')) {
        return 'timeline-event-warning';
    }
    if (e.includes('COMPLET') || e.includes('FINALIZ')) {
        return 'timeline-event-success';
    }
    return '';
}

/**
 * Renderiza el historial usando la estructura original (timeline-item),
 * manteniendo formateo con formatearFechaRelativa(...) y aplicando
 * clases de resaltado desde getClaseEvento.
 */
function renderizarHistorial(historial) {
    const container = document.getElementById('historialContainer');

    if (!historial || historial.length === 0) {
        container.innerHTML = `
            <div class="text-center text-muted py-4">
                <i class="bi bi-clock-history" style="font-size: 2rem;"></i>
                <p class="mt-2 mb-0">Sin historial</p>
            </div>
        `;
        return;
    }

    container.innerHTML = historial.map((evento, index) => {
        // defensivas
        const eventoNombre = evento && evento.evento ? String(evento.evento) : 'Evento';
        const detalle = evento && evento.detalle ? String(evento.detalle) : '';
        const actorNombre = evento && evento.actorNombre ? String(evento.actorNombre) : '';
        const areaNombre = evento && evento.areaNombre ? String(evento.areaNombre) : '';
        const timestamp = evento && evento.timestamp ? evento.timestamp : null;

        const claseResaltado = getClaseEvento(eventoNombre);

        return `
        <div class="timeline-item ${index === 0 ? 'highlight' : ''} ${claseResaltado}">
            <div class="timeline-date">
                ${timestamp ? formatearFechaRelativa(timestamp) : ''}
            </div>
            <div class="timeline-content">
                <div class="timeline-event">
                    ${escapeHtml(eventoNombre).replace(/_/g, ' ')}
                    ${areaNombre ? `
                        <span class="badge bg-secondary badge-sm ms-1">
                            ${escapeHtml(areaNombre)}
                        </span>
                    ` : ''}
                </div>
                <div class="timeline-actor">
                    <i class="bi bi-person"></i>
                    ${escapeHtml(actorNombre)}
                </div>
                ${detalle ? `
                    <div class="timeline-detail">
                        ${escapeHtml(detalle)}
                    </div>
                ` : ''}
                ${(evento && evento.estadoAnterior && evento.estadoNuevo) ? `
                    <div class="mt-2">
                        <span class="badge ${getBadgeClaseEstado(evento.estadoAnterior)}">
                            ${formatearEstado(evento.estadoAnterior)}
                        </span>
                        <i class="bi bi-arrow-right mx-1"></i>
                        <span class="badge ${getBadgeClaseEstado(evento.estadoNuevo)}">
                            ${formatearEstado(evento.estadoNuevo)}
                        </span>
                    </div>
                ` : ''}
            </div>
        </div>
        `;
    }).join('');
}

// =============================================================================
// ACCIONES
// =============================================================================

function toggleArea(index) {
    const body = document.getElementById(`body-${index}`);
    const chevron = document.getElementById(`chevron-${index}`);

    body.classList.toggle('d-none');
    chevron.classList.toggle('bi-chevron-down');
    chevron.classList.toggle('bi-chevron-up');
}

function agregarEventListenersArea(area, index) {
    // Los botones usan onclick en el HTML
    // Esta función está disponible para funcionalidad futura
}

async function asignarAgente(areaId) {
    // Por simplicidad, asignamos al agente correspondiente al área
    // En producción, esto sería un selector
    const agentesMap = {
        1: 3, // Soporte -> Carlos Ramírez
        2: 4, // Técnico -> Ana López
        3: 5  // Administrativo -> Pedro Martínez
    };

    const agenteId = agentesMap[areaId] || 3;

    try {
        await apiClient.asignarAgente(ordenActual.id, {
            areaId: areaId,
            agenteId: agenteId
        });

        mostrarToast('Agente asignado correctamente', 'success');
        cargarDetalle(ordenActual.id);

    } catch (error) {
        mostrarToast('Error al asignar agente: ' + (error.message || error), 'error');
    }
}

function iniciarTrabajo(areaId) {
    accionPendiente = {
        tipo: 'iniciar',
        areaId: areaId,
        requiereObservaciones: false
    };

    modalConfirmarTitle.textContent = 'Iniciar Trabajo';
    modalConfirmarMessage.textContent = '¿Desea iniciar el trabajo en esta área?';
    observacionesContainer.style.display = 'block';
    observacionesInput.value = '';
    observacionesInput.required = false;
    errorAccion.classList.add('d-none');

    modalConfirmar.show();
}

function pausarTrabajo(areaId) {
    accionPendiente = {
        tipo: 'pausar',
        areaId: areaId,
        requiereObservaciones: false
    };

    modalConfirmarTitle.textContent = 'Pausar Trabajo';
    modalConfirmarMessage.textContent = '¿Desea pausar el trabajo en esta área?';
    observacionesContainer.style.display = 'block';
    observacionesInput.value = '';
    observacionesInput.required = false;
    errorAccion.classList.add('d-none');

    modalConfirmar.show();
}

function completarTrabajo(areaId) {
    accionPendiente = {
        tipo: 'completar',
        areaId: areaId,
        requiereObservaciones: false
    };

    modalConfirmarTitle.textContent = 'Completar Trabajo';
    modalConfirmarMessage.textContent = '¿Desea marcar el trabajo como completado?';
    observacionesContainer.style.display = 'block';
    observacionesInput.value = '';
    observacionesInput.required = false;
    errorAccion.classList.add('d-none');

    modalConfirmar.show();
}

function cerrarSinSolucion(areaId) {
    accionPendiente = {
        tipo: 'cerrar',
        areaId: areaId,
        requiereObservaciones: true
    };

    modalConfirmarTitle.textContent = 'Cerrar sin Solución';
    modalConfirmarMessage.textContent = 'Debe especificar el motivo del cierre sin solución.';
    observacionesContainer.style.display = 'block';
    observacionesInput.value = '';
    observacionesInput.required = true;
    errorAccion.classList.add('d-none');

    modalConfirmar.show();
}

async function ejecutarAccionPendiente() {
    if (!accionPendiente) return;

    const observaciones = observacionesInput.value.trim();

    // Validar observaciones si son requeridas
    if (accionPendiente.requiereObservaciones && !observaciones) {
        errorAccion.textContent = 'Las observaciones son obligatorias para esta acción';
        errorAccion.classList.remove('d-none');
        return;
    }

    const datos = {
        areaId: accionPendiente.areaId,
        observaciones: observaciones || null
    };

    try {
        btnConfirmarAccion.disabled = true;
        btnConfirmarAccion.innerHTML = '<i class="bi bi-hourglass-split"></i> Procesando...';

        let resultado;
        const agenteId = obtenerAgenteIdPorArea(accionPendiente.areaId);

        switch (accionPendiente.tipo) {
            case 'iniciar':
                resultado = await apiClient.iniciarTrabajo(ordenActual.id, datos, agenteId);
                break;
            case 'pausar':
                resultado = await apiClient.pausarTrabajo(ordenActual.id, datos, agenteId);
                break;
            case 'completar':
                resultado = await apiClient.completarTrabajo(ordenActual.id, datos, agenteId);
                break;
            case 'cerrar':
                resultado = await apiClient.cerrarSinSolucion(ordenActual.id, datos, agenteId);
                break;
        }

        modalConfirmar.hide();
        mostrarToast('Acción ejecutada correctamente', 'success');
        cargarDetalle(ordenActual.id);

    } catch (error) {
        errorAccion.textContent = error.message || String(error);
        errorAccion.classList.remove('d-none');
    } finally {
        btnConfirmarAccion.disabled = false;
        btnConfirmarAccion.innerHTML = 'Confirmar';
    }
}

// =============================================================================
// UTILIDADES
// =============================================================================

function obtenerAgenteIdPorArea(areaId) {
    const agentesMap = {
        1: 3, // Soporte
        2: 4, // Técnico
        3: 5  // Administrativo
    };
    return agentesMap[areaId] || 3;
}

function calcularTiempoTranscurrido(area) {
    if (!area.iniciadaEn) return 0;

    const ahora = new Date();
    const inicio = new Date(area.iniciadaEn);
    return Math.floor((ahora - inicio) / 1000);
}

function calcularPorcentajeSLA(area) {
    if (!area.iniciadaEn) return 0;

    const sla = 600; // 10 minutos por defecto
    const transcurrido = calcularTiempoTranscurrido(area);
    return (transcurrido / sla) * 100;
}

function formatearTiempo(segundos) {
    if (!segundos) return '0s';

    const horas = Math.floor(segundos / 3600);
    const minutos = Math.floor((segundos % 3600) / 60);
    const segs = segundos % 60;

    const partes = [];
    if (horas > 0) partes.push(`${horas}h`);
    if (minutos > 0) partes.push(`${minutos}m`);
    if (segs > 0 || partes.length === 0) partes.push(`${segs}s`);

    return partes.join(' ');
}

function mostrarCargando(mostrar) {
    if (mostrar) {
        loadingState.classList.remove('d-none');
        errorState.classList.add('d-none');
        detalleContent.classList.add('d-none');
    } else {
        loadingState.classList.add('d-none');
        detalleContent.classList.remove('d-none');
    }
}

function mostrarError(mensaje) {
    errorMessage.textContent = mensaje;
    errorState.classList.remove('d-none');
    loadingState.classList.add('d-none');
    detalleContent.classList.add('d-none');
}
