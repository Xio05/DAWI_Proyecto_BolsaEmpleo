
document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('registroEmpresaForm');
    const alertBox = document.getElementById('alertBox');
    const passInput = document.getElementById('password');
    const confirmInput = document.getElementById('confirmPassword');
    const passError = document.getElementById('passError');

    // Validación de contraseña en tiempo real
    confirmInput.addEventListener('input', () => {
        if (confirmInput.value !== passInput.value) {
            passError.classList.remove('d-none');
            confirmInput.classList.add('is-invalid');
        } else {
            passError.classList.add('d-none');
            confirmInput.classList.remove('is-invalid');
            confirmInput.classList.add('is-valid');
        }
    });

    form.addEventListener('submit', async (e) => {
        e.preventDefault();

        //Validar Contraseñas
        if (passInput.value !== confirmInput.value) {
            alertBox.className = 'alert alert-danger small text-center';
            alertBox.textContent = 'Las contraseñas no coinciden.';
            alertBox.classList.remove('d-none');
            return;
        }

        //DTO
        const data = {
            email: document.getElementById('email').value,
            password: passInput.value,
            nomLegal: document.getElementById('nomLegal').value, // BD v4: nomLegal
            ruc: document.getElementById('ruc').value,
            sector: document.getElementById('sector').value,
            direccion: document.getElementById('direccion').value,
            paginaWeb: document.getElementById('paginaWeb').value,
            descripcion: document.getElementById('descripcion').value
        };

        //Enviar al Backend
        try {
            alertBox.classList.add('d-none'); // Limpiar errores

            const response = await fetch('/api/v1/auth/registro-empresa', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(data)
            });

            if (response.ok) {
                alertBox.className = 'alert alert-success small text-center';
                alertBox.textContent = '¡Registro exitoso! Redirigiendo al login...';
                alertBox.classList.remove('d-none');

                form.querySelector('button[type="submit"]').disabled = true;

                setTimeout(() => window.location.href = '/auth/login-empresa', 2000);
            } else {
                const errorData = await response.json();
                alertBox.className = 'alert alert-danger small text-center';
                // Mostrar mensaje de error del backend como RUC duplicado
                alertBox.textContent = errorData.message || errorData.error || "Error al registrar empresa";
                alertBox.classList.remove('d-none');
            }
        } catch (error) {
            console.error(error);
            alertBox.className = 'alert alert-danger small text-center';
            alertBox.textContent = "Error de conexión con el servidor";
            alertBox.classList.remove('d-none');
        }
    });
});