// ========================================
// MIS TICKETS - Lista y filtros
// ========================================

let todosLosTickets = [];

document.addEventListener('DOMContentLoaded', () => {
    cargarTickets();
    setupFiltros();
});

async function cargarTickets() {
    const usuarioId = getUserId();
    const ticketsList = document.getElementById('ticketsList');

    try {
        const response = await fetch(`/api/tickets/usuario/${usuarioId}`);

        if (!response.ok) {
            throw new Error('Error al cargar tickets');
        }

        todosLosTickets = await response.json();
        mostrarTickets(todosLosTickets);

    } catch (error) {
        console.error('Error:', error);
        ticketsList.innerHTML = `
            <div class="empty-state">
                <i class="fa-solid fa-exclamation-circle"></i>
                <p>Error al cargar los tickets</p>
            </div>
        `;
    }
}

function mostrarTickets(tickets) {
    const ticketsList = document.getElementById('ticketsList');

    if (tickets.length === 0) {
        ticketsList.innerHTML = `
            <div class="empty-state">
                <i class="fa-solid fa-inbox"></i>
                <p>No tienes tickets todavía</p>
                <a href="/panel_estudiantes/nuevo-ticket" class="btn-primary" style="margin-top: 20px;">
                    <i class="fa-solid fa-plus"></i> Crear primer ticket
                </a>
            </div>
        `;
        return;
    }

    ticketsList.innerHTML = tickets.map(ticket => `
        <div class="ticket-card">
            <div class="ticket-header">
                <div class="ticket-title">${ticket.titulo}</div>
                <div class="ticket-badges">
                    <span class="badge badge-${ticket.categoria}">${traducirCategoria(ticket.categoria)}</span>
                    <span class="badge badge-${ticket.estado}">${traducirEstado(ticket.estado)}</span>
                    <span class="badge badge-${ticket.prioridad}">${ticket.prioridad}</span>
                </div>
            </div>
            <div class="ticket-description">${ticket.descripcion}</div>
            <div class="ticket-footer">
                <span><i class="fa-solid fa-clock"></i> ${formatearFecha(ticket.fechaCreacion)}</span>
                <span><i class="fa-solid fa-hashtag"></i> #${ticket.id}</span>
            </div>
        </div>
    `).join('');
}

function setupFiltros() {
    const filterBtns = document.querySelectorAll('.filter-btn');

    filterBtns.forEach(btn => {
        btn.addEventListener('click', () => {
            // Remover active de todos
            filterBtns.forEach(b => b.classList.remove('active'));
            // Agregar active al clickeado
            btn.classList.add('active');

            const filter = btn.getAttribute('data-filter');

            if (filter === 'all') {
                mostrarTickets(todosLosTickets);
            } else {
                const filtrados = todosLosTickets.filter(t => t.estado === filter);
                mostrarTickets(filtrados);
            }
        });
    });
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
        'ESPERANDO_USUARIO': 'Esperando',
        'RESUELTO': 'Resuelto',
        'CERRADO': 'Cerrado'
    };
    return traducciones[estado] || estado;
}