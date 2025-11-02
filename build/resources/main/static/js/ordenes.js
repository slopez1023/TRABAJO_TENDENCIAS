/**
 * Lógica principal para gestión de órdenes
 */

// Estado global de la aplicación
let ordenesData = [];
let ordenesFiltradasCache = [];

// Elementos DOM
const kpiTotal = document.getElementById('kpiTotal');
const kpiEnProceso = document.getElementById('kpiEnProceso');
const kpiCompletadas = document.getElementById('kpiCompletadas');
const kpiCerradas = document.getElementById('kpiCerradas');
const ordenesContainer = document.getElementById('ordenesContainer');
const loadingSpinner = document.getElementById('loadingSpinner');
const emptyState = document.getElementById('emptyState');
const filtroEstado = document.getElementById('filtroEstado');
const filtroPrioridad = document.getElementById('filtroPrioridad');
const busqueda = document.getElementById('busqueda');
const btnLimpiarFiltros = document.getElementById('btnLimpiarFiltros');
const btnRefrescar = document.getElementById('btnRefrescar');
const btnCrearOrden = document.getElementById('btnCrearOrden');
const formNuevaOrden = document.getElementById('formNuevaOrden');

// =============================================================================
// INICIALIZACIÓN
// =============================================================================

document.addEventListener('DOMContentLoaded', () => {
    inicializarEventListeners();
    cargarOrdenes();
});

function inicializarEventListeners() {
    // Filtros
    filtroEstado.addEventListener('change', aplicarFiltros);
    filtroPrioridad.addEventListener('change', aplicarFiltros);
    busqueda.addEventListener('input', debounce(aplicarFiltros, 300));

    // Botones
    btnLimpiarFiltros.addEventListener('click', limpiarFiltros);
    btnRefrescar.addEventListener('click', () => {
        mostrarToast('Actualizando órdenes...', 'info');
        cargarOrdenes();
    });

    // Modal nueva orden
    btnCrearOrden.addEventListener('click', crearNuevaOrden);

    // Cerrar modal al presionar Enter en el formulario
    formNuevaOrden.addEventListener('submit', (e) => {
        e.preventDefault();
        crearNuevaOrden();
    });
}

// =============================================================================
// CARGA DE DATOS
// =============================================================================

async function cargarOrdenes() {
    try {
        mostrarCargando(true);
        ordenesData = await apiClient.obtenerOrdenes();
        ordenesFiltradasCache = [...ordenesData];

        actualizarKPIs(ordenesData);
        aplicarFiltros();
        mostrarCargando(false);

    } catch (error) {
        console.error('Error al cargar órdenes:', error);
        mostrarToast('Error al cargar las órdenes', 'error');
        mostrarCargando(false);
        mostrarEstadoVacio(true);
    }
}

// =============================================================================
// ACTUALIZACIÓN DE KPIs
// =============================================================================

function actualizarKPIs(ordenes) {
    const total = ordenes.length;
    const enProceso = ordenes.filter(o =>
        o.estadoGlobal === 'EN_PROCESO' ||
        o.estadoGlobal === 'PARCIALMENTE_COMPLETADA' ||
        o.estadoGlobal === 'NUEVA'
    ).length;
    const completadas = ordenes.filter(o => o.estadoGlobal === 'COMPLETADA').length;
    const cerradas = ordenes.filter(o => o.estadoGlobal === 'CERRADA').length;

    // Animación de contador
    animarContador(kpiTotal, total);
    animarContador(kpiEnProceso, enProceso);
    animarContador(kpiCompletadas, completadas);
    animarContador(kpiCerradas, cerradas);
}

function animarContador(elemento, valorFinal) {
    const valorInicial = parseInt(elemento.textContent) || 0;
    const duracion = 500; // ms
    const pasos = 20;
    const incremento = (valorFinal - valorInicial) / pasos;
    const intervalo = duracion / pasos;

    let paso = 0;
    const timer = setInterval(() => {
        paso++;
        const valorActual = Math.round(valorInicial + (incremento * paso));
        elemento.textContent = valorActual;

        if (paso >= pasos) {
            clearInterval(timer);
            elemento.textContent = valorFinal;
        }
    }, intervalo);
}

// =============================================================================
// FILTROS
// =============================================================================

function aplicarFiltros() {
    const estado = filtroEstado.value;
    const prioridad = filtroPrioridad.value;
    const textoBusqueda = busqueda.value.toLowerCase().trim();

    ordenesFiltradasCache = ordenesData.filter(orden => {
        // Filtro por estado
        if (estado && orden.estadoGlobal !== estado) {
            return false;
        }

        // Filtro por prioridad
        if (prioridad && orden.prioridad !== prioridad) {
            return false;
        }

        // Filtro por búsqueda de texto
        if (textoBusqueda) {
            const tituloMatch = orden.titulo.toLowerCase().includes(textoBusqueda);
            const descripcionMatch = orden.descripcion &&
                orden.descripcion.toLowerCase().includes(textoBusqueda);

            if (!tituloMatch && !descripcionMatch) {
                return false;
            }
        }

        return true;
    });

    renderizarOrdenes(ordenesFiltradasCache);
}

function limpiarFiltros() {
    filtroEstado.value = '';
    filtroPrioridad.value = '';
    busqueda.value = '';
    aplicarFiltros();
    mostrarToast('Filtros limpiados', 'info');
}

// =============================================================================
// RENDERIZADO DE ÓRDENES
// =============================================================================

function renderizarOrdenes(ordenes) {
    if (ordenes.length === 0) {
        mostrarEstadoVacio(true);
        return;
    }

    mostrarEstadoVacio(false);

    ordenesContainer.innerHTML = ordenes.map(orden => crearTarjetaOrden(orden)).join('');

    // Agregar event listeners a las tarjetas
    document.querySelectorAll('.order-card').forEach(card => {
        card.addEventListener('click', () => {
            const ordenId = card.dataset.ordenId;
            window.location.href = `/detalle.html?id=${ordenId}`;
        });

    });
}

function crearTarjetaOrden(orden) {
    return `
        <div class="col-12 col-md-6 col-lg-4">
            <div class="card order-card" data-orden-id="${orden.id}">
                <div class="order-card-header">
                    <div class="d-flex justify-content-between align-items-start">
                        <h5 class="order-card-title mb-0">${escapeHtml(orden.titulo)}</h5>
                        <span class="badge ${getBadgeClasePrioridad(orden.prioridad)} ms-2">
                            <i class="${getIconoPrioridad(orden.prioridad)}"></i>
                            ${orden.prioridad}
                        </span>
                    </div>
                </div>
                <div class="order-card-body">
                    <div class="order-meta">
                        <div class="order-meta-item">
                            <i class="bi bi-person"></i>
                            <span>${escapeHtml(orden.creadorNombre)}</span>
                        </div>
                        <div class="order-meta-item">
                            <i class="bi bi-calendar3"></i>
                            <span>${formatearFechaRelativa(orden.creadaEn)}</span>
                        </div>
                        <div class="order-meta-item">
                            <i class="bi bi-diagram-3"></i>
                            <span>${orden.areasAsignadas} área${orden.areasAsignadas !== 1 ? 's' : ''}</span>
                        </div>
                    </div>
                    
                    ${orden.descripcion ? `
                        <p class="order-description">${escapeHtml(orden.descripcion)}</p>
                    ` : ''}
                    
                    <div class="d-flex justify-content-between align-items-center mt-3">
                        <span class="badge ${getBadgeClaseEstado(orden.estadoGlobal)}">
                            ${formatearEstado(orden.estadoGlobal)}
                        </span>
                        <small class="text-muted">
                            <i class="bi bi-clock"></i>
                            ${formatearFecha(orden.actualizadaEn)}
                        </small>
                    </div>
                </div>
            </div>
        </div>
    `;
}

// =============================================================================
// DETALLE DE ORDEN
// =============================================================================

async function mostrarDetalleOrden(ordenId) {
    try {
        const modal = new bootstrap.Modal(document.getElementById('modalDetalleOrden'));
        const modalBody = document.getElementById('modalDetalleBody');
        const modalTitle = document.getElementById('modalDetalleTitle');

        // Mostrar loading
        modalBody.innerHTML = `
            <div class="text-center py-5">
                <div class="spinner-border text-primary" role="status">
                    <span class="visually-hidden">Cargando...</span>
                </div>
                <p class="mt-2">Cargando detalle...</p>
            </div>
        `;

        modal.show();

        // Cargar datos
        const [detalle, historial] = await Promise.all([
            apiClient.obtenerDetalleOrden(ordenId),
            apiClient.obtenerHistorial(ordenId)
        ]);

        // Actualizar título
        modalTitle.textContent = detalle.titulo;

        // Renderizar contenido
        modalBody.innerHTML = crearContenidoDetalle(detalle, historial);

    } catch (error) {
        console.error('Error al cargar detalle:', error);
        mostrarToast('Error al cargar el detalle de la orden', 'error');
    }
}

function crearContenidoDetalle(detalle, historial) {
    return `
        <!-- Información General -->
        <div class="mb-4">
            <h6 class="text-muted mb-3">
                <i class="bi bi-info-circle"></i> Información General
            </h6>
            <div class="row g-3">
                <div class="col-6">
                    <strong>Estado:</strong><br>
                    <span class="badge ${getBadgeClaseEstado(detalle.estadoGlobal)} mt-1">
                        ${formatearEstado(detalle.estadoGlobal)}
                    </span>
                </div>
                <div class="col-6">
                    <strong>Prioridad:</strong><br>
                    <span class="badge ${getBadgeClasePrioridad(detalle.prioridad)} mt-1">
                        ${detalle.prioridad}
                    </span>
                </div>
                <div class="col-6">
                    <strong>Creador:</strong><br>
                    ${escapeHtml(detalle.creadorNombre)}<br>
                    <small class="text-muted">${escapeHtml(detalle.creadorEmail)}</small>
                </div>
                <div class="col-6">
                    <strong>Creada:</strong><br>
                    ${formatearFecha(detalle.creadaEn)}
                </div>
            </div>
        </div>
        
        ${detalle.descripcion ? `
            <div class="mb-4">
                <h6 class="text-muted mb-2">
                    <i class="bi bi-card-text"></i> Descripción
                </h6>
                <p class="mb-0">${escapeHtml(detalle.descripcion)}</p>
            </div>
        ` : ''}
        
        <!-- Áreas Asignadas -->
        ${detalle.areas && detalle.areas.length > 0 ? `
            <div class="mb-4">
                <h6 class="text-muted mb-3">
                    <i class="bi bi-diagram-3"></i> Áreas Asignadas (${detalle.areas.length})
                </h6>
                <div class="row g-2">
                    ${detalle.areas.map(area => `
                        <div class="col-12">
                            <div class="card">
                                <div class="card-body py-2">
                                    <div class="d-flex justify-content-between align-items-center">
                                        <div>
                                            <strong>${escapeHtml(area.areaNombre)}</strong>
                                            ${area.agenteNombre ? `
                                                <br><small class="text-muted">
                                                    <i class="bi bi-person"></i> ${escapeHtml(area.agenteNombre)}
                                                </small>
                                            ` : ''}
                                        </div>
                                        <span class="badge ${getBadgeClaseEstado(area.estadoParcial)}">
                                            ${formatearEstado(area.estadoParcial)}
                                        </span>
                                    </div>
                                    ${area.observaciones ? `
                                        <small class="text-muted d-block mt-1">
                                            <i class="bi bi-chat-left-text"></i> ${escapeHtml(area.observaciones)}
                                        </small>
                                    ` : ''}
                                </div>
                            </div>
                        </div>
                    `).join('')}
                </div>
            </div>
        ` : ''}
        
        <!-- Historial -->
        ${historial && historial.length > 0 ? `
            <div class="mb-2">
                <h6 class="text-muted mb-3">
                    <i class="bi bi-clock-history"></i> Historial (${historial.length} eventos)
                </h6>
                <div class="timeline">
                    ${historial.map(evento => `
                        <div class="timeline-item">
                            <div class="timeline-date">
                                ${formatearFecha(evento.timestamp)}
                            </div>
                            <div class="timeline-content">
                                <strong>${evento.evento.replace(/_/g, ' ')}</strong>
                                ${evento.areaNombre ? `
                                    <span class="badge bg-secondary badge-sm ms-1">${escapeHtml(evento.areaNombre)}</span>
                                ` : ''}
                                <br>
                                <small class="text-muted">
                                    Por: ${escapeHtml(evento.actorNombre)}
                                </small>
                                ${evento.detalle ? `
                                    <div class="mt-1">
                                        <small>${escapeHtml(evento.detalle)}</small>
                                    </div>
                                ` : ''}
                            </div>
                        </div>
                    `).join('')}
                </div>
            </div>
        ` : ''}
    `;
}

// =============================================================================
// CREAR NUEVA ORDEN
// =============================================================================

async function crearNuevaOrden() {
    const titulo = document.getElementById('titulo').value.trim();
    const descripcion = document.getElementById('descripcion').value.trim();
    const prioridad = document.getElementById('prioridad').value;
    const errorDiv = document.getElementById('errorCrearOrden');

    // Validación
    if (!titulo) {
        mostrarError(errorDiv, 'El título es obligatorio');
        return;
    }

    if (titulo.length > 255) {
        mostrarError(errorDiv, 'El título no puede exceder 255 caracteres');
        return;
    }

    try {
        // Deshabilitar botón
        btnCrearOrden.disabled = true;
        btnCrearOrden.innerHTML = '<i class="bi bi-hourglass-split"></i> Creando...';

        // Crear orden (creadorId = 1 por defecto - Juan Pérez)
        const nuevaOrden = await apiClient.crearOrden({
            titulo,
            descripcion: descripcion || null,
            creadorId: 1,
            prioridad
        });

        // Cerrar modal
        const modal = bootstrap.Modal.getInstance(document.getElementById('modalNuevaOrden'));
        modal.hide();

        // Limpiar formulario
        formNuevaOrden.reset();
        errorDiv.classList.add('d-none');

        // Recargar lista
        await cargarOrdenes();

        mostrarToast('Orden creada exitosamente', 'success');

    } catch (error) {
        console.error('Error al crear orden:', error);
        mostrarError(errorDiv, error.message || 'Error al crear la orden');
    } finally {
        // Rehabilitar botón
        btnCrearOrden.disabled = false;
        btnCrearOrden.innerHTML = '<i class="bi bi-check-lg"></i> Crear Orden';
    }
}

function mostrarError(elemento, mensaje) {
    elemento.textContent = mensaje;
    elemento.classList.remove('d-none');

    setTimeout(() => {
        elemento.classList.add('d-none');
    }, 5000);
}

// =============================================================================
// UTILIDADES UI
// =============================================================================

function mostrarCargando(mostrar) {
    if (mostrar) {
        loadingSpinner.classList.remove('d-none');
        ordenesContainer.classList.add('d-none');
        emptyState.classList.add('d-none');
    } else {
        loadingSpinner.classList.add('d-none');
        ordenesContainer.classList.remove('d-none');
    }
}

function mostrarEstadoVacio(mostrar) {
    if (mostrar) {
        emptyState.classList.remove('d-none');
        ordenesContainer.innerHTML = '';
    } else {
        emptyState.classList.add('d-none');
    }
}

function escapeHtml(text) {
    if (!text) return '';
    const map = {
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#039;'
    };
    return text.replace(/[&<>"']/g, m => map[m]);
}