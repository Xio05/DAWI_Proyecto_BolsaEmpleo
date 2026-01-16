document.addEventListener('DOMContentLoaded', () => {
    const idOferta = document.getElementById('idOfertaHidden').value;
    cargarDetallesOferta(idOferta);
    cargarPostulantes(idOferta);
});

async function cargarDetallesOferta(id) {
    try {
        const res = await fetch(`/api/v1/empresa/oferta/${id}`);
        if (!res.ok) throw new Error("No se pudo cargar la oferta");

        const oferta = await res.json();

        document.getElementById('tituloOferta').textContent = oferta.titulo;
        document.getElementById('descOferta').textContent = oferta.descripcion;
        document.getElementById('modalidadOferta').textContent = oferta.modalidad;
        document.getElementById('vencimientoOferta').textContent = oferta.fechaVencimiento;

        document.getElementById('ubicacionOferta').textContent = oferta.ubicacion || 'No especificada';

        const salarioTexto = oferta.salario ? `S/. ${oferta.salario}` : 'A tratar';
        document.getElementById('salarioOferta').textContent = salarioTexto;

        const badge = document.getElementById('badgeEstado');
        badge.textContent = oferta.estado;
        badge.className = oferta.estado === 'ACTIVA' ? 'badge bg-success' : 'badge bg-secondary';

        const container = document.getElementById('contenedorSkills');
        container.innerHTML = ''; // Limpiar mensaje de carga

        if (oferta.habilidades && oferta.habilidades.length > 0) {
            oferta.habilidades.forEach(item => {

                const skillName = item.habilidad.nombre;
                const nivel = item.nivelRequerido;

                //badge
                const span = document.createElement('span');
                span.className = 'badge bg-light text-dark border px-3 py-2';
                span.innerHTML = `<i class="bi bi-check-circle-fill text-primary me-1"></i> ${skillName} (Nivel ${nivel})`;

                container.appendChild(span);
            });
        } else {
            container.innerHTML = '<span class="text-muted small">No se especificaron habilidades.</span>';
        }

    } catch (error) {
        console.error(error);
        alert("Error al cargar los detalles de la oferta");
    }
}

async function cargarPostulantes(idOferta) {
    console.log('Cargando postulantes para oferta:', idOferta);
    try {
        const res = await fetch(`/api/v1/empresa/oferta/${idOferta}/postulantes`);
        console.log('Response status:', res.status);
        if (!res.ok) throw new Error("No se pudieron cargar los postulantes");

        const postulantes = await res.json();
        console.log('Postulantes recibidos:', postulantes);
        const tabla = document.getElementById('tablaPostulantes');
        const contador = document.getElementById('contadorPostulantes');
        const mensajeVacio = document.getElementById('mensajeVacio');

        contador.textContent = postulantes.length;

        if (postulantes.length === 0) {
            tabla.innerHTML = '';
            mensajeVacio.classList.remove('d-none');
            return;
        }

        mensajeVacio.classList.add('d-none');
        tabla.innerHTML = postulantes.map(p => `
        <tr>
            <td>
                <div class="d-flex align-items-center">
                    <div class="bg-light rounded-circle p-2 me-3">
                        <i class="bi bi-person-fill text-secondary"></i>
                    </div>
                    <div>
                        <div class="fw-bold">${p.nombre}</div>
                        <small class="text-muted">${p.email}</small> 
                    </div>
                </div>
            </td>
            <td class="text-center">
                <span class="badge ${p.matchScore >= 80 ? 'bg-success' : p.matchScore >= 50 ? 'bg-warning text-dark' : 'bg-secondary'}">
                    ${p.matchScore || 0}%
                </span>
            </td>
            <td>${p.ciudad || 'No especificada'}</td>
            <td>
                <span class="badge bg-primary">${p.estado}</span>
            </td>
            <td>
                <small class="text-muted">
                    ${new Date(p.fechaPostulacion).toLocaleDateString('es-PE')}
                </small>
            </td>
            <td class="text-end">
                <button onclick="verPerfil(${p.idPostulacion})" class="btn btn-sm btn-outline-primary me-1" title="Ver perfil">
                    <i class="bi bi-eye"></i>
                </button>
                <button onclick="aceptarPostulante(${p.idPostulacion})" class="btn btn-sm btn-outline-success" title="Aceptar">
                    <i class="bi bi-check-lg"></i>
                </button>
            </td>
        </tr>
    `).join('');

    } catch (error) {
        console.error(error);
        document.getElementById('mensajeVacio').classList.remove('d-none');
    }
}

async function aceptarPostulante(idPostulacion) {
    if (!confirm("¿Estás seguro de aceptar a este candidato? Se le enviará un correo de notificación.")) return;

    try {
        const res = await fetch(`/api/v1/empresa/postulacion/${idPostulacion}/aceptar`, {
            method: 'POST'
        });

        if (res.ok) {
            alert("¡Candidato aceptado! El correo ha sido enviado correctamente.");
            const urlParams = new URLSearchParams(window.location.search);
            location.reload();
        } else {
            alert("Error al procesar la solicitud.");
        }
    } catch (error) {
        console.error("Error:", error);
        alert("Hubo un problema con la conexión.");
    }
}
function verPerfil(idPostulacion) {
    window.location.href = `/empresa/candidato-detalle/${idPostulacion}`;
}