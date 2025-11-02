/**
 * Cliente API para comunicación con el backend
 */

const API_BASE_URL = '/api';

class ApiClient {

    // Obtener todas las órdenes
    async obtenerOrdenes() {
        try {
            const response = await fetch(`${API_BASE_URL}/ordenes`);
            if (!response.ok) throw new Error('Error al obtener órdenes');
            return await response.json();
        } catch (error) {
            console.error('Error:', error);
            throw error;
        }
    }

    // Obtener detalle de una orden
    async obtenerDetalleOrden(id) {
        try {
            const response = await fetch(`${API_BASE_URL}/ordenes/${id}`);
            if (!response.ok) throw new Error('Error al obtener detalle');
            return await response.json();
        } catch (error) {
            console.error('Error:', error);
            throw error;
        }
    }

    // Obtener historial de una orden
    async obtenerHistorial(id) {
        try {
            const response = await fetch(`${API_BASE_URL}/ordenes/${id}/historial`);
            if (!response.ok) throw new Error('Error al obtener historial');
            return await response.json();
        } catch (error) {
            console.error('Error:', error);
            throw error;
        }
    }

    // Crear nueva orden
    async crearOrden(datos) {
        try {
            const response = await fetch(`${API_BASE_URL}/ordenes`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(datos)
            });

            if (!response.ok) {
                const error = await response.json();
                throw new Error(error.message || 'Error al crear orden');
            }

            return await response.json();
        } catch (error) {
            console.error('Error:', error);
            throw error;
        }
    }

    // Obtener órdenes activas
    async obtenerOrdenesActivas() {
        try {
            const response = await fetch(`${API_BASE_URL}/ordenes/activas`);
            if (!response.ok) throw new Error('Error al obtener órdenes activas');
            return await response.json();
        } catch (error) {
            console.error('Error:', error);
            throw error;
        }
    }
    // =========================================================================
    // ACCIONES DE GESTIÓN DE ESTADO
    // =========================================================================

    // Asignar área a una orden
    async asignarArea(ordenId, datos) {
        try {
            const response = await fetch(`${API_BASE_URL}/ordenes/${ordenId}/asignar-area`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'X-User-Id': '1' // Despachador por defecto
                },
                body: JSON.stringify(datos)
            });

            if (!response.ok) {
                const error = await response.json();
                throw new Error(error.message || 'Error al asignar área');
            }

            return await response.json();
        } catch (error) {
            console.error('Error:', error);
            throw error;
        }
    }

    // Asignar agente a un área
    async asignarAgente(ordenId, datos) {
        try {
            const response = await fetch(`${API_BASE_URL}/ordenes/${ordenId}/asignar-agente`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'X-User-Id': '1'
                },
                body: JSON.stringify(datos)
            });

            if (!response.ok) {
                const error = await response.json();
                throw new Error(error.message || 'Error al asignar agente');
            }

            return await response.json();
        } catch (error) {
            console.error('Error:', error);
            throw error;
        }
    }

    // Iniciar trabajo
    async iniciarTrabajo(ordenId, datos, agenteId = 3) {
        try {
            const response = await fetch(`${API_BASE_URL}/ordenes/${ordenId}/iniciar`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                    'X-User-Id': agenteId.toString()
                },
                body: JSON.stringify(datos)
            });

            if (!response.ok) {
                const error = await response.json();
                throw new Error(error.message || 'Error al iniciar trabajo');
            }

            return await response.json();
        } catch (error) {
            console.error('Error:', error);
            throw error;
        }
    }

    // Pausar trabajo
    async pausarTrabajo(ordenId, datos, agenteId = 3) {
        try {
            const response = await fetch(`${API_BASE_URL}/ordenes/${ordenId}/pausar`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                    'X-User-Id': agenteId.toString()
                },
                body: JSON.stringify(datos)
            });

            if (!response.ok) {
                const error = await response.json();
                throw new Error(error.message || 'Error al pausar trabajo');
            }

            return await response.json();
        } catch (error) {
            console.error('Error:', error);
            throw error;
        }
    }

    // Completar trabajo
    async completarTrabajo(ordenId, datos, agenteId = 3) {
        try {
            const response = await fetch(`${API_BASE_URL}/ordenes/${ordenId}/completar`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                    'X-User-Id': agenteId.toString()
                },
                body: JSON.stringify(datos)
            });

            if (!response.ok) {
                const error = await response.json();
                throw new Error(error.message || 'Error al completar trabajo');
            }

            return await response.json();
        } catch (error) {
            console.error('Error:', error);
            throw error;
        }
    }

    // Cerrar sin solución
    async cerrarSinSolucion(ordenId, datos, agenteId = 3) {
        try {
            const response = await fetch(`${API_BASE_URL}/ordenes/${ordenId}/cerrar-sin-solucion`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                    'X-User-Id': agenteId.toString()
                },
                body: JSON.stringify(datos)
            });

            if (!response.ok) {
                const error = await response.json();
                throw new Error(error.message || 'Error al cerrar orden');
            }

            return await response.json();
        } catch (error) {
            console.error('Error:', error);
            throw error;
        }
    }
}



// Instancia global del cliente API
const apiClient = new ApiClient();
