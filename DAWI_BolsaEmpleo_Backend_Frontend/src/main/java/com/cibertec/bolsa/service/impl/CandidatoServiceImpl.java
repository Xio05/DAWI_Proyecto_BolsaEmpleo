package com.cibertec.bolsa.service.impl;

import com.cibertec.bolsa.dto.EducacionDTO;
import com.cibertec.bolsa.dto.ExperienciaDTO;
import com.cibertec.bolsa.dto.RegistroHabilidadDTO;
import com.cibertec.bolsa.dto.CandidatoUpdateDTO;
import com.cibertec.bolsa.mapper.ExperienciaMapper;
import com.cibertec.bolsa.mapper.EducacionMapper;

import com.cibertec.bolsa.entity.*;
import com.cibertec.bolsa.repository.*;
import com.cibertec.bolsa.service.CandidatoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;

@Service
@RequiredArgsConstructor
public class CandidatoServiceImpl implements CandidatoService {

    private final CandidatoHabilidadRepository candidatoHabilidadRepo;
    private final CandidatoRepository candidatoRepo;
    private final HabilidadRepository habilidadRepo;
    private final ExperienciaRepository experienciaRepo;
    private final EducacionRepository educacionRepo;
    private final ExperienciaMapper experienciaMapper;
    private final EducacionMapper educacionMapper;
    private final PostulacionRepository postulacionRepository;
    private final OfertaRepository ofertaRepository;

    @Override
    @Transactional
    public CandidatoHabilidad registrarHabilidad(Integer idCandidato, RegistroHabilidadDTO dto) {

        Candidato candidato = candidatoRepo.findById(idCandidato)
                .orElseThrow(() -> new RuntimeException("El candidato con ID " + idCandidato + " no existe."));

        Habilidad habilidad = habilidadRepo.findById(dto.getIdHabilidad())
                .orElseThrow(() -> new RuntimeException("La habilidad no existe."));

        if (candidatoHabilidadRepo.existsByCandidato_IdCandidatoAndHabilidad_IdHabilidad(
                idCandidato, dto.getIdHabilidad())) {
            throw new RuntimeException("El candidato ya posee esta habilidad.");
        }

        CandidatoHabilidad nuevaRelacion = new CandidatoHabilidad();
        nuevaRelacion.setCandidato(candidato);
        nuevaRelacion.setHabilidad(habilidad);
        nuevaRelacion.setNivel(dto.getNivel());

        return candidatoHabilidadRepo.save(nuevaRelacion);
    }

    @Override
    public List<CandidatoHabilidad> listarHabilidadesPorCandidato(Integer idCandidato) {
        return candidatoHabilidadRepo.findByCandidato_IdCandidato(idCandidato);
    }

    @Override
    @Transactional
    public Candidato actualizarPerfil(Integer idCandidato, CandidatoUpdateDTO dto) {
        Candidato candidato = candidatoRepo.findById(idCandidato)
                .orElseThrow(() -> new RuntimeException("Candidato no encontrado"));
        if(dto.getTelefono() != null) candidato.setTelefono(dto.getTelefono());
        if(dto.getCiudad() != null) candidato.setCiudad(dto.getCiudad());
        if(dto.getExpectativaSalarial() != null) candidato.setExpectativaSalarial(dto.getExpectativaSalarial());
        if(dto.getPerfilProfesional() != null) candidato.setPerfilProfesional(dto.getPerfilProfesional());

        return candidatoRepo.save(candidato);
    }


    @Override
    @Transactional
    public Experiencia registrarExperiencia(Integer idCandidato, ExperienciaDTO dto) {
        Candidato candidato = candidatoRepo.findById(idCandidato)
                .orElseThrow(() -> new RuntimeException("Candidato no encontrado"));

        Experiencia ex = experienciaMapper.dtoAEntidad(dto, candidato);

        // Si trabaja actualmente la fecha fin debe ser nula
        if (Boolean.TRUE.equals(dto.getTrabajoActual())) {
            ex.setFechaFin(null);
        } else {
            ex.setFechaFin(dto.getFechaFin());
        }

        return experienciaRepo.save(ex);
    }

    @Override
    @Transactional
    public Educacion registrarEducacion(Integer idCandidato, EducacionDTO dto) {
        Candidato candidato = candidatoRepo.findById(idCandidato)
                .orElseThrow(() -> new RuntimeException("Candidato no encontrado"));

        Educacion edu = educacionMapper.dtoAEntidad(dto, candidato);

        return educacionRepo.save(edu);
    }

    @Override
    public Object postularOferta(Integer idCandidato, Integer idOferta) {
        // Verificar si ya existe la postulación
        if (postulacionRepository.existsByOferta_IdOfertaAndCandidato_IdCandidato(idOferta, idCandidato)) {
            throw new RuntimeException("Ya te has postulado a esta oferta");
        }
        
        var candidato = candidatoRepo.findById(idCandidato).orElseThrow();
        var oferta = ofertaRepository.findById(idOferta).orElseThrow();
        
        // Calcular match
        int matchScore = calcularMatch(oferta.getHabilidades(), candidato.getHabilidades());
        
        var postulacion = new Postulacion();
        postulacion.setCandidato(candidato);
        postulacion.setOferta(oferta);
        postulacion.setFechaPostulacion(java.time.LocalDateTime.now());
        postulacion.setEstado("POSTULADO");
        postulacion.setMatchScore(matchScore);
        
        return postulacionRepository.save(postulacion);
    }

    private int calcularMatch(java.util.List<com.cibertec.bolsa.entity.OfertaHabilidad> requeridas, 
                             java.util.List<com.cibertec.bolsa.entity.CandidatoHabilidad> delCandidato) {
        if (requeridas == null || requeridas.isEmpty()) {
            return 50;
        }

        double puntos = 0;
        double totalRequeridos = requeridas.size();

        for (var req : requeridas) {
            var skillEncontrada = delCandidato.stream()
                .filter(candSkill -> candSkill.getHabilidad().getIdHabilidad().equals(req.getHabilidad().getIdHabilidad()))
                .findFirst();

            if (skillEncontrada.isPresent()) {
                double nivelCand = skillEncontrada.get().getNivel();
                double nivelReq = req.getNivelRequerido();

                if (nivelCand >= nivelReq) {
                    puntos += 1.0;
                } else {
                    puntos += (nivelCand / nivelReq);
                }
            }
        }

        return (int) Math.round((puntos / totalRequeridos) * 100);
    }

    @Override
    public Object postularOfertaPorUsuario(Integer idUsuario, Integer idOferta) {
        // Buscar candidato por ID de usuario
        var candidato = candidatoRepo.findByUsuario_IdUsuario(idUsuario)
                .orElseThrow(() -> new RuntimeException("Candidato no encontrado"));
        
        return postularOferta(candidato.getIdCandidato(), idOferta);
    }

    @Override
    public List<?> listarPostulaciones(Integer idCandidato) {
        return postulacionRepository.findByCandidato_IdCandidatoOrderByFechaPostulacionDesc(idCandidato);
    }

    @Override
    public List<?> listarPostulacionesPorUsuario(Integer idUsuario) {
        var candidato = candidatoRepo.findByUsuario_IdUsuario(idUsuario)
                .orElseThrow(() -> new RuntimeException("Candidato no encontrado"));
        return listarPostulaciones(candidato.getIdCandidato());
    }

}