// ========================================
// ESTADÍSTICAS - Dashboard del usuario
// ========================================

document.addEventListener('DOMContentLoaded', () => {
    cargarEstadisticas();
    cargarTicketsRecientes();
});

async function cargarEstadisticas() {
    const usuarioId = getUserId();

    try {
        const response = await fetch(`/api/tickets/usuario/${usuarioId}`);

        if (!response.ok) {
            throw new Error('Error al cargar estadísticas');
        }

        const tickets = await response.json();

        // Calcular estadísticas
        const totalTickets = tickets.length;
        const ticketsAbiertos = tickets.filter(t =>
            t.estado === 'ABIERTO' || t.estado === 'EN_PROCESO'
        ).length;
        const ticketsCerrados = tickets.filter(t =>
            t.estado === 'CERRADO' || t.estado === 'RESUELTO'
        ).length;

        // Actualizar DOM
        document.getElementById('totalTickets').textContent = totalTickets;
        document.getElementById('ticketsAbiertos').textContent = ticketsAbiertos;
        document.getElementById('ticketsCerrados').textContent = ticketsCerrados;

    } catch (error) {
        console.error('Error:', error);
        document.getElementById('totalTickets').textContent = '-';
        document.getElementById('ticketsAbiertos').textContent = '-';
        document.getElementById('ticketsCerrados').textContent = '-';
    }
}

async function cargarTicketsRecientes() {
    const usuarioId = getUserId();
    const recentList = document.getElementById('recentTicketsList');

    try {
        const response = await fetch(`/api/tickets/usuario/${usuarioId}`);

        if (!response.ok) {
            throw new Error('Error al cargar tickets');
        }

        const tickets = await response.json();

        // Ordenar por fecha y tomar los 5 más recientes
        const recientes = tickets
            .sort((a, b) => new Date(b.fechaCreacion) - new Date(a.fechaCreacion))
            .slice(0, 5);

        if (recientes.length === 0) {
            recentList.innerHTML = `
                <div class="empty-state">
                    <p>No tienes tickets todavía</p>
                </div>
            `;
            return;
        }

        recentList.innerHTML = recientes.map(ticket => `
            <div class="ticket-card">
                <div class="ticket-header">
                    <div class="ticket-title">${ticket.titulo}</div>
                    <div class="ticket-badges">
                        <span class="badge badge-${ticket.categoria}">${traducirCategoria(ticket.categoria)}</span>
                        <span class="badge badge-${ticket.estado}">${traducirEstado(ticket.estado)}</span>
                    </div>
                </div>
                <div class="ticket-footer">
                    <span><i class="fa-solid fa-clock"></i> ${formatearFecha(ticket.fechaCreacion)}</span>
                </div>
            </div>
        `).join('');

    } catch (error) {
        console.error('Error:', error);
        recentList.innerHTML = `
            <div class="empty-state">
                <i class="fa-solid fa-exclamation-circle"></i>
                <p>Error al cargar tickets recientes</p>
            </div>
        `;
    }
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

// Agregar al final de faqs.js

// Agregar un input y botón para preguntar al bot
document.addEventListener('DOMContentLoaded', () => {
    cargarFAQs();
    setupBuscador();
    setupBotChat(); // NUEVO
});

function setupBotChat() {
    const faqsList = document.getElementById('faqsList');

    // Agregar sección del bot al inicio
    const botSection = document.createElement('div');
    botSection.className = 'bot-section';
    botSection.innerHTML = `
        <div class="bot-chat-container">
            <h3><i class="fa-solid fa-robot"></i> ¿No encuentras tu respuesta? Pregúntale al bot</h3>
            <div class="bot-input-group">
                <input type="text" id="botQuestion" placeholder="Escribe tu pregunta aquí...">
                <button id="askBot" class="btn-primary">
                    <i class="fa-solid fa-paper-plane"></i> Preguntar
                </button>
            </div>
            <div id="botResponse" class="bot-response-container hidden"></div>
        </div>
    `;

    faqsList.insertBefore(botSection, faqsList.firstChild);

    // Event listener
    document.getElementById('askBot').addEventListener('click', preguntarBot);
    document.getElementById('botQuestion').addEventListener('keypress', (e) => {
        if (e.key === 'Enter') preguntarBot();
    });
}

async function preguntarBot() {
    const input = document.getElementById('botQuestion');
    const pregunta = input.value.trim();

    if (!pregunta) {
        mostrarNotificacion('Por favor escribe una pregunta', 'error');
        return;
    }

    const btn = document.getElementById('askBot');
    const originalText = btn.innerHTML;
    btn.disabled = true;
    btn.innerHTML = '<i class="fa-solid fa-spinner fa-spin"></i> Pensando...';

    try {
        const response = await fetch('/api/faqs/preguntar', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ pregunta: pregunta })
        });

        if (!response.ok) throw new Error('Error al obtener respuesta');

        const data = await response.json();

        const responseContainer = document.getElementById('botResponse');
        responseContainer.innerHTML = `
            <div class="bot-answer">
                <strong><i class="fa-solid fa-robot"></i> Respuesta del bot:</strong>
                <p>${data.respuesta}</p>
                ${data.generadaPorIA ? '<small><i>Respuesta generada por IA</i></small>' : '<small><i>Respuesta de FAQ existente</i></small>'}
            </div>
        `;
        responseContainer.classList.remove('hidden');

        input.value = '';

    } catch (error) {
        console.error('Error:', error);
        mostrarNotificacion('Error al obtener respuesta', 'error');
    } finally {
        btn.disabled = false;
        btn.innerHTML = originalText;
    }
}