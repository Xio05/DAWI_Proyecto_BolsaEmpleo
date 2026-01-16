package com.cibertec.bolsa.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CandidatoRecomendadoDTO {
    private Integer idCandidato;
    private String nombreCompleto;
    private String titulo;
    private Integer porcentajeMatch;
    private String habilidadesCoincidentes;
}