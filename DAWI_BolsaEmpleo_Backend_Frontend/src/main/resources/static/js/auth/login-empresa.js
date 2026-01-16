// JS para Login de Empresa

document.getElementById('loginForm').addEventListener('submit', async (e) => {
    e.preventDefault();

    const email = document.getElementById('email').value;
    const password = document.getElementById('password').value;
    const errorDiv = document.getElementById('errorMessage');
    const btnSubmit = e.target.querySelector('button[type="submit"]');

    try {
        const originalBtnText = btnSubmit.textContent;
        btnSubmit.disabled = true;
        btnSubmit.textContent = "Verificando...";
        errorDiv.classList.add('d-none');

        const response = await fetch('/api/v1/auth/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email, password })
        });

        const data = await response.json();

        if (response.ok) {
            // VALIDACIÓN DE ROL
            if (data.rol === 'EMPRESA') {
                localStorage.setItem('usuario', JSON.stringify(data));
                window.location.href = '/empresa/dashboard';
            } else {
                errorDiv.textContent = "Acceso denegado. Esta cuenta no es una Empresa.";
                errorDiv.classList.remove('d-none');
                btnSubmit.disabled = false;
                btnSubmit.textContent = originalBtnText;
            }
        } else {
            errorDiv.textContent = "Credenciales incorrectas.";
            errorDiv.classList.remove('d-none');
            btnSubmit.disabled = false;
            btnSubmit.textContent = originalBtnText;
        }
    } catch (error) {
        console.error(error);
        errorDiv.textContent = "Error de conexión con el servidor.";
        errorDiv.classList.remove('d-none');
        btnSubmit.disabled = false;
        btnSubmit.textContent = originalBtnText;
    }
});