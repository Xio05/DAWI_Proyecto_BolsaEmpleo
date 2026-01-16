package com.cibertec.bolsa.dto;

import lombok.Data;

@Data
public class PostulacionDTO {
    private String nombreCandidato;
    private String tituloOferta;
    private Integer matchScore;
    private String fecha;
}
