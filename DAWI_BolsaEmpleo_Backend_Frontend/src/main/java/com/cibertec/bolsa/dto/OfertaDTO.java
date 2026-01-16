package com.cibertec.bolsa.dto;

import lombok.Data;

@Data
public class OfertaDTO {
    private Integer idOferta;
    private String titulo;
    private String estado;
    private long cantidadPostulantes;
    private String descripcion;
    private String fechaVencimiento;
}
