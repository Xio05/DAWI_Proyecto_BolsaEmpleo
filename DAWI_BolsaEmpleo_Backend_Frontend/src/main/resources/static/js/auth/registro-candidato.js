document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('registroCandidatoForm');
    const alertBox = document.getElementById('alertBox');
    const passInput = document.getElementById('password');
    const confirmInput = document.getElementById('confirmPassword');
    const passError = document.getElementById('passError');

    // Validación visual contraseña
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

        if (passInput.value !== confirmInput.value) {
            alertBox.className = 'alert alert-danger small text-center';
            alertBox.textContent = 'Las contraseñas no coinciden.';
            alertBox.classList.remove('d-none');
            return;
        }

        const data = {
            email: document.getElementById('email').value,
            password: passInput.value,
            nombre: document.getElementById('nombre').value,
            apellido: document.getElementById('apellido').value,
            telefono: document.getElementById('telefono').value,
            ciudad: document.getElementById('ciudad').value,
            expectativaSalarial: parseFloat(document.getElementById('salario').value) || 0
        };

        try {
            alertBox.classList.add('d-none');
            const response = await fetch('/api/v1/auth/registro-candidato', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(data)
            });

            if (response.ok) {
                alertBox.className = 'alert alert-success small text-center';
                alertBox.textContent = '¡Cuenta creada! Redirigiendo al login...';
                alertBox.classList.remove('d-none');
                form.querySelector('button[type="submit"]').disabled = true;
                setTimeout(() => window.location.href = '/auth/login-candidato', 2000);
            } else {
                const errorData = await response.json();
                alertBox.className = 'alert alert-danger small text-center';
                alertBox.textContent = errorData.error || errorData.errores || "Error en el registro";
                alertBox.classList.remove('d-none');
            }
        } catch (error) {
            console.error(error);
            alertBox.textContent = "Error de conexión";
            alertBox.classList.remove('d-none');
        }
    });
});