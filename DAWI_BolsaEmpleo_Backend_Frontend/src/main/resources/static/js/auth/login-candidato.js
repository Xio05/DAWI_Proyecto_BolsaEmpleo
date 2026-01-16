document.getElementById('loginForm').addEventListener('submit', async (e) => {
    e.preventDefault();

    const email = document.getElementById('email').value;
    const password = document.getElementById('password').value;
    const errorDiv = document.getElementById('errorMessage');

    try {
        // LLAMADA A LA API
        const response = await fetch('/api/v1/auth/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email, password })
        });

        const data = await response.json();

        if (response.ok) {
            //Guarda datos en el navegador y redirige
            localStorage.setItem('usuario', JSON.stringify(data));
            window.location.href = '/candidato/dashboard';
        } else {
            errorDiv.textContent = "Credenciales incorrectas. Intenta de nuevo.";
            errorDiv.classList.remove('d-none');
        }
    } catch (error) {
        console.error("Error:", error);
        errorDiv.textContent = "Error de conexión con el servidor.";
        errorDiv.classList.remove('d-none');
    }
});