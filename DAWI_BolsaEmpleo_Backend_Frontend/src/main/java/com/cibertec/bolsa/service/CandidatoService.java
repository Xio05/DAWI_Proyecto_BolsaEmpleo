package com.cibertec.bolsa.service;

import com.cibertec.bolsa.dto.CandidatoUpdateDTO;
import com.cibertec.bolsa.dto.EducacionDTO;
import com.cibertec.bolsa.dto.ExperienciaDTO;
import com.cibertec.bolsa.dto.RegistroHabilidadDTO;
import com.cibertec.bolsa.entity.CandidatoHabilidad;
import com.cibertec.bolsa.entity.Candidato;
import com.cibertec.bolsa.entity.Educacion;
import com.cibertec.bolsa.entity.Experiencia;

import java.util.List;

public interface CandidatoService {

    CandidatoHabilidad registrarHabilidad(Integer idCandidato, RegistroHabilidadDTO dto);
    List<CandidatoHabilidad> listarHabilidadesPorCandidato(Integer idCandidato);
    Candidato actualizarPerfil(Integer idCandidato, CandidatoUpdateDTO dto);
    Experiencia registrarExperiencia(Integer idCandidato, ExperienciaDTO dto);
    Educacion registrarEducacion(Integer idCandidato, EducacionDTO dto);
    Object postularOferta(Integer idCandidato, Integer idOferta);
    Object postularOfertaPorUsuario(Integer idUsuario, Integer idOferta);
    List<?> listarPostulaciones(Integer idCandidato);
    List<?> listarPostulacionesPorUsuario(Integer idUsuario);

}