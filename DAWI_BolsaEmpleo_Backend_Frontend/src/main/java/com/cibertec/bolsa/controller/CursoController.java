package com.cibertec.bolsa.controller;

import com.cibertec.bolsa.repository.CursoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/v1/cursos")
@RequiredArgsConstructor
public class CursoController {

    private final CursoRepository cursoRepo;
    
    private static final Map<Integer, List<Map<String, Object>>> inscripcionesPorCandidato = new ConcurrentHashMap<>();



    @PostMapping("/pagar/{idCandidato}/{idCurso}")
    public ResponseEntity<?> pagarCurso(@PathVariable Integer idCandidato, @PathVariable Integer idCurso) {
        try {
            System.out.println("Procesando pago - Candidato: " + idCandidato + ", Curso: " + idCurso);
            
            var curso = cursoRepo.findById(idCurso).orElseThrow();
            
            Map<String, Object> inscripcion = new HashMap<>();
            inscripcion.put("idInscripcion", System.currentTimeMillis());
            inscripcion.put("fechaInscripcion", LocalDateTime.now().toString());
            inscripcion.put("estado", "PAGADO");
            inscripcion.put("montoPagado", curso.getPrecio());
            
            Map<String, Object> cursoData = new HashMap<>();
            cursoData.put("idCurso", curso.getIdCurso());
            cursoData.put("nombre", curso.getNombre());
            cursoData.put("proveedor", curso.getProveedor());
            cursoData.put("duracionHoras", curso.getDuracionHoras());
            cursoData.put("habilidades", curso.getHabilidades());
            cursoData.put("precio", curso.getPrecio());
            
            inscripcion.put("curso", cursoData);
            
            inscripcionesPorCandidato.computeIfAbsent(idCandidato, k -> new ArrayList<>()).add(inscripcion);
            
            System.out.println("Inscripción guardada en memoria para candidato: " + idCandidato);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Pago procesado exitosamente");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("Error al procesar pago: " + e.getMessage());
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Error al procesar el pago: " + e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }

    @GetMapping("/candidato/{id}")
    public ResponseEntity<?> listarCursosInscritos(@PathVariable Integer id) {
        try {
            System.out.println("Buscando cursos para candidato ID: " + id);
            
            if (id == null || id <= 0) {
                System.err.println("ID de candidato inválido: " + id);
                return ResponseEntity.badRequest().body("ID de candidato inválido");
            }
            
            List<Map<String, Object>> cursos = inscripcionesPorCandidato.getOrDefault(id, new ArrayList<>());
            System.out.println("Cursos encontrados: " + cursos.size());
            System.out.println("Datos completos en memoria: " + inscripcionesPorCandidato);
            return ResponseEntity.ok(cursos);
        } catch (Exception e) {
            System.err.println("Error al buscar cursos: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }
}