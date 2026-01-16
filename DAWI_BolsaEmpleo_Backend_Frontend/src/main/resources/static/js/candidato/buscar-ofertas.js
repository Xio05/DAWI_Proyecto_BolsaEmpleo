document.addEventListener('DOMContentLoaded', () => {
    cargarOfertas();

    // formulario de filtros
    document.getElementById('formFiltros').addEventListener('submit', (e) => {
        e.preventDefault();
        cargarOfertas();
    });
});

async function cargarOfertas() {
    const idCandidato = document.getElementById('idCandidato').value;
    const txtBusqueda = document.getElementById('txtBusqueda').value;
    const selUbicacion = document.getElementById('selUbicacion').value;
    const contenedor = document.getElementById('contenedorOfertas');

    // Spinner de carga
    contenedor.innerHTML = `
        <div class="col-12 text-center py-5">
            <div class="spinner-border text-primary" role="status"></div>
            <p class="mt-2 text-muted">Buscando empleos compatibles...</p>
        </div>
    `;

    try {
        // URL con parámetros
        let url = `/api/v1/candidato/${idCandidato}/ofertas?`;
        if (txtBusqueda) url += `busqueda=${encodeURIComponent(txtBusqueda)}&`;
        if (selUbicacion) url += `ubicacion=${encodeURIComponent(selUbicacion)}`;

        const response = await fetch(url);

        if (!response.ok) throw new Error("Error al cargar ofertas");

        const ofertas = await response.json();

        // Limpiar contenedor
        contenedor.innerHTML = '';

        if (ofertas.length === 0) {
            contenedor.innerHTML = `
                <div class="col-12 text-center py-5">
                    <i class="bi bi-emoji-frown fs-1 text-muted"></i>
                    <p class="mt-3 text-muted">No encontramos ofertas con esos filtros.</p>
                </div>`;
            return;
        }

        //TARJETAS
        const template = document.getElementById('templateOferta');

        ofertas.forEach(oferta => {
            const clone = template.content.cloneNode(true);

            // Llenar datos
            clone.querySelector('.titulo-oferta').textContent = oferta.titulo;
            clone.querySelector('.nombre-empresa').textContent = oferta.empresaNombre || 'Empresa Confidencial';
            clone.querySelector('.ubicacion').textContent = oferta.ubicacion;
            clone.querySelector('.modalidad').textContent = oferta.modalidad;
            clone.querySelector('.salario').textContent = oferta.salario ? `S/. ${oferta.salario}` : 'A tratar';

            // botón Ver Detalle
            clone.querySelector('.btn-ver-detalle').setAttribute('data-id-oferta', oferta.idOferta);

            // LOGICA DEL MATCH con colores
            const badge = clone.querySelector('.badge-match');
            const porcentaje = oferta.matchPorcentaje;

            badge.innerHTML = `<i class="bi bi-stars"></i> ${porcentaje}% Match`;

            if (porcentaje >= 80) {
                badge.className = 'position-absolute top-0 end-0 m-3 badge rounded-pill bg-success shadow-sm badge-match'; // Verde
            } else if (porcentaje >= 50) {
                badge.className = 'position-absolute top-0 end-0 m-3 badge rounded-pill bg-warning text-dark shadow-sm badge-match'; // Amarillo
            } else {
                badge.className = 'position-absolute top-0 end-0 m-3 badge rounded-pill bg-secondary shadow-sm badge-match'; // Gris
            }

            contenedor.appendChild(clone);
        });

    } catch (error) {
        console.error(error);
        contenedor.innerHTML = `<div class="col-12 text-center text-danger">Error al cargar las ofertas.</div>`;
    }
}

function verDetalle(boton) {
    const idOferta = boton.getAttribute('data-id-oferta');
    window.location.href = `/candidato/oferta/${idOferta}`;
}