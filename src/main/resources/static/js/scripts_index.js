// 🌙☀️ Toggle Dark/Light
const btn = document.getElementById("toggle-theme");
btn.addEventListener("click", () => {
    document.body.classList.toggle("light");
    btn.textContent = document.body.classList.contains("light") ? "🌙" : "☀️";
});

// 🔒 Modales
const modalLogin = document.getElementById('modalLogin');
const modalRegistro = document.getElementById('modalRegistro');

function abrirModal() {
    modalLogin.style.display = 'flex';
    document.body.style.overflow = 'hidden';
    modalLogin.querySelector('.modal-content').scrollTop = 0;
}

function cerrarModal() {
    modalLogin.style.display = 'none';
    document.body.style.overflow = '';
}

function abrirRegistro() {
    modalRegistro.style.display = 'flex';
    document.body.style.overflow = 'hidden';
    modalRegistro.querySelector('.modal-content').scrollTop = 0;
}

function cerrarRegistro() {
    modalRegistro.style.display = 'none';
    document.body.style.overflow = '';
}

function cambiarAlogin() {
    cerrarRegistro();
    abrirModal();
}

function cambiarARegistro() {
    cerrarModal();
    abrirRegistro();
}

// Cerrar modales al hacer click afuera
window.addEventListener('click', function(event) {
    if (event.target === modalLogin) cerrarModal();
    if (event.target === modalRegistro) cerrarRegistro();
});

// Cerrar modales con ESC
window.addEventListener('keydown', function(e) {
    if (e.key === 'Escape' || e.key === 'Esc') {
        if (modalLogin.style.display === 'flex') cerrarModal();
        if (modalRegistro.style.display === 'flex') cerrarRegistro();
    }
});

// ✅ Abrir automáticamente modales según el backend (Thymeleaf)
document.addEventListener("DOMContentLoaded", () => {
    if (typeof abrirLoginFlag !== 'undefined' && abrirLoginFlag) abrirModal();
    if (typeof abrirRegistroFlag !== 'undefined' && abrirRegistroFlag) abrirRegistro();

    const overlay = document.getElementById("loading-overlay");
    const registroForm = document.getElementById("registroForm");
    const loginForm = document.getElementById("loginForm");

    // --- Submit registro ---
    if (registroForm) {
        registroForm.addEventListener("submit", function(e) {
            const password = document.getElementById("passwordReg").value;
            const confirm  = document.getElementById("confirmpassword").value;

            // Validación de contraseñas
            if (password !== confirm) {
                e.preventDefault();
                mostrarToast("Las contraseñas no coinciden ❌", "error");
                return;
            }

            // Validación HTML5
            if (!registroForm.checkValidity()) {
                e.preventDefault();
                registroForm.reportValidity();
                return;
            }

            // Mostrar overlay si todo está OK
            overlay.classList.remove("hidden");
        });
    }

    // --- Submit login ---
    if (loginForm) {
        loginForm.addEventListener("submit", function(e) {
            // Validación HTML5 solo
            if (!loginForm.checkValidity()) {
                e.preventDefault();
                loginForm.reportValidity();
                return;
            }
            overlay.classList.remove("hidden");
        });
    }

    // --- Mensajes globales (success/error) ---
    const alerts = document.querySelectorAll(".global-alert");
    alerts.forEach(alert => setTimeout(() => alert.classList.add("hide"), 4000));

    if (typeof mensajeSuccess !== 'undefined' && mensajeSuccess) {
        overlay.classList.add("hidden");
        mostrarToast(mensajeSuccess,"success");
        abrirLoginFlag && abrirModal(); // abrir login si registro exitoso
    }
    if (typeof mensajeError !== 'undefined' && mensajeError) {
        overlay.classList.add("hidden");
        mostrarToast(mensajeError,"error");
        abrirRegistroFlag && abrirRegistro(); // abrir registro si hubo error
    }
});

// 🌟 Función Toast
function mostrarToast(mensaje, tipo = "success", duracion = 4000) {
    const container = document.getElementById("toast-container");

    const toast = document.createElement("div");
    toast.classList.add("toast", tipo === "success" ? "toast-success" : "toast-error");
    toast.innerHTML = `
        <span>${mensaje}</span>
        <span class="toast-close" onclick="this.parentElement.remove()">&times;</span>
    `;

    container.appendChild(toast);

    // Animación de entrada
    setTimeout(() => toast.classList.add("show"), 100);

    // Desaparece automáticamente
    setTimeout(() => {
        toast.classList.remove("show");
        setTimeout(() => toast.remove(), 500);
    }, duracion);
}
