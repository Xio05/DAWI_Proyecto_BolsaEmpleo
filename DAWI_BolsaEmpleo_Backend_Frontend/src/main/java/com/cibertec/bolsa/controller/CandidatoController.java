package com.cibertec.bolsa.controller;

import com.cibertec.bolsa.dto.*;
import com.cibertec.bolsa.entity.*;
import com.cibertec.bolsa.repository.CandidatoHabilidadRepository;
import com.cibertec.bolsa.repository.CandidatoRepository;
import com.cibertec.bolsa.repository.EducacionRepository;
import com.cibertec.bolsa.repository.ExperienciaRepository;
import com.cibertec.bolsa.service.CandidatoService;
import com.cibertec.bolsa.service.OfertaService;
import com.cibertec.bolsa.service.impl.ReporteService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/candidato")
@RequiredArgsConstructor
public class CandidatoController {

    private final CandidatoService candidatoService;
    private final ExperienciaRepository experienciaRepository;
    private final EducacionRepository educacionRepository;
    private final OfertaService ofertaService;
    private final CandidatoHabilidadRepository candidatoHabilidadRepository;
    private final ReporteService reporteService;
    private final CandidatoRepository candidatoRepository;


    // POST http://localhost:8091/api/v1/candidato/{id}/habilidad
    @PostMapping("/{id}/habilidad")
    public ResponseEntity<?> registrarHabilidad(
            @PathVariable Integer id, // Captura el ID
            @Valid @RequestBody RegistroHabilidadDTO dto // Captura el resto del JSON
    ) {
        var nuevaSkill = candidatoService.registrarHabilidad(id, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaSkill);
    }

    // GET http://localhost:8091/api/v1/candidato/1/habilidades
    @GetMapping("/{id}/habilidades")
    public ResponseEntity<?> listarHabilidades(@PathVariable Integer id) {
        var lista = candidatoService.listarHabilidadesPorCandidato(id);
        return ResponseEntity.ok(lista);
    }

    //ACTUALIZAR PERFIL
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarPerfil(@PathVariable Integer id, @RequestBody CandidatoUpdateDTO dto) {
        var candidatoActualizado = candidatoService.actualizarPerfil(id, dto);
        return ResponseEntity.ok(candidatoActualizado);
    }

    //repo directo
    @Autowired
    private com.cibertec.bolsa.repository.CandidatoHabilidadRepository skillRepo;
    @DeleteMapping("/{idCandidato}/habilidad/{idHabilidad}")
    public ResponseEntity<?> eliminarSkill(@PathVariable Integer idCandidato, @PathVariable Integer idHabilidad) {
        // Buscamos la relación específica
        var relacion = skillRepo.findByCandidato_IdCandidato(idCandidato).stream()
                .filter(s -> s.getHabilidad().getIdHabilidad().equals(idHabilidad))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Habilidad no encontrada en este perfil"));

        skillRepo.delete(relacion);
        return ResponseEntity.noContent().build();
    }



    //Listar Experiencias
    @GetMapping("/{id}/experiencia")
    public ResponseEntity<?> listarExperiencia(@PathVariable Integer id) {
        return ResponseEntity.ok(experienciaRepository.findByCandidato_IdCandidatoOrderByFechaInicioDesc(id));
    }

    //Agregar Experiencia
    @PostMapping("/{id}/experiencia")
    public ResponseEntity<?> agregarExperiencia(@PathVariable Integer id, @RequestBody ExperienciaDTO dto) {
        var nueva = candidatoService.registrarExperiencia(id, dto);
        return ResponseEntity.ok(nueva);
    }

    //Borrar Experiencia
    @DeleteMapping("/experiencia/{idExp}")
    public ResponseEntity<?> borrarExperiencia(@PathVariable Integer idExp) {
        experienciaRepository.deleteById(idExp);
        return ResponseEntity.noContent().build();
    }

    //EDUCACION
    @GetMapping("/{id}/educacion")
    public ResponseEntity<?> listarEducacion(@PathVariable Integer id) {
        return ResponseEntity.ok(educacionRepository.findByCandidato_IdCandidatoOrderByFechaInicioDesc(id));
    }

    @PostMapping("/{id}/educacion")
    public ResponseEntity<?> agregarEducacion(@PathVariable Integer id, @RequestBody EducacionDTO dto) {
        var nueva = candidatoService.registrarEducacion(id, dto);
        return ResponseEntity.ok(nueva);
    }

    @DeleteMapping("/educacion/{idEdu}")
    public ResponseEntity<?> borrarEducacion(@PathVariable Integer idEdu) {
        educacionRepository.deleteById(idEdu);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/dashboard")
    public ResponseEntity<DashboardCandidatoDTO> getDashboard(@PathVariable Integer id) {
        return ResponseEntity.ok(ofertaService.obtenerDashboardCandidato(id));
    }


    //CURSOS
    @Autowired
    private com.cibertec.bolsa.repository.InscripcionCursoRepository inscripcionRepo;
    @Autowired
    private com.cibertec.bolsa.repository.CursoRepository cursoRepo;
    @Autowired
    private com.cibertec.bolsa.repository.CandidatoRepository candidatoRepo;

    @PostMapping("/{idCandidato}/curso/{idCurso}/pagar")
    public ResponseEntity<?> pagarCurso(@PathVariable Integer idCandidato, @PathVariable Integer idCurso) {
        System.out.println("Procesando pago - Candidato: " + idCandidato + ", Curso: " + idCurso);
        
        var candidato = candidatoRepo.findById(idCandidato).orElseThrow();
        var curso = cursoRepo.findById(idCurso).orElseThrow();
        
        System.out.println("Candidato encontrado: " + candidato.getNombre());
        System.out.println("Curso encontrado: " + curso.getNombre());
        
        var inscripcion = new com.cibertec.bolsa.entity.InscripcionCurso();
        inscripcion.setCandidato(candidato);
        inscripcion.setCurso(curso);
        inscripcion.setFechaInscripcion(java.time.LocalDateTime.now());
        inscripcion.setEstado("PAGADO");
        inscripcion.setMontoPagado(curso.getPrecio());
        
        var saved = inscripcionRepo.save(inscripcion);
        System.out.println("Inscripción guardada con ID: " + saved.getIdInscripcion());
        
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/{id}/cursos")
    public ResponseEntity<?> listarCursosInscritos(@PathVariable Integer id) {
        System.out.println("Buscando cursos para candidato ID: " + id);
        var cursos = inscripcionRepo.findByCandidato_IdCandidatoOrderByFechaInscripcionDesc(id);
        System.out.println("Cursos encontrados: " + cursos.size());
        return ResponseEntity.ok(cursos);
    }

    @GetMapping("/{id}/ofertas")
    public ResponseEntity<List<OfertaMatchDTO>> buscarOfertas(
            @PathVariable Integer id,
            @RequestParam(required = false) String busqueda,
            @RequestParam(required = false) String ubicacion) {

        List<OfertaMatchDTO> ofertas = ofertaService.obtenerOfertasConMatch(id, busqueda, ubicacion);
        return ResponseEntity.ok(ofertas);
    }

    @GetMapping("/oferta/{idOferta}")
    public ResponseEntity<?> obtenerDetalleOferta(@PathVariable Integer idOferta) {
        var oferta = ofertaService.obtenerOfertaPorId(idOferta);
        return ResponseEntity.ok(oferta);
    }

    @PostMapping("/{idUsuario}/postular/{idOferta}")
    public ResponseEntity<?> postularOferta(@PathVariable Integer idUsuario, @PathVariable Integer idOferta) {
        var postulacion = candidatoService.postularOfertaPorUsuario(idUsuario, idOferta);
        return ResponseEntity.ok(postulacion);
    }

    @GetMapping("/{idUsuario}/postulaciones")
    public ResponseEntity<?> listarPostulaciones(@PathVariable Integer idUsuario) {
        var postulaciones = candidatoService.listarPostulacionesPorUsuario(idUsuario);
        return ResponseEntity.ok(postulaciones);
    }

    @GetMapping("/{id}/descargar-cv")
    public void descargarCV(@PathVariable("id") Integer idCandidato, HttpServletResponse response) throws IOException {

        Candidato candidato = candidatoRepository.findById(idCandidato)
                .orElseThrow(() -> new RuntimeException("Candidato no encontrado"));

        //datos
        List<Experiencia> experiencias = experienciaRepository.findByCandidato_IdCandidatoOrderByFechaInicioDesc(idCandidato);
        List<Educacion> educaciones = educacionRepository.findByCandidato_IdCandidatoOrderByFechaInicioDesc(idCandidato);
        List<CandidatoHabilidad> habilidades = candidatoHabilidadRepository.findByCandidato_IdCandidato(idCandidato);

        //Generar PDF
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=CV_" + candidato.getNombre() + ".pdf");

        reporteService.exportarCvCandidatoPDF(response, candidato, experiencias, educaciones, habilidades);
    }
















}