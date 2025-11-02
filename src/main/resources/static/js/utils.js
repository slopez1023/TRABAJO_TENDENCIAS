/**
 * Utilidades generales
 */

// Formatear fecha
function formatearFecha(fechaISO) {
    if (!fechaISO) return '-';

    const fecha = new Date(fechaISO);
    const opciones = {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    };

    return fecha.toLocaleDateString('es-ES', opciones);
}

// Formatear fecha relativa (hace X tiempo)
function formatearFechaRelativa(fechaISO) {
    if (!fechaISO) return '-';

    const fecha = new Date(fechaISO);
    const ahora = new Date();
    const diff = ahora - fecha;

    const segundos = Math.floor(diff / 1000);
    const minutos = Math.floor(segundos / 60);
    const horas = Math.floor(minutos / 60);
    const dias = Math.floor(horas / 24);

    if (dias > 7) return formatearFecha(fechaISO);
    if (dias > 0) return `Hace ${dias} día${dias > 1 ? 's' : ''}`;
    if (horas > 0) return `Hace ${horas} hora${horas > 1 ? 's' : ''}`;
    if (minutos > 0) return `Hace ${minutos} minuto${minutos > 1 ? 's' : ''}`;
    return 'Hace un momento';
}

// Obtener clase de badge según estado
function getBadgeClaseEstado(estado) {
    return `badge-estado-${estado}`;
}

// Obtener clase de badge según prioridad
function getBadgeClasePrioridad(prioridad) {
    return `badge-prioridad-${prioridad}`;
}

// Obtener icono según prioridad
function getIconoPrioridad(prioridad) {
    const iconos = {
        'BAJA': 'bi-flag',
        'MEDIA': 'bi-flag-fill',
        'ALTA': 'bi-exclamation-triangle-fill',
        'URGENTE': 'bi-lightning-fill'
    };
    return iconos[prioridad] || 'bi-flag';
}

// Formatear estado para mostrar
function formatearEstado(estado) {
    return estado.replace(/_/g, ' ').toLowerCase()
        .replace(/\b\w/g, l => l.toUpperCase());
}

// Mostrar toast de notificación
function mostrarToast(mensaje, tipo = 'info') {
    // Crear toast si no existe el contenedor
    let toastContainer = document.getElementById('toastContainer');
    if (!toastContainer) {
        toastContainer = document.createElement('div');
        toastContainer.id = 'toastContainer';
        toastContainer.className = 'toast-container position-fixed top-0 end-0 p-3';
        toastContainer.style.zIndex = '9999';
        document.body.appendChild(toastContainer);
    }

    const toastId = 'toast-' + Date.now();
    const bgClass = tipo === 'success' ? 'bg-success' :
        tipo === 'error' ? 'bg-danger' : 'bg-info';

    const toastHTML = `
        <div id="${toastId}" class="toast ${bgClass} text-white" role="alert">
            <div class="toast-body">
                ${mensaje}
            </div>
        </div>
    `;

    toastContainer.insertAdjacentHTML('beforeend', toastHTML);

    const toastElement = document.getElementById(toastId);
    const toast = new bootstrap.Toast(toastElement, { delay: 3000 });
    toast.show();

    toastElement.addEventListener('hidden.bs.toast', () => {
        toastElement.remove();
    });
}

// Debounce para búsqueda
function debounce(func, wait) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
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