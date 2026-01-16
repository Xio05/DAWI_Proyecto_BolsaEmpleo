document.addEventListener('DOMContentLoaded', () => {
    cargarDetalleOferta();
});

async function cargarDetalleOferta() {
    const idOferta = document.getElementById('idOferta').value;
    const idCandidato = document.getElementById('idCandidato').value;
    
    try {
        const response = await fetch(`/api/v1/candidato/oferta/${idOferta}`);
        
        if (!response.ok) throw new Error('Error al cargar la oferta');
        
        const oferta = await response.json();
        
        let matchPorcentaje = 0;
        if (idCandidato) {
            try {
                const matchResponse = await fetch(`/api/v1/candidato/${idCandidato}/ofertas?busqueda=${encodeURIComponent(oferta.titulo)}`);
                if (matchResponse.ok) {
                    const ofertas = await matchResponse.json();
                    const ofertaConMatch = ofertas.find(o => o.idOferta == idOferta);
                    if (ofertaConMatch) {
                        matchPorcentaje = ofertaConMatch.matchPorcentaje;
                    }
                }
            } catch (e) {
                console.log('No se pudo obtener el match:', e);
            }
        }
        
        document.getElementById('tituloOferta').textContent = oferta.titulo;
        document.getElementById('titulo').textContent = oferta.titulo;
        document.getElementById('empresa').textContent = oferta.empresa?.nombre || 'Empresa Confidencial';
        document.getElementById('ubicacion').textContent = oferta.ubicacion;
        document.getElementById('modalidad').textContent = oferta.modalidad;
        document.getElementById('descripcion').textContent = oferta.descripcion;
        document.getElementById('estado').textContent = oferta.estado;
        
        const salarioTexto = oferta.salario ? `S/. ${oferta.salario}` : 'A tratar';
        document.getElementById('salario').textContent = salarioTexto;
        document.getElementById('salarioCard').textContent = salarioTexto;
        
        if (oferta.fechaPublicacion) {
            document.getElementById('fechaPublicacion').textContent = 
                new Date(oferta.fechaPublicacion).toLocaleDateString('es-PE');
        }
        
        if (oferta.fechaVencimiento) {
            document.getElementById('fechaVencimiento').textContent = 
                new Date(oferta.fechaVencimiento).toLocaleDateString('es-PE');
        } else {
            document.getElementById('fechaVencimiento').textContent = 'No especificada';
        }
        
        if (oferta.habilidades && oferta.habilidades.length > 0) {
            const habilidadesContainer = document.getElementById('habilidades');
            habilidadesContainer.innerHTML = '';
            
            oferta.habilidades.forEach(habilidad => {
                const badge = document.createElement('span');
                badge.className = 'badge bg-light text-dark me-2 mb-2';
                badge.textContent = habilidad.habilidad?.nombre || habilidad.nombre;
                habilidadesContainer.appendChild(badge);
            });
        } else {
            document.getElementById('habilidadesSection').style.display = 'none';
        }
        
        //badge de match
        const matchBadge = document.getElementById('matchBadge');
        matchBadge.innerHTML = `<i class="bi bi-stars"></i> ${matchPorcentaje}% Match`;
        
        if (matchPorcentaje >= 80) {
            matchBadge.className = 'badge bg-success match-badge';
        } else if (matchPorcentaje >= 50) {
            matchBadge.className = 'badge bg-warning text-dark match-badge';
        } else {
            matchBadge.className = 'badge bg-secondary match-badge';
        }
        
        const estadoBadge = document.getElementById('estado');
        if (oferta.estado === 'ACTIVA') {
            estadoBadge.className = 'badge bg-success';
        } else {
            estadoBadge.className = 'badge bg-secondary';
        }
        
        document.getElementById('cargando').classList.add('d-none');
        document.getElementById('contenidoOferta').classList.remove('d-none');
        
    } catch (error) {
        console.error('Error:', error);
        document.getElementById('cargando').classList.add('d-none');
        document.getElementById('error').classList.remove('d-none');
    }
}

async function postular() {
    const idOferta = document.getElementById('idOferta').value;
    const idUsuario = document.getElementById('idCandidato').value; // Es realmente idUsuario
    
    if (!idUsuario) {
        alert('Debes iniciar sesión para postular');
        return;
    }
    
    try {
        const response = await fetch(`/api/v1/candidato/${idUsuario}/postular/${idOferta}`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            }
        });
        
        if (response.ok) {
            alert('¡Postulación enviada exitosamente!');
            window.location.href = '/candidato/postulaciones';
        } else {
            const errorText = await response.text();
            console.error('Error response:', errorText);
            if (errorText.includes('Ya te has postulado')) {
                alert('Ya te has postulado a esta oferta anteriormente.');
            } else {
                alert('Error al postular: ' + errorText);
            }
        }
    } catch (error) {
        console.error('Error:', error);
        alert('Error al enviar la postulación. Inténtalo de nuevo.');
    }
}