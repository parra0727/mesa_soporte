// ========================================
// PANEL COMÚN - Tema y Utilidades
// ========================================

// Inicializar tema desde localStorage
document.addEventListener('DOMContentLoaded', () => {
    initTheme();
});

// Sistema de tema claro/oscuro
function initTheme() {
    const themeSwitch = document.getElementById('themeSwitch');
    const savedTheme = localStorage.getItem('theme') || 'light';

    document.documentElement.setAttribute('data-theme', savedTheme);

    if (savedTheme === 'dark') {
        themeSwitch.checked = true;
    }

    themeSwitch.addEventListener('change', function() {
        if (this.checked) {
            document.documentElement.setAttribute('data-theme', 'dark');
            localStorage.setItem('theme', 'dark');
        } else {
            document.documentElement.setAttribute('data-theme', 'light');
            localStorage.setItem('theme', 'light');
        }
    });
}

// Utilidad: Obtener ID de usuario del DOM
function getUserId() {
    return document.body.getAttribute('data-userid');
}

// Utilidad: Formatear fecha
function formatearFecha(fechaString) {
    const fecha = new Date(fechaString);
    const ahora = new Date();
    const diff = ahora - fecha;
    const dias = Math.floor(diff / (1000 * 60 * 60 * 24));

    if (dias === 0) {
        const horas = Math.floor(diff / (1000 * 60 * 60));
        if (horas === 0) {
            const minutos = Math.floor(diff / (1000 * 60));
            return `Hace ${minutos} minuto${minutos !== 1 ? 's' : ''}`;
        }
        return `Hace ${horas} hora${horas !== 1 ? 's' : ''}`;
    } else if (dias === 1) {
        return 'Ayer';
    } else if (dias < 7) {
        return `Hace ${dias} días`;
    } else {
        return fecha.toLocaleDateString('es-ES');
    }
}

// Utilidad: Mostrar notificación
function mostrarNotificacion(mensaje, tipo = 'success') {
    const notif = document.createElement('div');
    notif.className = `alert alert-${tipo}`;
    notif.style.cssText = 'position: fixed; top: 20px; right: 20px; z-index: 9999; animation: slideIn 0.3s;';
    notif.innerHTML = `
        <i class="fa-solid fa-${tipo === 'success' ? 'check-circle' : 'exclamation-circle'}"></i>
        <span>${mensaje}</span>
    `;

    document.body.appendChild(notif);

    setTimeout(() => {
        notif.style.animation = 'fadeOut 0.3s';
        setTimeout(() => notif.remove(), 300);
    }, 3000);
}