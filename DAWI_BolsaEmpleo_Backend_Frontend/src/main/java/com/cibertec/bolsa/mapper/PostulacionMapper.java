package com.cibertec.bolsa.mapper;

import com.cibertec.bolsa.dto.PostulanteResumenDTO;
import com.cibertec.bolsa.entity.Postulacion;
import org.springframework.stereotype.Component;

@Component
public class PostulacionMapper {

    public PostulanteResumenDTO entidadADtoResumen(Postulacion postulacion) {
        return PostulanteResumenDTO.builder()
                .idPostulacion(postulacion.getIdPostulacion())
                .idCandidato(postulacion.getCandidato().getIdCandidato())
                .nombre(postulacion.getCandidato().getNombre() + " " + postulacion.getCandidato().getApellido())
                .email(postulacion.getCandidato().getUsuario().getEmail())
                .matchScore(postulacion.getMatchScore())
                .estado(postulacion.getEstado())
                .fechaPostulacion(postulacion.getFechaPostulacion())
                .build();
    }
}