package com.cibertec.bolsa.mapper;

import com.cibertec.bolsa.dto.ExperienciaDTO;
import com.cibertec.bolsa.entity.Candidato;
import com.cibertec.bolsa.entity.Experiencia;
import org.springframework.stereotype.Component;

@Component
public class ExperienciaMapper {

    public Experiencia dtoAEntidad(ExperienciaDTO dto, Candidato candidato) {
        Experiencia ex = new Experiencia();
        ex.setCandidato(candidato);
        ex.setEmpresa(dto.getEmpresa());
        ex.setPuesto(dto.getPuesto());
        ex.setDescripcion(dto.getDescripcion());
        ex.setFechaInicio(dto.getFechaInicio());
        ex.setTrabajoActual(dto.getTrabajoActual());
        if (Boolean.TRUE.equals(dto.getTrabajoActual())) {
            ex.setFechaFin(null);
        } else {
            ex.setFechaFin(dto.getFechaFin());
        }

        return ex;
    }
}