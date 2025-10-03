// ========================================
// GESTIÓN DE TICKETS ADMIN
// ========================================

let todosLosTickets = [];
let filtroActual = 'todos';

document.addEventListener('DOMContentLoaded', () => {
    cargarTickets();
    setupFiltros();
    setupBuscador();

    // Verificar si hay un ID en la URL para abrir directamente
    const urlParams = new URLSearchParams(window.location.search);
    const ticketId = urlParams.get('id');
    if (ticketId) {
        setTimeout(() => abrirModalTicket(ticketId), 500);
    }
});

// ========================================
// CARGAR TICKETS
// ========================================

async function cargarTickets(filtro = 'todos') {
    const container = document.getElementById('ticketsList');
    filtroActual = filtro;

    try {
        let url = '/api/admin/tickets';

        if (filtro === 'sin-asignar') {
            url = '/api/admin/tickets/sin-asignar';
        } else if (filtro === 'mis-tickets') {
            url = '/api/admin/tickets/mis-tickets';
        } else if (filtro !== 'todos') {
            url = `/api/admin/tickets/estado/${filtro}`;
        }

        const response = await fetch(url);

        if (!response.ok) {
            throw new Error('Error al cargar tickets');
        }

        todosLosTickets = await response.json();

        mostrarTickets(todosLosTickets);

    } catch (error) {
        console.error('Error:', error);
        container.innerHTML = `
            <div class="empty-state error">
                <i class="fa-solid fa-exclamation-triangle"></i>
                <p>Error al cargar tickets</p>
            </div>
        `;
    }
}

function mostrarTickets(tickets) {
    const container = document.getElementById('ticketsList');

    if (tickets.length === 0) {
        container.innerHTML = `
            <div class="empty-state">
                <i class="fa-solid fa-inbox"></i>
                <p>No hay tickets con este filtro</p>
            </div>
        `;
        return;
    }

    container.innerHTML = tickets.map(ticket => `
        <div class="ticket-card" onclick="abrirModalTicket(${ticket.id})">
            <div class="ticket-header">
                <div class="ticket-title">
                    <span class="ticket-id">#${ticket.id}</span> ${ticket.titulo}
                </div>
                <div class="ticket-badges">
                    <span class="badge badge-${ticket.categoria}">${traducirCategoria(ticket.categoria)}</span>
                    <span class="badge badge-${ticket.estado}">${traducirEstado(ticket.estado)}</span>
                    <span class="badge badge-${ticket.prioridad}">${traducirPrioridad(ticket.prioridad)}</span>
                </div>
            </div>
            <div class="ticket-description">
                ${ticket.descripcion.substring(0, 200)}${ticket.descripcion.length > 200 ? '...' : ''}
            </div>
            <div class="ticket-footer">
                <span><i class="fa-solid fa-user"></i> ${ticket.usuario.nombre}</span>
                <span><i class="fa-solid fa-envelope"></i> ${ticket.usuario.email}</span>
                <span><i class="fa-solid fa-clock"></i> ${formatearFecha(ticket.fechaCreacion)}</span>
                ${ticket.adminAsignado ?
        `<span class="badge badge-success"><i class="fa-solid fa-user-check"></i> ${ticket.adminAsignado.nombre}</span>` :
        `<span class="badge badge-warning"><i class="fa-solid fa-user-clock"></i> Sin asignar</span>`
    }
            </div>
        </div>
    `).join('');
}

// ========================================
// MODAL DE GESTIÓN
// ========================================

async function abrirModalTicket(ticketId) {
    const modal = document.getElementById('ticketModal');
    const modalBody = document.getElementById('ticketModalBody');

    modal.classList.remove('hidden');
    modalBody.innerHTML = '<div class="loading"><i class="fa-solid fa-spinner fa-spin"></i> Cargando...</div>';

    try {
        const response = await fetch(`/api/admin/tickets`);
        const tickets = await response.json();
        const ticket = tickets.find(t => t.id == ticketId);

        if (!ticket) {
            throw new Error('Ticket no encontrado');
        }

        // Cargar historial
        const historialResponse = await fetch(`/api/admin/tickets/${ticketId}/historial`);
        const historial = await historialResponse.json();

        modalBody.innerHTML = `
            <div class="ticket-detail">
                <!-- Header -->
                <div class="ticket-detail-header">
                    <div>
                        <h4>#${ticket.id} - ${ticket.titulo}</h4>
                        <div class="ticket-badges" style="margin-top: 10px;">
                            <span class="badge badge-${ticket.categoria}">${traducirCategoria(ticket.categoria)}</span>
                            <span class="badge badge-${ticket.estado}">${traducirEstado(ticket.estado)}</span>
                            <span class="badge badge-${ticket.prioridad}">${traducirPrioridad(ticket.prioridad)}</span>
                        </div>
                    </div>
                </div>

                <!-- Info Usuario -->
                <div class="ticket-info-section">
                    <h5><i class="fa-solid fa-user"></i> Información del Usuario</h5>
                    <p><strong>Nombre:</strong> ${ticket.usuario.nombre}</p>
                    <p><strong>Email:</strong> <a href="mailto:${ticket.usuario.email}">${ticket.usuario.email}</a></p>
                    <p><strong>Fecha creación:</strong> ${new Date(ticket.fechaCreacion).toLocaleString('es-ES')}</p>
                </div>

                <!-- Descripción -->
                <div class="ticket-info-section">
                    <h5><i class="fa-solid fa-align-left"></i> Descripción del Problema</h5>
                    <p>${ticket.descripcion}</p>
                </div>

                <!-- Respuesta del Bot -->
                ${ticket.respuestaBot ? `
                    <div class="ticket-info-section">
                        <h5><i class="fa-solid fa-robot"></i> Respuesta Automática del Bot</h5>
                        <div class="bot-response-box">
                            ${ticket.respuestaBot}
                        </div>
                    </div>
                ` : ''}

                <!-- Comentario Admin Actual -->
                ${ticket.comentarioAdmin ? `
                    <div class="ticket-info-section">
                        <h5><i class="fa-solid fa-comment"></i> Última Respuesta Enviada</h5>
                        <div class="admin-comment-box">
                            ${ticket.comentarioAdmin}
                        </div>
                    </div>
                ` : ''}

                <!-- Admin Asignado -->
                ${ticket.adminAsignado ? `
                    <div class="ticket-info-section">
                        <h5><i class="fa-solid fa-user-check"></i> Asignado a</h5>
                        <p>${ticket.adminAsignado.nombre} - ${new Date(ticket.fechaAsignacion).toLocaleString('es-ES')}</p>
                    </div>
                ` : ''}

                <!-- Acciones Rápidas -->
                <div class="ticket-actions">
                    <h5><i class="fa-solid fa-bolt"></i> Acciones Rápidas</h5>
                    <div class="actions-grid">
                        ${!ticket.adminAsignado ? `
                            <button class="btn-primary" onclick="tomarTicketModal(${ticket.id})">
                                <i class="fa-solid fa-hand"></i> Asignarme este Ticket
                            </button>
                        ` : ''}
                        
                        ${ticket.estado !== 'EN_PROCESO' && ticket.estado !== 'CERRADO' && ticket.estado !== 'RESUELTO' ? `
                            <button class="btn-action btn-process" onclick="cambiarEstadoRapido(${ticket.id}, 'EN_PROCESO')">
                                <i class="fa-solid fa-play"></i> Poner en Proceso
                            </button>
                        ` : ''}
                        
                        ${ticket.estado !== 'RESUELTO' && ticket.estado !== 'CERRADO' ? `
                            <button class="btn-action btn-resolve" onclick="cambiarEstadoRapido(${ticket.id}, 'RESUELTO')">
                                <i class="fa-solid fa-check"></i> Marcar como Resuelto
                            </button>
                        ` : ''}
                        
                        ${ticket.estado !== 'CERRADO' ? `
                            <button class="btn-action btn-close" onclick="cambiarEstadoRapido(${ticket.id}, 'CERRADO')">
                                <i class="fa-solid fa-times"></i> Cerrar Ticket
                            </button>
                        ` : ''}
                    </div>
                </div>

                <!-- Cambiar Estado -->
                <div class="ticket-action-section">
                    <h5><i class="fa-solid fa-edit"></i> Cambiar Estado</h5>
                    <select id="nuevoEstado" class="form-control">
                        <option value="ABIERTO" ${ticket.estado === 'ABIERTO' ? 'selected' : ''}>Abierto</option>
                        <option value="EN_PROCESO" ${ticket.estado === 'EN_PROCESO' ? 'selected' : ''}>En Proceso</option>
                        <option value="ESPERANDO_USUARIO" ${ticket.estado === 'ESPERANDO_USUARIO' ? 'selected' : ''}>Esperando Usuario</option>
                        <option value="RESUELTO" ${ticket.estado === 'RESUELTO' ? 'selected' : ''}>Resuelto</option>
                        <option value="CERRADO" ${ticket.estado === 'CERRADO' ? 'selected' : ''}>Cerrado</option>
                    </select>
                </div>

                <!-- Cambiar Prioridad -->
                <div class="ticket-action-section">
                    <h5><i class="fa-solid fa-exclamation-triangle"></i> Cambiar Prioridad</h5>
                    <select id="nuevaPrioridad" class="form-control">
                        <option value="BAJA" ${ticket.prioridad === 'BAJA' ? 'selected' : ''}>Baja</option>
                        <option value="MEDIA" ${ticket.prioridad === 'MEDIA' ? 'selected' : ''}>Media</option>
                        <option value="ALTA" ${ticket.prioridad === 'ALTA' ? 'selected' : ''}>Alta</option>
                    </select>
                    <button class="btn-secondary" style="margin-top: 10px;" onclick="cambiarPrioridad(${ticket.id})">
                        <i class="fa-solid fa-save"></i> Actualizar Prioridad
                    </button>
                </div>

                <!-- Agregar Comentario/Respuesta -->
                <div class="ticket-action-section">
                    <h5><i class="fa-solid fa-reply"></i> Enviar Respuesta al Usuario</h5>
                    <textarea id="comentarioAdmin" class="form-control" rows="5" 
                              placeholder="Escribe tu respuesta aquí. Se enviará por correo al usuario..."></textarea>
                    <button class="btn-primary" style="margin-top: 10px;" onclick="enviarRespuesta(${ticket.id})">
                        <i class="fa-solid fa-paper-plane"></i> Enviar Respuesta por Email
                    </button>
                </div>

                <!-- Historial -->
                <div class="ticket-historial">
                    <h5><i class="fa-solid fa-history"></i> Historial de Cambios</h5>
                    ${historial.length === 0 ?
            '<p class="text-muted">No hay historial disponible</p>' :
            historial.map(h => `
                            <div class="historial-item">
                                <div class="historial-icon">
                                    <i class="fa-solid fa-${getIconoAccion(h.accion)}"></i>
                                </div>
                                <div class="historial-content">
                                    <strong>${h.accion}</strong>
                                    ${h.administrador ? `<small>por ${h.administrador.nombre}</small>` : ''}
                                    ${h.estadoAnterior ? `<p>Estado: ${traducirEstado(h.estadoAnterior)} → ${traducirEstado(h.estadoNuevo)}</p>` : ''}
                                    ${h.comentario ? `<p class="historial-comment">${h.comentario}</p>` : ''}
                                    <small class="historial-fecha">${formatearFechaCompleta(h.fecha)}</small>
                                </div>
                            </div>
                        `).join('')
        }
                </div>

                <!-- Botón Guardar Estado -->
                <div style="margin-top: 30px; text-align: center;">
                    <button class="btn-primary btn-lg" onclick="guardarCambios(${ticket.id})">
                        <i class="fa-solid fa-save"></i> Guardar Estado
                    </button>
                </div>
            </div>
        `;

    } catch (error) {
        console.error('Error:', error);
        modalBody.innerHTML = `
            <div class="empty-state error">
                <i class="fa-solid fa-exclamation-triangle"></i>
                <p>Error al cargar detalles del ticket</p>
            </div>
        `;
    }
}

function cerrarModal() {
    document.getElementById('ticketModal').classList.add('hidden');
    cargarTickets(filtroActual);
}

// ========================================
// ACCIONES
// ========================================

async function tomarTicketModal(ticketId) {
    try {
        const response = await fetch(`/api/admin/tickets/${ticketId}/tomar`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' }
        });

        if (!response.ok) throw new Error('Error');

        mostrarNotificacion('Ticket asignado exitosamente', 'success');
        abrirModalTicket(ticketId);

    } catch (error) {
        mostrarNotificacion('Error al asignar ticket', 'error');
    }
}

async function cambiarEstadoRapido(ticketId, nuevoEstado) {
    try {
        const response = await fetch(`/api/admin/tickets/${ticketId}/estado`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ estado: nuevoEstado })
        });

        if (!response.ok) throw new Error('Error');

        mostrarNotificacion('Estado actualizado', 'success');
        abrirModalTicket(ticketId);

    } catch (error) {
        mostrarNotificacion('Error al cambiar estado', 'error');
    }
}

async function guardarCambios(ticketId) {
    const nuevoEstado = document.getElementById('nuevoEstado').value;

    try {
        const response = await fetch(`/api/admin/tickets/${ticketId}/estado`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ estado: nuevoEstado })
        });

        if (!response.ok) throw new Error('Error');

        mostrarNotificacion('Cambios guardados', 'success');
        setTimeout(() => {
            cerrarModal();
        }, 1000);

    } catch (error) {
        mostrarNotificacion('Error al guardar cambios', 'error');
    }
}

async function cambiarPrioridad(ticketId) {
    const nuevaPrioridad = document.getElementById('nuevaPrioridad').value;

    try {
        const response = await fetch(`/api/admin/tickets/${ticketId}/prioridad`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ prioridad: nuevaPrioridad })
        });

        if (!response.ok) throw new Error('Error');

        mostrarNotificacion('Prioridad actualizada', 'success');
        abrirModalTicket(ticketId);

    } catch (error) {
        mostrarNotificacion('Error al cambiar prioridad', 'error');
    }
}

async function enviarRespuesta(ticketId) {
    const comentario = document.getElementById('comentarioAdmin').value.trim();

    if (!comentario) {
        mostrarNotificacion('Por favor escribe una respuesta', 'error');
        return;
    }

    try {
        const response = await fetch(`/api/admin/tickets/${ticketId}/comentario`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ comentario })
        });

        if (!response.ok) throw new Error('Error');

        mostrarNotificacion('Respuesta enviada por email', 'success');
        document.getElementById('comentarioAdmin').value = '';
        abrirModalTicket(ticketId);

    } catch (error) {
        mostrarNotificacion('Error al enviar respuesta', 'error');
    }
}

// ========================================
// FILTROS Y BÚSQUEDA
// ========================================

function setupFiltros() {
    document.querySelectorAll('.filter-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            document.querySelectorAll('.filter-btn').forEach(b => b.classList.remove('active'));
            btn.classList.add('active');

            const filtro = btn.getAttribute('data-filter');
            cargarTickets(filtro);
        });
    });
}

function setupBuscador() {
    const searchInput = document.getElementById('ticketSearch');

    searchInput.addEventListener('input', (e) => {
        const query = e.target.value.toLowerCase().trim();

        if (query.length === 0) {
            mostrarTickets(todosLosTickets);
            return;
        }

        const filtrados = todosLosTickets.filter(ticket =>
            ticket.titulo.toLowerCase().includes(query) ||
            ticket.descripcion.toLowerCase().includes(query) ||
            ticket.id.toString().includes(query) ||
            ticket.usuario.nombre.toLowerCase().includes(query) ||
            ticket.usuario.email.toLowerCase().includes(query)
        );

        mostrarTickets(filtrados);
    });
}

// ========================================
// UTILIDADES
// ========================================

function getIconoAccion(accion) {
    const iconos = {
        'CREADO': 'plus',
        'ESTADO_CAMBIADO': 'exchange-alt',
        'ASIGNADO': 'user-check',
        'COMENTARIO': 'comment',
        'PRIORIDAD_CAMBIADA': 'exclamation-triangle'
    };
    return iconos[accion] || 'circle';
}

function traducirCategoria(categoria) {
    const traducciones = {
        'CASO_1': 'FAQ',
        'CASO_2': 'Software',
        'CASO_3': 'Hardware'
    };
    return traducciones[categoria] || categoria;
}

function traducirEstado(estado) {
    const traducciones = {
        'ABIERTO': 'Abierto',
        'EN_PROCESO': 'En Proceso',
        'ESPERANDO_USUARIO': 'Esperando Usuario',
        'RESUELTO': 'Resuelto',
        'CERRADO': 'Cerrado'
    };
    return traducciones[estado] || estado;
}

function traducirPrioridad(prioridad) {
    const traducciones = {
        'BAJA': 'Baja',
        'MEDIA': 'Media',
        'ALTA': 'Alta'
    };
    return traducciones[prioridad] || prioridad;
}

function formatearFecha(fecha) {
    const f = new Date(fecha);
    const ahora = new Date();
    const diff = ahora - f;
    const minutos = Math.floor(diff / 60000);
    const horas = Math.floor(minutos / 60);
    const dias = Math.floor(horas / 24);

    if (minutos < 60) return `Hace ${minutos} min`;
    if (horas < 24) return `Hace ${horas}h`;
    if (dias < 7) return `Hace ${dias}d`;

    return f.toLocaleDateString('es-ES');
}

function formatearFechaCompleta(fecha) {
    return new Date(fecha).toLocaleString('es-ES', {
        day: '2-digit',
        month: '2-digit',
        year: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    });
}

function mostrarNotificacion(mensaje, tipo = 'info') {
    const notif = document.createElement('div');
    notif.className = `notification notification-${tipo}`;
    notif.innerHTML = `
        <i class="fa-solid fa-${tipo === 'error' ? 'exclamation-circle' : tipo === 'success' ? 'check-circle' : 'info-circle'}"></i>
        <span>${mensaje}</span>
    `;

    document.body.appendChild(notif);
    setTimeout(() => notif.classList.add('show'), 10);

    setTimeout(() => {
        notif.classList.remove('show');
        setTimeout(() => notif.remove(), 300);
    }, 3000);
}