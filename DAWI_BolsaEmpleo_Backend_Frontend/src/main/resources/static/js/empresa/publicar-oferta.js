
document.addEventListener('DOMContentLoaded', () => {
    const usuario = verificarSesion();
    const container = document.getElementById('skillsContainer');
    const btnAdd = document.getElementById('btnAgregarSkill');
    const emptyMsg = document.getElementById('emptyMsg');

    //AGREGAR FILA
    btnAdd.addEventListener('click', () => {
        if(emptyMsg) emptyMsg.style.display = 'none';

        const div = document.createElement('div');
        div.className = 'row g-2 align-items-center skill-row mb-2'; // Agregué mb-2 para espacio

        let options = '<option value="">Seleccione...</option>';
        if (typeof listaHabilidadesBD !== 'undefined') {
            listaHabilidadesBD.forEach(h => {
                options += `<option value="${h.idHabilidad}">${h.nombre}</option>`;
            });
        }

        div.innerHTML = `
            <div class="col-md-6">
                <select class="form-select form-control-glass skill-select" required>
                    ${options}
                </select>
            </div>
            <div class="col-md-4">
                <select class="form-select form-control-glass skill-level" required>
                    <option value="1">Básico (1)</option>
                    <option value="2">Pre-Intermedio (2)</option>
                    <option value="3">Intermedio (3)</option>
                    <option value="4">Avanzado (4)</option>
                    <option value="5">Experto (5)</option>
                </select>
            </div>
            <div class="col-md-2">
                <button type="button" class="btn btn-outline-danger w-100 btn-remove">
                    <i class="bi bi-trash"></i>
                </button>
            </div>
        `;

        div.querySelector('.btn-remove').addEventListener('click', () => {
            div.remove();
            if(container.children.length === 0 && emptyMsg) emptyMsg.style.display = 'block';
        });

        container.appendChild(div);
    });

    //ENVIAR FORM
    document.getElementById('formPublicarOferta').addEventListener('submit', async (e) => {
        e.preventDefault();

        // VALIDAR DUPLICADOS
        const skillsRows = document.querySelectorAll('.skill-row');
        let habilidades = [];
        let idsVistos = new Set();
        let hayDuplicados = false;

        skillsRows.forEach(row => {
            const id = row.querySelector('.skill-select').value;
            const nivel = row.querySelector('.skill-level').value;

            if(id) {
                if (idsVistos.has(id)) {
                    hayDuplicados = true;
                }
                idsVistos.add(id);

                habilidades.push({
                    idHabilidad: parseInt(id),
                    nivel: parseInt(nivel)
                });
            }
        });

        if (hayDuplicados) {
            alert("⚠️ Error: Has seleccionado la misma habilidad dos veces. Elimina o cambia una.");
            return;
        }

        //PREPARAR DATOS
        const data = {
            titulo: document.getElementById('titulo').value,
            descripcion: document.getElementById('descripcion').value,
            modalidad: document.getElementById('modalidad').value,

            // AGREGADO AQUI:
            ubicacion: document.getElementById('ubicacion').value,

            salario: document.getElementById('salario').value ? parseFloat(document.getElementById('salario').value) : null,
            fechaVencimiento: document.getElementById('fechaVencimiento').value,
            habilidades: habilidades
        };

        console.log("Enviando oferta:", data);

        //ENVIAR AL BACKEND
        try {
            if (!usuario.idPerfil) {
                alert("Error de sesión: No se encuentra el ID de la empresa. Por favor vuelve a iniciar sesión.");
                return;
            }

            const res = await fetch(`/api/v1/empresa/${usuario.idPerfil}/oferta`, {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify(data)
            });

            if(res.ok) {
                alert("✅ ¡Oferta publicada con éxito!");
                window.location.href = '/empresa/dashboard';
            } else {
                const err = await res.json();
                console.error("Error del servidor:", err);

                let mensaje = "No se pudo publicar.";

                if (err.errors) {
                    mensaje = "Errores de validación:\n";
                    if(Array.isArray(err.errors)) {
                        err.errors.forEach(e => mensaje += `- ${e.defaultMessage || e.field}\n`);
                    } else {
                        mensaje += JSON.stringify(err.errors);
                    }
                } else if (err.message) {
                    mensaje = "Error: " + err.message;
                }

                alert(mensaje);
            }
        } catch (error) {
            console.error(error);
            alert("Error de conexión con el servidor. Revisa la consola.");
        }
    });
});