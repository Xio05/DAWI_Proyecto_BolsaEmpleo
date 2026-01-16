document.addEventListener('DOMContentLoaded', () => {
    const usuario = verificarSesion();
    const grid = document.getElementById('gridOfertas');
    const inputBusqueda = document.getElementById('buscador');
    const selectFiltro = document.getElementById('filtroEstado');

    let ofertasGlobal = [];

    if (usuario) {
        cargarOfertas(usuario.idPerfil);
    }

    async function cargarOfertas(idEmpresa) {
        try {
            const res = await fetch(`/api/v1/empresa/${idEmpresa}/ofertas`);
            if (!res.ok) throw new Error("Error fetching ofertas");

            ofertasGlobal = await res.json();
            renderizarOfertas(ofertasGlobal);

        } catch (error) {
            console.error(error);
            grid.innerHTML = '<div class="alert alert-danger">Error al cargar las ofertas.</div>';
        }
    }

    function renderizarOfertas(lista) {
        grid.innerHTML = '';

        if (lista.length === 0) {
            grid.innerHTML = `
                <div class="col-12 text-center py-5 opacity-50">
                    <i class="bi bi-emoji-frown fs-1"></i>
                    <p class="mt-2">No se encontraron ofertas.</p>
                </div>`;
            return;
        }

        lista.forEach(oferta => {
            const esActiva = oferta.estado === 'ACTIVA';
            const badge = esActiva
                ? '<span class="badge bg-success">Activa</span>'
                : '<span class="badge bg-secondary">Cerrada</span>';

            const cardHTML = `
                <div class="col-md-6 col-xl-4">
                    <a href="/empresa/oferta/${oferta.idOferta}" class="text-decoration-none text-dark">
                        <div class="glass-card h-100 p-4 hover-effect d-flex flex-column">
                            <div class="d-flex justify-content-between align-items-start mb-3">
                                <div class="bg-primary bg-opacity-10 p-3 rounded-circle text-primary">
                                    <i class="bi bi-briefcase-fill fs-4"></i>
                                </div>
                                ${badge}
                            </div>
                            
                            <h5 class="fw-bold mb-2">${oferta.titulo}</h5>
                            
                            <div class="mb-3">
                                <p class="text-muted small mb-1"><i class="bi bi-geo-alt"></i> ${oferta.modalidad}</p>
                                <p class="text-muted small mb-1"><i class="bi bi-cash"></i> ${oferta.salario ? 'S/. ' + oferta.salario : 'A tratar'}</p>
                                <p class="text-muted small mb-0"><i class="bi bi-calendar-event"></i> Vence: ${oferta.fechaVencimiento}</p>
                            </div>

                            <div class="mt-auto pt-3 border-top border-light d-flex justify-content-between align-items-center text-muted small">
                                <span>Ver detalles &rarr;</span>
                                <span><strong>0</strong> postulantes</span>
                            </div>
                        </div>
                    </a>
                </div>
            `;
            grid.insertAdjacentHTML('beforeend', cardHTML);
        });
    }

    //FILTRADO
    function aplicarFiltros() {
        const texto = inputBusqueda.value.toLowerCase();
        const estado = selectFiltro.value;

        const filtradas = ofertasGlobal.filter(oferta => {
            const cumpleTexto = oferta.titulo.toLowerCase().includes(texto);
            const cumpleEstado = (estado === 'TODOS') || (oferta.estado === estado);
            return cumpleTexto && cumpleEstado;
        });

        renderizarOfertas(filtradas);
    }

    inputBusqueda.addEventListener('input', aplicarFiltros);
    selectFiltro.addEventListener('change', aplicarFiltros);
});