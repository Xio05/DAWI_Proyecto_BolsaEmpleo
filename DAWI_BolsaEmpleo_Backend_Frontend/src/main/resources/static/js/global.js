

//ANTI-RETROCESO
window.addEventListener('pageshow', (event) => {
    if (event.persisted || (window.performance && window.performance.navigation.type === 2)) {
        verificarSesion();
    }
});

document.addEventListener('DOMContentLoaded', verificarSesion);

function verificarSesion() {
    const path = window.location.pathname;
    if (path.includes('/auth/') || path === '/' || path === '/index') return;

    const usuarioStr = localStorage.getItem('usuario');

    if (!usuarioStr) {
        if (path.includes('/empresa/')) {
            window.location.href = '/auth/login-empresa';
        } else if (path.includes('/candidato/')) {
            window.location.href = '/auth/login-candidato';
        } else {
            window.location.href = '/';
        }
        return null;
    }
    return JSON.parse(usuarioStr);
}

//LOGOUT
document.addEventListener('click', async (e) => { // <--- Nota el async
    const btnLogout = e.target.closest('#btnLogoutSidebar') ||
        e.target.closest('#btnLogoutEmpresa') ||
        e.target.closest('#btnLogout');

    if (btnLogout) {
        e.preventDefault();
        if(confirm("¿Estás seguro de que deseas cerrar sesión?")) {

            try {
                //AVISAR AL SERVIDOR QUE CIERRE SESIÓN
                await fetch('/api/v1/auth/logout', { method: 'POST' });
            } catch (error) {
                console.error("Error al cerrar sesión en servidor", error);
            }

            //LIMPIAR LOCALSTORAGE
            localStorage.removeItem('usuario');

            //REDIRIGIR
            window.location.replace('/');
        }
    }
});

window.verificarSesion = verificarSesion;