// ========================================
// SISTEMA DE FAQs CON CHATBOT
// ========================================

document.addEventListener('DOMContentLoaded', () => {
    cargarFAQs();
    setupBuscador();
    setupBotChat();
});

// ========================================
// CARGAR Y MOSTRAR FAQs
// ========================================

async function cargarFAQs() {
    const faqsList = document.getElementById('faqsList');

    try {
        const response = await fetch('/api/faqs');

        if (!response.ok) {
            throw new Error('Error al cargar FAQs');
        }

        const faqs = await response.json();

        // Agrupar por categoría
        const faqsPorCategoria = agruparPorCategoria(faqs);

        // === NUEVO: guardar sección bot antes de limpiar ===
        const existingBot = faqsList.querySelector('.bot-section');

        faqsList.innerHTML = '';

        // === NUEVO: reinsertar sección bot si existía ===
        if (existingBot) faqsList.appendChild(existingBot);

        if (faqs.length === 0) {
            faqsList.insertAdjacentHTML('beforeend', `
                <div class="empty-state">
                    <i class="fa-solid fa-inbox"></i>
                    <p>No hay preguntas frecuentes disponibles</p>
                </div>
            `);
            return;
        }

        // Renderizar FAQs por categoría
        Object.keys(faqsPorCategoria).forEach(categoria => {
            const categoriaSection = document.createElement('div');
            categoriaSection.className = 'faq-category';
            categoriaSection.innerHTML = `
                <h3 class="category-title">
                    <i class="fa-solid fa-folder"></i> ${categoria}
                </h3>
                <div class="faqs-grid">
                    ${faqsPorCategoria[categoria].map(faq => crearFAQCard(faq)).join('')}
                </div>
            `;
            faqsList.appendChild(categoriaSection);
        });

    } catch (error) {
        console.error('Error:', error);

        // === NUEVO: preservar bot en estado de error ===
        const existingBot = faqsList.querySelector('.bot-section');

        faqsList.innerHTML = `
            <div class="empty-state error">
                <i class="fa-solid fa-exclamation-triangle"></i>
                <p>Error al cargar las preguntas frecuentes</p>
                <button onclick="cargarFAQs()" class="btn-secondary">
                    <i class="fa-solid fa-refresh"></i> Reintentar
                </button>
            </div>
        `;
        if (existingBot) faqsList.insertBefore(existingBot, faqsList.firstChild);
    }
}

function agruparPorCategoria(faqs) {
    const grupos = {};

    faqs.forEach(faq => {
        const categoria = faq.categoria || 'General';
        if (!grupos[categoria]) {
            grupos[categoria] = [];
        }
        grupos[categoria].push(faq);
    });

    return grupos;
}

function crearFAQCard(faq) {
    return `
        <div class="faq-item" data-id="${faq.id}" onclick="toggleFAQ(this)">
            <div class="faq-question">
                <div>
                    <i class="fa-solid fa-question-circle"></i>
                    <strong>${faq.pregunta}</strong>
                </div>
                <i class="fa-solid fa-chevron-down"></i>
            </div>
            <div class="faq-answer">
                ${formatearRespuesta(faq.respuesta)}
                <div class="faq-meta">
                    <span class="faq-views">
                        <i class="fa-solid fa-eye"></i> ${faq.vecesVista || 0} vistas
                    </span>
                </div>
            </div>
        </div>
    `;
}

function formatearRespuesta(respuesta) {
    // Convertir saltos de línea en <br> y números en listas
    return respuesta
        .split('\n')
        .map(linea => {
            if (linea.match(/^\d+\./)) {
                return `<div class="step">${linea}</div>`;
            }
            return linea;
        })
        .join('<br>');
}

// ========================================
// BUSCADOR DE FAQs
// ========================================

function setupBuscador() {
    const searchInput = document.getElementById('faqSearch');

    searchInput.addEventListener('input', (e) => {
        const query = e.target.value.trim();

        if (query.length < 2) {
            cargarFAQs();
            return;
        }

        buscarFAQs(query);
    });
}

async function buscarFAQs(query) {
    const faqsList = document.getElementById('faqsList');

    try {
        const response = await fetch(`/api/faqs/buscar?query=${encodeURIComponent(query)}`);

        if (!response.ok) {
            throw new Error('Error al buscar');
        }

        const resultados = await response.json();

        // === NUEVO: preservar sección bot ===
        const existingBot = faqsList.querySelector('.bot-section');

        if (resultados.length === 0) {
            faqsList.innerHTML = `
                <div class="empty-state">
                    <i class="fa-solid fa-search"></i>
                    <p>No se encontraron resultados para "${query}"</p>
                    <small>Intenta preguntarle al bot de IA</small>
                </div>
            `;
            if (existingBot) faqsList.insertBefore(existingBot, faqsList.firstChild);
            return;
        }

        faqsList.innerHTML = `
            <div class="faq-category">
                <h3 class="category-title">
                    <i class="fa-solid fa-search"></i> Resultados de búsqueda
                </h3>
                <div class="faqs-grid">
                    ${resultados.map(faq => crearFAQCard(faq)).join('')}
                </div>
            </div>
        `;

        if (existingBot) faqsList.insertBefore(existingBot, faqsList.firstChild);

    } catch (error) {
        console.error('Error:', error);
        mostrarNotificacion('Error al buscar FAQs', 'error');
    }
}

// ========================================
// CHATBOT DE IA
// ========================================

function setupBotChat() {
    const faqsList = document.getElementById('faqsList');

    // Crear sección del bot
    const botSection = document.createElement('div');
    botSection.className = 'bot-section';
    botSection.innerHTML = `
        <div class="bot-chat-container">
            <div class="bot-header">
                <i class="fa-solid fa-robot"></i>
                <h3>Asistente Virtual</h3>
            </div>
            <p class="bot-description">¿No encuentras tu respuesta? Pregúntale a nuestro asistente de IA</p>
            <div class="bot-input-group">
                <input type="text" 
                       id="botQuestion" 
                       placeholder="Escribe tu pregunta aquí..."
                       maxlength="200">
                <button id="askBot" class="btn-primary">
                    <i class="fa-solid fa-paper-plane"></i> Preguntar
                </button>
            </div>
            <div id="botResponse" class="bot-response-container hidden"></div>
        </div>
    `;

    faqsList.insertBefore(botSection, faqsList.firstChild);

    // Event listeners
    document.getElementById('askBot').addEventListener('click', preguntarBot);
    document.getElementById('botQuestion').addEventListener('keypress', (e) => {
        if (e.key === 'Enter') {
            preguntarBot();
        }
    });
}

async function preguntarBot() {
    const input = document.getElementById('botQuestion');
    const pregunta = input.value.trim();

    if (!pregunta) {
        mostrarNotificacion('Por favor escribe una pregunta', 'error');
        input.focus();
        return;
    }

    if (pregunta.length < 5) {
        mostrarNotificacion('La pregunta es muy corta', 'error');
        return;
    }

    const btn = document.getElementById('askBot');
    const originalHTML = btn.innerHTML;
    btn.disabled = true;
    btn.innerHTML = '<i class="fa-solid fa-spinner fa-spin"></i> Pensando...';

    try {
        const response = await fetch('/api/faqs/preguntar', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ pregunta: pregunta })
        });

        if (!response.ok) {
            throw new Error('Error al obtener respuesta');
        }

        const data = await response.json();

        mostrarRespuestaBot(data);
        input.value = '';

    } catch (error) {
        console.error('Error:', error);
        mostrarNotificacion('Error al obtener respuesta del bot', 'error');
    } finally {
        btn.disabled = false;
        btn.innerHTML = originalHTML;
    }
}

function mostrarRespuestaBot(data) {
    const responseContainer = document.getElementById('botResponse');

    responseContainer.innerHTML = `
        <div class="bot-answer">
            <div class="bot-answer-header">
                <i class="fa-solid fa-robot"></i>
                <strong>Respuesta del Asistente</strong>
            </div>
            <div class="bot-answer-content">
                <p><strong>Pregunta:</strong> ${data.pregunta}</p>
                <div class="bot-answer-text" id="botAnswerText"></div>
            </div>
            <div class="bot-answer-footer">
                ${data.generadaPorIA
        ? '<span class="badge badge-ai"><i class="fa-solid fa-brain"></i> Respuesta generada por IA</span>'
        : '<span class="badge badge-faq"><i class="fa-solid fa-database"></i> Respuesta de FAQ existente</span>'}
            </div>
        </div>
    `;

    const botAnswer = responseContainer.querySelector('.bot-answer');
    const textContainer = document.getElementById('botAnswerText');
    const texto = formatearRespuesta(data.respuesta);
    let i = 0;

    // Animación entrada
    setTimeout(() => botAnswer.classList.add('show'), 50);

    // Efecto máquina de escribir
    const intervalo = setInterval(() => {
        textContainer.innerHTML = texto.substring(0, i) + '<span class="cursor">|</span>';
        i++;
        if (i > texto.length) {
            clearInterval(intervalo);
            textContainer.innerHTML = texto; // quitar cursor al final
        }
    }, 20); // velocidad: 20ms por carácter


    responseContainer.classList.remove('hidden');
    responseContainer.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
}


// ========================================
// UTILIDADES
// ========================================

function toggleFAQ(element) {
    const isActive = element.classList.contains('active');

    // Cerrar todas las FAQs
    document.querySelectorAll('.faq-item').forEach(item => {
        item.classList.remove('active');
    });

    // Abrir la clickeada si no estaba activa
    if (!isActive) {
        element.classList.add('active');
    }
}

function mostrarNotificacion(mensaje, tipo = 'info') {
    // Crear notificación
    const notif = document.createElement('div');
    notif.className = `notification notification-${tipo}`;
    notif.innerHTML = `
        <i class="fa-solid fa-${tipo === 'error' ? 'exclamation-circle' : 'info-circle'}"></i>
        <span>${mensaje}</span>
    `;

    document.body.appendChild(notif);

    // Animar entrada
    setTimeout(() => notif.classList.add('show'), 10);

    // Remover después de 3 segundos
    setTimeout(() => {
        notif.classList.remove('show');
        setTimeout(() => notif.remove(), 300);
    }, 3000);
}
