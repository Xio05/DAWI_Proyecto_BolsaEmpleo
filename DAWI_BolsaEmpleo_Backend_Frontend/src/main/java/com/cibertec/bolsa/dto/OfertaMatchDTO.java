package com.cibertec.bolsa.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class OfertaMatchDTO {
    private Integer idOferta;
    private String titulo;
    private String empresaNombre;
    private String ubicacion;
    private String modalidad;
    private BigDecimal salario;
    private LocalDate fechaPublicacion;

    private Integer matchPorcentaje;
}