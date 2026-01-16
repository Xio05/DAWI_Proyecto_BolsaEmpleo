package com.cibertec.bolsa.mapper;

import com.cibertec.bolsa.dto.EducacionDTO;
import com.cibertec.bolsa.entity.Candidato;
import com.cibertec.bolsa.entity.Educacion;
import org.springframework.stereotype.Component;

@Component
public class EducacionMapper {

    public Educacion dtoAEntidad(EducacionDTO dto, Candidato candidato) {
        Educacion edu = new Educacion();
        edu.setCandidato(candidato);
        edu.setInstitucion(dto.getInstitucion());
        edu.setCarrera(dto.getCarrera());
        edu.setTipoEstudio(dto.getTipoEstudio());
        edu.setEstado(dto.getEstado());
        edu.setFechaInicio(dto.getFechaInicio());
        edu.setFechaFin(dto.getFechaFin());
        return edu;
    }
}