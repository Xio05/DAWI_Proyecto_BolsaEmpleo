package com.cibertec.bolsa.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class DashboardEmpresaDTO {
    private long ofertasActivas;
    private long totalPostulantes;
    private long candidatosTop;

    // para los gráficos
    private Map<String, Long> postulacionesPorEstado;
    private Map<String, Long> postulacionesPorFecha;
    private Map<String, Long> habilidadesMasPedidas;

    private List<OfertaDTO> ultimasOfertas;
    private List<PostulacionDTO> candidatosRecomendados;
}
