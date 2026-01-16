

document.addEventListener('DOMContentLoaded', () => {
    const usuario = verificarSesion();
    if (usuario) {
        cargarInfoEmpresa(usuario);
        initDashboard(usuario.idUsuario);
    }
});

async function initDashboard(idUsuario) {
    try {
        const res = await fetch(`/api/v1/empresa/${idUsuario}/dashboard`);
        const data = await res.json();

        //Contadores
        document.getElementById('statOfertas').textContent = data.ofertasActivas;
        document.getElementById('statPostulantes').textContent = data.totalPostulantes;
        document.getElementById('statRecomendados').textContent = data.candidatosTop;

        // Gráficos
        pintarGraficos(data);

        //Ultimas Ofertas
        pintarOfertas(data.ultimasOfertas);

        //Recomendados
        pintarRecomendados(data.candidatosRecomendados);

    } catch (error) {
        console.error("Error cargando dashboard:", error);
    }
}

function pintarGraficos(data) {
    const commonOptions = {
        responsive: true,
        maintainAspectRatio: false, // clave para q use el alto del css
        plugins: {
            legend: {
                position: 'bottom',
                labels: { boxWidth: 10, font: { size: 10 } }
            }
        }
    };
    new Chart(document.getElementById('chartEstados'), {
        type: 'doughnut',
        data: {
            labels: Object.keys(data.postulacionesPorEstado),
            datasets: [{
                data: Object.values(data.postulacionesPorEstado),
                backgroundColor: ['#7c4dff', '#00b8d4', '#ffc107', '#ff5252']
            }]
        },
        options: commonOptions
    });

    new Chart(document.getElementById('chartSkills'), {
        type: 'pie',
        data: {
            labels: Object.keys(data.habilidadesMasPedidas),
            datasets: [{
                data: Object.values(data.habilidadesMasPedidas),
                backgroundColor: ['#651fff', '#00e5ff', '#1de9b6', '#ff4081']
            }]
        },
        options: commonOptions
    });

    new Chart(document.getElementById('chartEvolucion'), {
        type: 'line',
        data: {
            labels: Object.keys(data.postulacionesPorFecha),
            datasets: [{
                label: 'Postulaciones',
                data: Object.values(data.postulacionesPorFecha),
                borderColor: '#7c4dff',
                tension: 0.4,
                fill: true,
                backgroundColor: 'rgba(124, 77, 255, 0.1)'
            }]
        },
        options: commonOptions
    });
}

function pintarOfertas(ofertas) {
    const container = document.getElementById('containerUltimasOfertas');
    container.innerHTML = '';

    if (ofertas.length === 0) {
        container.innerHTML = `
            <div class="text-center py-4 text-muted border border-dashed rounded-3">
                <i class="bi bi-inbox fs-1 d-block mb-2"></i>
                <p class="mb-2">Aún no has publicado ofertas.</p>
            </div>`;
        return;
    }

    ofertas.forEach(o => {
        const badgeClass = o.estado === 'ACTIVA' ? 'bg-success' : 'bg-secondary';

        const card = document.createElement('div');
        card.className = 'glass-card p-3 mb-2 border hover-effect';
        card.style.cursor = 'pointer';
        card.onclick = () => window.location.href = `/empresa/oferta/${o.idOferta}`;

        card.innerHTML = `
            <div class="d-flex justify-content-between align-items-start">
                <div>
                    <h6 class="fw-bold mb-1 text-primary">${o.titulo}</h6>
                    <p class="text-muted small mb-1 text-truncate" style="max-width: 250px;">
                        ${o.descripcion ? o.descripcion.substring(0, 50) + '...' : 'Sin descripción'}
                    </p>
                    <div class="d-flex gap-2 small">
                        <span class="badge ${badgeClass} bg-opacity-75">${o.estado}</span>
                        <span class="text-muted">
                            <i class="bi bi-calendar"></i> Vence: ${o.fechaVencimiento || 'N/A'}
                        </span>
                    </div>
                </div>
                <div class="text-center ms-2">
                    <h4 class="fw-bold mb-0 text-dark">${o.cantidadPostulantes}</h4>
                    <span class="text-muted" style="font-size: 0.7rem;">Postulantes</span>
                </div>
            </div>
        `;
        container.appendChild(card);
    });
}

function pintarRecomendados(candidatos) {
    const container = document.getElementById('containerRecomendados');
    container.innerHTML = '';

    if (!candidatos || candidatos.length === 0) {
        container.innerHTML = '<p class="text-muted small text-center mt-4">Sin candidatos 100% match aún.</p>';
        return;
    }

    candidatos.forEach(c => {
        container.innerHTML += `
            <div class="d-flex align-items-center gap-3 p-2 border-bottom border-light">
                <div class="avatar-initials">${c.nombreCandidato.charAt(0)}</div>
                <div>
                    <div class="fw-bold small">${c.nombreCandidato}</div>
                    <div class="text-muted" style="font-size: 0.7rem;">${c.tituloOferta}</div>
                </div>
                <div class="ms-auto badge bg-success bg-opacity-10 text-success">${c.matchScore}%</div>
            </div>
        `;
    });
}

function cargarInfoEmpresa(usuario) {
    document.getElementById('nombreEmpresaDisplay').textContent = usuario.nombre || "Mi Empresa";
    document.getElementById('rubroEmpresaDisplay').innerHTML = `<i class="bi bi-briefcase"></i> ${usuario.sector || 'Sector General'}`;
}