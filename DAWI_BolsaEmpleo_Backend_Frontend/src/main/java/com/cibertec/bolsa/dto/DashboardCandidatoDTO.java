package com.cibertec.bolsa.dto;

import com.cibertec.bolsa.entity.Curso;
import lombok.Data;
import java.util.List;

@Data
public class DashboardCandidatoDTO {
    // contadores
    private long postulacionesActivas;
    private long totalOfertasCompatibles; // match > 60%

    // barra de progreso
    private int porcentajePerfil;

    // lista de empleos
    private List<OfertaMatchDTO> topOfertas;

    //cursos
    private List<Curso> topCursos;
}