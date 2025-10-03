// ========================================
// ESTADÍSTICAS Y REPORTES ADMIN
// ========================================

document.addEventListener('DOMContentLoaded', () => {
    cargarEstadisticas();
    cargarTicketsParaGraficos();
    cargarActividadReciente();
});

// ========================================
// ESTADÍSTICAS GENERALES
// ========================================

async function cargarEstadisticas() {
    try {
        const response = await fetch('/api/admin/estadisticas');

        if (!response.ok) {
            throw new Error('Error al cargar estadísticas');
        }

        const stats = await response.json();

        // Actualizar contadores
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
// GRÁFICOS
// ========================================

async function cargarTicketsParaGraficos() {
    try {
        const response = await fetch('/api/admin/tickets');

        if (!response.ok) {
            throw new Error('Error al cargar tickets');
        }

        const tickets = await response.json();

        // Generar gráficos
        generarGraficoPorEstado(tickets);
        generarGraficoPorCategoria(tickets);
        generarGraficoPorPrioridad(tickets);

    } catch (error) {
        console.error('Error:', error);
    }
}

function generarGraficoPorEstado(tickets) {
    const contadores = {
        ABIERTO: 0,
        EN_PROCESO: 0,
        RESUELTO: 0,
        CERRADO: 0
    };

    tickets.forEach(ticket => {
        if (contadores.hasOwnProperty(ticket.estado)) {
            contadores[ticket.estado]++;
        }
    });

    const total = tickets.length || 1;

    // Actualizar barras con animación
    animarBarra('barAbierto', 'valueAbierto', contadores.ABIERTO, total);
    animarBarra('barProceso', 'valueProceso', contadores.EN_PROCESO, total);
    animarBarra('barResuelto', 'valueResuelto', contadores.RESUELTO, total);
    animarBarra('barCerrado', 'valueCerrado', contadores.CERRADO, total);
}

function generarGraficoPorCategoria(tickets) {
    const contadores = {
        CASO_1: 0,
        CASO_2: 0,
        CASO_3: 0
    };

    tickets.forEach(ticket => {
        if (contadores.hasOwnProperty(ticket.categoria)) {
            contadores[ticket.categoria]++;
        }
    });

    const total = tickets.length || 1;

    animarBarra('barFaq', 'valueFaq', contadores.CASO_1, total);
    animarBarra('barSoftware', 'valueSoftware', contadores.CASO_2, total);
    animarBarra('barHardware', 'valueHardware', contadores.CASO_3, total);
}

function generarGraficoPorPrioridad(tickets) {
    const contadores = {
        ALTA: 0,
        MEDIA: 0,
        BAJA: 0
    };

    tickets.forEach(ticket => {
        if (contadores.hasOwnProperty(ticket.prioridad)) {
            contadores[ticket.prioridad]++;
        }
    });

    const total = tickets.length || 1;

    animarBarra('barAlta', 'valueAlta', contadores.ALTA, total);
    animarBarra('barMedia', 'valueMedia', contadores.MEDIA, total);
    animarBarra('barBaja', 'valueBaja', contadores.BAJA, total);
}

function animarBarra(barId, valueId, cantidad, total) {
    const porcentaje = (cantidad / total * 100).toFixed(1);
    const bar = document.getElementById(barId);
    const value = document.getElementById(valueId);

    if (!bar || !value) return;

    // Animar ancho de la barra
    setTimeout(() => {
        bar.style.width = porcentaje + '%';
    }, 100);

    // Animar contador
    animarContador(value, cantidad);
}

function animarContador(element, targetValue) {
    let currentValue = 0;
    const increment = targetValue / 30; // 30 frames
    const duration = 1000; // 1 segundo
    const interval = duration / 30;

    const timer = setInterval(() => {
        currentValue += increment;
        if (currentValue >= targetValue) {
            currentValue = targetValue;
            clearInterval(timer);
        }
        element.textContent = Math.round(currentValue);
    }, interval);
}

// ========================================
// ACTIVIDAD RECIENTE
// ========================================

async function cargarActividadReciente() {
    const container = document.getElementById('actividadReciente');

    try {
        const response = await fetch('/api/admin/tickets');

        if (!response.ok) {
            throw new Error('Error al cargar actividad');
        }

        const tickets = await response.json();

        // Ordenar por fecha de actualización más reciente
        const recientes = tickets
            .sort((a, b) => {
                const fechaA = new Date(a.fechaActualizacion || a.fechaCreacion);
                const fechaB = new Date(b.fechaActualizacion || b.fechaCreacion);
                return fechaB - fechaA;
            })
            .slice(0, 10);

        if (recientes.length === 0) {
            container.innerHTML = `
                <div class="empty-state">
                    <i class="fa-solid fa-inbox"></i>
                    <p>No hay actividad reciente</p>
                </div>
            `;
            return;
        }

        container.innerHTML = recientes.map(ticket => {
            const fecha = new Date(ticket.fechaActualizacion || ticket.fechaCreacion);
            const ahora = new Date();
            const diffMs = ahora - fecha;
            const diffMins = Math.floor(diffMs / 60000);

            let tiempoTexto = '';
            if (diffMins < 1) {
                tiempoTexto = 'Ahora mismo';
            } else if (diffMins < 60) {
                tiempoTexto = `Hace ${diffMins} min`;
            } else if (diffMins < 1440) {
                tiempoTexto = `Hace ${Math.floor(diffMins / 60)}h`;
            } else {
                tiempoTexto = `Hace ${Math.floor(diffMins / 1440)}d`;
            }

            return `
                <div class="activity-item">
                    <div class="activity-icon ${ticket.estado.toLowerCase()}">
                        <i class="fa-solid fa-${getIconoPorEstado(ticket.estado)}"></i>
                    </div>
                    <div class="activity-content">
                        <div class="activity-title">
                            <strong>#${ticket.id}</strong> - ${ticket.titulo}
                        </div>
                        <div class="activity-meta">
                            <span class="badge badge-${ticket.estado}">${traducirEstado(ticket.estado)}</span>
                            <span class="badge badge-${ticket.categoria}">${traducirCategoria(ticket.categoria)}</span>
                            ${ticket.adminAsignado ?
                `<span class="activity-admin"><i class="fa-solid fa-user"></i> ${ticket.adminAsignado.nombre}</span>` :
                `<span class="activity-admin text-muted"><i class="fa-solid fa-user-clock"></i> Sin asignar</span>`
            }
                            <span class="activity-time">${tiempoTexto}</span>
                        </div>
                    </div>
                    <button class="btn-view" onclick="window.location.href='/admin/tickets?id=${ticket.id}'">
                        <i class="fa-solid fa-eye"></i>
                    </button>
                </div>
            `;
        }).join('');

    } catch (error) {
        console.error('Error:', error);
        container.innerHTML = `
            <div class="empty-state error">
                <i class="fa-solid fa-exclamation-triangle"></i>
                <p>Error al cargar actividad reciente</p>
            </div>
        `;
    }
}

// ========================================
// UTILIDADES
// ========================================

function getIconoPorEstado(estado) {
    const iconos = {
        'ABIERTO': 'folder-open',
        'EN_PROCESO': 'spinner',
        'ESPERANDO_USUARIO': 'clock',
        'RESUELTO': 'check-circle',
        'CERRADO': 'times-circle'
    };
    return iconos[estado] || 'circle';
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

function traducirCategoria(categoria) {
    const traducciones = {
        'CASO_1': 'FAQ',
        'CASO_2': 'Software',
        'CASO_3': 'Hardware'
    };
    return traducciones[categoria] || categoria;
}