document.addEventListener('DOMContentLoaded', () => {
    cargarDatosDashboard();
});

async function cargarDatosDashboard() {
    const idUsuario = document.getElementById('idUsuario').value;

    try {
        const response = await fetch(`/api/v1/candidato/${idUsuario}/dashboard`);
        const data = await response.json();

        //barra de progreso
        const barra = document.getElementById('barraProgreso');
        const texto = document.getElementById('textoPorcentaje');

        if (barra) {
            barra.style.setProperty('width', `${data.porcentajePerfil}%`, 'important');
        }
        if (texto) {
            texto.innerText = `${data.porcentajePerfil}%`;
        }

        //contadores
        document.getElementById('contPostulaciones').textContent = data.postulacionesActivas;
        document.getElementById('contCompatibles').textContent = data.totalOfertasCompatibles;

        //top 3 empleos
        const contenedor = document.getElementById('listaEmpleosTop');
        contenedor.innerHTML = ''; // limpiar

        data.topOfertas.forEach(oferta => {
            contenedor.innerHTML += `
                <div class="job-item-card">
                    <div>
                        <h6 class="fw-bold mb-1">${oferta.titulo}</h6>
                        <div class="d-flex align-items-center gap-2">
                            <span class="small text-muted"><i class="bi bi-building me-1"></i>${oferta.empresaNombre}</span>
                            <span class="small text-muted">•</span>
                            <span class="small text-muted"><i class="bi bi-geo-alt me-1"></i>${oferta.ubicacion || 'Remoto'}</span>
                        </div>
                    </div>
                    <div class="text-end">
                        <div class="badge-match mb-2">${oferta.matchPorcentaje}% Match</div>
                        <a href="/candidato/oferta/${oferta.idOferta}" class="btn btn-sm btn-outline-primary rounded-pill px-3">Ver</a>
                    </div>
                </div>
            `;
        });
        const contenedorCursos = document.getElementById('listaCursosTop');
        contenedorCursos.innerHTML = ''; // Limpiar

        data.topCursos.forEach(curso => {
            contenedorCursos.innerHTML += `
        <div class="job-item-card" style="cursor: pointer;" onclick="window.location.href='/candidato/curso/${curso.idCurso}'">
            <div class="d-flex align-items-center gap-3">
                <div class="bg-primary bg-opacity-10 rounded-3 p-2 d-flex align-items-center justify-content-center" style="width: 45px; height: 45px;">
                    <i class="bi bi-mortarboard-fill text-primary"></i>
                </div>
                <div>
                    <h6 class="fw-bold mb-1" style="font-size: 0.9rem; line-height: 1.2;">${curso.nombre}</h6>
                    <span class="text-muted" style="font-size: 0.75rem;">${curso.proveedor} • ${curso.duracionHoras}h</span>
                </div>
            </div>
            <div class="ms-2">
                <i class="bi bi-chevron-right text-muted"></i>
            </div>
        </div>
    `;
        });
    } catch (error) {
        console.error("error cargando dashboard:", error);
    }



}