const usuario = verificarSesion();

if (usuario) {
    cargarDatosPersonales();
    cargarSkills();
    cargarExperiencia();
    cargarEducacion();
    configurarEventos();
}

//DATOS PERSONALES
function cargarDatosPersonales() {
    document.getElementById('nombreDisplay').textContent = usuario.nombre + ' ' + (usuario.apellido || '');
    document.getElementById('emailDisplay').textContent = usuario.email;
    document.getElementById('cityDisplay').textContent = usuario.ciudad || 'Sin registrar';
    const salario = usuario.expectativaSalarial ? parseFloat(usuario.expectativaSalarial).toFixed(2) : '0.00';
    document.getElementById('salaryDisplay').textContent = salario;
    document.getElementById('telDisplay').textContent = usuario.telefono || 'Sin registrar';

    const bioDisplay = document.getElementById('bioDisplay');
    if (usuario.perfilProfesional) {
        bioDisplay.textContent = usuario.perfilProfesional;
        bioDisplay.classList.remove('fst-italic');
    }
}

function configurarEventos() {
    const btnEditar = document.querySelector('button[data-bs-target="#modalEditarPerfil"]');
    if(btnEditar) {
        btnEditar.addEventListener('click', () => {
            document.getElementById('editTel').value = usuario.telefono || '';
            document.getElementById('editCity').value = usuario.ciudad || '';
            document.getElementById('editSalary').value = usuario.expectativaSalarial || '';
            document.getElementById('editBio').value = usuario.perfilProfesional || '';
        });
    }

    // Checkbox Trabajo Actual Deshabilita Fecha Fin
    const checkActual = document.getElementById('checkTrabajoActual');
    const inputFin = document.getElementById('expFin');
    if(checkActual && inputFin){
        checkActual.addEventListener('change', () => {
            inputFin.disabled = checkActual.checked;
            if(checkActual.checked) inputFin.value = '';
        });
    }

    document.getElementById('formEditarPerfil').addEventListener('submit', guardarPerfil);
    document.getElementById('formSkill').addEventListener('submit', guardarSkill);
    document.getElementById('formExperiencia').addEventListener('submit', guardarExperiencia); // Nuevo
    document.getElementById('formEducacion').addEventListener('submit', guardarEducacion);     // Nuevo
}

//HABILIDADES
async function cargarSkills() {
    const container = document.getElementById('skillsContainer');
    try {
        const res = await fetch(`/api/v1/candidato/${usuario.idPerfil}/habilidades`);
        const skills = await res.json();
        container.innerHTML = '';
        if (skills.length === 0) {
            container.innerHTML = '<p class="text-center text-muted small col-12">No hay habilidades registradas.</p>';
            return;
        }
        skills.forEach(item => {
            container.innerHTML += `
            <div class="col-md-6">
                <div class="p-3 border rounded-3 bg-white bg-opacity-50 position-relative group-hover">
                    <button onclick="borrarSkill(${item.habilidad.idHabilidad})" class="btn btn-link text-danger p-0 position-absolute top-0 end-0 me-2 mt-1"><i class="bi bi-trash"></i></button>
                    <div class="d-flex justify-content-between mb-1"><span class="fw-bold">${item.habilidad.nombre}</span><span class="badge bg-primary rounded-pill">Nivel ${item.nivel}</span></div>
                    <div class="progress" style="height: 6px;"><div class="progress-bar bg-primary" style="width: ${item.nivel * 20}%"></div></div>
                </div>
            </div>`;
        });
    } catch (e) { console.error(e); }
}

//EXPERIENCIA LABORAL
async function cargarExperiencia() {
    const container = document.getElementById('experienciaContainer');
    try {
        const res = await fetch(`/api/v1/candidato/${usuario.idPerfil}/experiencia`);
        const lista = await res.json();
        container.innerHTML = '';
        if (lista.length === 0) {
            container.innerHTML = '<p class="text-center text-muted small">Sin experiencia registrada.</p>';
            return;
        }
        lista.forEach(exp => {
            const fechaFinStr = exp.trabajoActual ? '<span class="badge bg-success bg-opacity-75">Actualidad</span>' : (exp.fechaFin || '---');
            container.innerHTML += `
            <div class="p-3 bg-white bg-opacity-50 border rounded-3 position-relative">
                <button onclick="borrarExperiencia(${exp.idExperiencia})" class="btn btn-link text-danger p-0 position-absolute top-0 end-0 me-3 mt-2"><i class="bi bi-trash"></i></button>
                <h6 class="fw-bold mb-1">${exp.puesto}</h6>
                <div class="text-primary small fw-bold mb-2">${exp.empresa}</div>
                <div class="small text-muted mb-2">
                    <i class="bi bi-calendar3"></i> ${exp.fechaInicio} - ${fechaFinStr}
                </div>
                <p class="small text-muted mb-0">${exp.descripcion || ''}</p>
            </div>`;
        });
    } catch (e) { console.error(e); }
}

async function guardarExperiencia(e) {
    e.preventDefault();
    const data = {
        empresa: document.getElementById('expEmpresa').value,
        puesto: document.getElementById('expPuesto').value,
        fechaInicio: document.getElementById('expInicio').value,
        fechaFin: document.getElementById('expFin').value || null,
        trabajoActual: document.getElementById('checkTrabajoActual').checked,
        descripcion: document.getElementById('expDesc').value
    };

    try {
        const res = await fetch(`/api/v1/candidato/${usuario.idPerfil}/experiencia`, {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(data)
        });
        if(res.ok) {
            bootstrap.Modal.getInstance(document.getElementById('modalExperiencia')).hide();
            document.getElementById('formExperiencia').reset(); // Limpiar form
            cargarExperiencia();
        } else {
            alert("Error al guardar experiencia");
        }
    } catch(e) { console.error(e); }
}

async function borrarExperiencia(id) {
    if(!confirm("¿Eliminar este registro?")) return;
    try {
        const res = await fetch(`/api/v1/candidato/experiencia/${id}`, { method: 'DELETE' });
        if(res.ok) cargarExperiencia();
    } catch(e) { console.error(e); }
}

//EDUCACION
async function cargarEducacion() {
    const container = document.getElementById('educacionContainer');
    try {
        const res = await fetch(`/api/v1/candidato/${usuario.idPerfil}/educacion`);
        const lista = await res.json();
        container.innerHTML = '';
        if (lista.length === 0) {
            container.innerHTML = '<p class="text-center text-muted small">Sin educación registrada.</p>';
            return;
        }
        lista.forEach(edu => {
            const fechaFinStr = edu.fechaFin || 'Presente';
            container.innerHTML += `
            <div class="d-flex gap-3 p-3 bg-white bg-opacity-50 border rounded-3 position-relative align-items-center">
                 <button onclick="borrarEducacion(${edu.idEducacion})" class="btn btn-link text-danger p-0 position-absolute top-0 end-0 me-3 mt-2"><i class="bi bi-trash"></i></button>
                <div class="bg-white p-2 rounded-circle shadow-sm text-primary">
                    <i class="bi bi-mortarboard-fill fs-4"></i>
                </div>
                <div>
                    <h6 class="fw-bold mb-0">${edu.institucion}</h6>
                    <div class="small text-muted">${edu.tipoEstudio} en ${edu.carrera}</div>
                    <div class="small text-muted mt-1">
                        <span class="badge bg-light text-dark border">${edu.estado}</span> 
                        <span class="ms-2"><i class="bi bi-calendar"></i> ${edu.fechaInicio} - ${fechaFinStr}</span>
                    </div>
                </div>
            </div>`;
        });
    } catch (e) { console.error(e); }
}

async function guardarEducacion(e) {
    e.preventDefault();
    const data = {
        institucion: document.getElementById('eduInst').value,
        carrera: document.getElementById('eduCarrera').value,
        tipoEstudio: document.getElementById('eduTipo').value,
        estado: document.getElementById('eduEstado').value,
        fechaInicio: document.getElementById('eduInicio').value,
        fechaFin: document.getElementById('eduFin').value || null
    };

    try {
        const res = await fetch(`/api/v1/candidato/${usuario.idPerfil}/educacion`, {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(data)
        });
        if(res.ok) {
            bootstrap.Modal.getInstance(document.getElementById('modalEducacion')).hide();
            document.getElementById('formEducacion').reset();
            cargarEducacion();
        } else {
            alert("Error al guardar educación");
        }
    } catch(e) { console.error(e); }
}

async function borrarEducacion(id) {
    if(!confirm("¿Eliminar este registro?")) return;
    try {
        const res = await fetch(`/api/v1/candidato/educacion/${id}`, { method: 'DELETE' });
        if(res.ok) cargarEducacion();
    } catch(e) { console.error(e); }
}

// FUNCIONES GLOBALES PARA ONCLICK
window.borrarSkill = borrarSkill;
window.borrarExperiencia = borrarExperiencia;
window.borrarEducacion = borrarEducacion;

async function borrarSkill(idHabilidad) {
    if(!confirm("¿Seguro que quieres eliminar esta habilidad?")) return;
    try {
        const res = await fetch(`/api/v1/candidato/${usuario.idPerfil}/habilidad/${idHabilidad}`, { method: 'DELETE' });
        if(res.ok) cargarSkills();
    } catch(e) { console.error(e); }
}

async function guardarPerfil(e) {
    e.preventDefault();
    const data = {
        telefono: document.getElementById('editTel').value,
        ciudad: document.getElementById('editCity').value,
        expectativaSalarial: document.getElementById('editSalary').value,
        perfilProfesional: document.getElementById('editBio').value
    };

    try {
        const res = await fetch(`/api/v1/candidato/${usuario.idPerfil}`, {
            method: 'PUT',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(data)
        });

        if(res.ok) {
            usuario.telefono = data.telefono;
            usuario.ciudad = data.ciudad;
            usuario.expectativaSalarial = data.expectativaSalarial;
            usuario.perfilProfesional = data.perfilProfesional;
            localStorage.setItem('usuario', JSON.stringify(usuario));

            alert("Perfil actualizado correctamente");
            location.reload();
        } else {
            alert("Error al actualizar perfil");
        }
    } catch (error) {
        console.error(error);
        alert("Error de conexión");
    }
}

async function guardarSkill(e) {
    e.preventDefault();
    const idHabilidad = document.getElementById('selectHabilidad').value;
    const nivel = document.getElementById('rangeNivel').value;

    try {
        const res = await fetch(`/api/v1/candidato/${usuario.idPerfil}/habilidad`, {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({ idHabilidad, nivel })
        });

        if(res.ok) {
            const modal = bootstrap.Modal.getInstance(document.getElementById('modalSkill'));
            modal.hide();
            cargarSkills();
        } else {
            const err = await res.json();
            alert("Error: " + (err.error || "No se pudo guardar"));
        }
    } catch (e) { alert("Error de conexión"); }
}

window.borrarSkill = borrarSkill;