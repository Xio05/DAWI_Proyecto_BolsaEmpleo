package com.cibertec.bolsa.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostulanteResumenDTO {
    private Integer idPostulacion;
    private Integer idCandidato;
    private String nombre;
    private String email;
    private Integer matchScore;
    private String ciudad;
    private String estado;
    private LocalDateTime fechaPostulacion;
}