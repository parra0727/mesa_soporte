// ========================================
// NUEVO TICKET - Crear ticket con IA
// ========================================

document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('ticketForm');

    form.addEventListener('submit', async (e) => {
        e.preventDefault();

        const titulo = document.getElementById('titulo').value;
        const descripcion = document.getElementById('descripcion').value;
        const usuarioId = getUserId();

        if (!usuarioId) {
            mostrarNotificacion('Error: No se pudo obtener el usuario', 'error');
            return;
        }

        // Deshabilitar botón y mostrar loading
        const submitBtn = form.querySelector('button[type="submit"]');
        const originalText = submitBtn.innerHTML;
        submitBtn.disabled = true;
        submitBtn.innerHTML = '<i class="fa-solid fa-spinner fa-spin"></i> Creando...';

        try {
            const response = await fetch('/api/tickets', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({
                    titulo: titulo,
                    descripcion: descripcion,
                    usuarioId: parseInt(usuarioId)
                })
            });

            if (!response.ok) {
                throw new Error('Error al crear el ticket');
            }

            const ticket = await response.json();

            // Mostrar resultado
            document.getElementById('resultCategoria').textContent = traducirCategoria(ticket.categoria);
            document.getElementById('resultPrioridad').textContent = traducirPrioridad(ticket.prioridad);
            document.getElementById('botResponse').textContent = 'Tu ticket ha sido clasificado y será atendido pronto.';
            document.getElementById('ticketResult').classList.remove('hidden');

            // Limpiar formulario
            form.reset();

            // Scroll al resultado
            document.getElementById('ticketResult').scrollIntoView({ behavior: 'smooth' });

        } catch (error) {
            console.error('Error:', error);
            mostrarNotificacion('Error al crear el ticket. Intenta de nuevo.', 'error');
        } finally {
            submitBtn.disabled = false;
            submitBtn.innerHTML = originalText;
        }
    });
});

function traducirCategoria(categoria) {
    const traducciones = {
        'CASO_1': 'FAQ - Soporte simple',
        'CASO_2': 'Software - Soporte remoto',
        'CASO_3': 'Hardware - Revisión física'
    };
    return traducciones[categoria] || categoria;
}

function traducirPrioridad(prioridad) {
    const traducciones = {
        'BAJA': 'Baja',
        'MEDIA': 'Media',
        'ALTA': 'Alta',
        'URGENTE': 'Urgente'
    };
    return traducciones[prioridad] || prioridad;
}