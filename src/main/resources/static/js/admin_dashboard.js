// ========================================
// DASHBOARD ADMIN
// ========================================

document.addEventListener('DOMContentLoaded', () => {
    cargarEstadisticas();
    cargarTicketsSinAsignar();
    cargarMisTickets();
});

// ========================================
// ESTADÍSTICAS
// ========================================

async function cargarEstadisticas() {
    try {
        const response = await fetch('/api/admin/estadisticas');

        if (!response.ok) {
            throw new Error('Error al cargar estadísticas');
        }

        const stats = await response.json();

        document.getElementById('totalTickets').textContent = stats.totalTickets;
        document.getElementById('ticketsAbiertos').textContent = stats.ticketsAbiertos;
        document.getElementById('ticketsEnProceso').textContent = stats.ticketsEnProceso;
        document.getElementById('ticketsSinAsignar').textContent = stats.ticketsSinAsignar;
        document.getElementById('ticketsResueltos').textContent = stats.ticketsResueltos;
        document.getElementById('ticketsCerrados').textContent = stats.ticketsCerrados;

    } catch (error) {
        console.error('Error:', error);
    }
}

// ========================================
// TICKETS SIN ASIGNAR
// ========================================

async function cargarTicketsSinAsignar() {
    const container = document.getElementById('ticketsSinAsignarList');

    try {
        const response = await fetch('/api/admin/tickets/sin-asignar');

        if (!response.ok) {
            throw new Error('Error al cargar tickets');
        }

        const tickets = await response.json();

        if (tickets.length === 0) {
            container.innerHTML = `
                <div class="empty-state">
                    <i class="fa-solid fa-check-circle"></i>
                    <p>No hay tickets sin asignar</p>
                </div>
            `;
            return;
        }

        container.innerHTML = tickets.slice(0, 5).map(ticket => `
            <div class="ticket-card">
                <div class="ticket-header">
                    <div class="ticket-title">
                        #${ticket.id} - ${ticket.titulo}
                    </div>
                    <div class="ticket-badges">
                        <span class="badge badge-${ticket.categoria}">${traducirCategoria(ticket.categoria)}</span>
                        <span class="badge badge-${ticket.prioridad}">${traducirPrioridad(ticket.prioridad)}</span>
                    </div>
                </div>
                <div class="ticket-description">
                    ${ticket.descripcion.substring(0, 150)}...
                </div>
                <div class="ticket-footer">
                    <span><i class="fa-solid fa-user"></i> ${ticket.usuario.nombre}</span>
                    <span><i class="fa-solid fa-clock"></i> ${formatearFecha(ticket.fechaCreacion)}</span>
                    <button class="btn-primary btn-sm" onclick="tomarTicket(${ticket.id})">
                        <i class="fa-solid fa-hand"></i> Tomar Ticket
                    </button>
                </div>
            </div>
        `).join('');

    } catch (error) {
        console.error('Error:', error);
        container.innerHTML = `
            <div class="empty-state error">
                <i class="fa-solid fa-exclamation-triangle"></i>
                <p>Error al cargar tickets sin asignar</p>
            </div>
        `;
    }
}

// ========================================
// MIS TICKETS
// ========================================

async function cargarMisTickets() {
    const container = document.getElementById('misTicketsList');

    try {
        const response = await fetch('/api/admin/tickets/mis-tickets');

        if (!response.ok) {
            throw new Error('Error al cargar tickets');
        }

        const tickets = await response.json();

        if (tickets.length === 0) {
            container.innerHTML = `
                <div class="empty-state">
                    <i class="fa-solid fa-inbox"></i>
                    <p>No tienes tickets asignados</p>
                </div>
            `;
            return;
        }

        // Mostrar solo tickets activos (no resueltos ni cerrados)
        const ticketsActivos = tickets.filter(t =>
            t.estado !== 'RESUELTO' && t.estado !== 'CERRADO'
        );

        if (ticketsActivos.length === 0) {
            container.innerHTML = `
                <div class="empty-state">
                    <i class="fa-solid fa-check-circle"></i>
                    <p>Todos tus tickets están resueltos o cerrados</p>
                </div>
            `;
            return;
        }

        container.innerHTML = ticketsActivos.slice(0, 5).map(ticket => `
            <div class="ticket-card">
                <div class="ticket-header">
                    <div class="ticket-title">
                        #${ticket.id} - ${ticket.titulo}
                    </div>
                    <div class="ticket-badges">
                        <span class="badge badge-${ticket.categoria}">${traducirCategoria(ticket.categoria)}</span>
                        <span class="badge badge-${ticket.estado}">${traducirEstado(ticket.estado)}</span>
                        <span class="badge badge-${ticket.prioridad}">${traducirPrioridad(ticket.prioridad)}</span>
                    </div>
                </div>
                <div class="ticket-description">
                    ${ticket.descripcion.substring(0, 150)}...
                </div>
                <div class="ticket-footer">
                    <span><i class="fa-solid fa-user"></i> ${ticket.usuario.nombre}</span>
                    <span><i class="fa-solid fa-clock"></i> ${formatearFecha(ticket.fechaCreacion)}</span>
                    <a href="/admin/tickets?id=${ticket.id}" class="btn-secondary btn-sm">
                        <i class="fa-solid fa-eye"></i> Ver Detalles
                    </a>
                </div>
            </div>
        `).join('');

    } catch (error) {
        console.error('Error:', error);
        container.innerHTML = `
            <div class="empty-state error">
                <i class="fa-solid fa-exclamation-triangle"></i>
                <p>Error al cargar tus tickets</p>
            </div>
        `;
    }
}

// ========================================
// TOMAR TICKET
// ========================================

async function tomarTicket(ticketId) {
    if (!confirm('¿Deseas asignarte este ticket?')) {
        return;
    }

    try {
        const response = await fetch(`/api/admin/tickets/${ticketId}/tomar`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' }
        });

        if (!response.ok) {
            throw new Error('Error al tomar ticket');
        }

        mostrarNotificacion('Ticket asignado exitosamente', 'success');

        // Recargar listas
        setTimeout(() => {
            cargarEstadisticas();
            cargarTicketsSinAsignar();
            cargarMisTickets();
        }, 1000);

    } catch (error) {
        console.error('Error:', error);
        mostrarNotificacion('Error al asignar ticket', 'error');
    }
}

// ========================================
// UTILIDADES
// ========================================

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
        'ESPERANDO_USUARIO': 'Esperando',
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

    return f.toLocaleDateString('es-ES', {
        day: '2-digit',
        month: '2-digit',
        year: 'numeric'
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