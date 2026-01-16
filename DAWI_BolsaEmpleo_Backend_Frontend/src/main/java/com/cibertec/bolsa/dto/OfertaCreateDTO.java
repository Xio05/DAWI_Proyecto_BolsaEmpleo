package com.cibertec.bolsa.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class OfertaCreateDTO {

    @NotBlank(message = "El título de la oferta es obligatorio")
    private String titulo;

    @NotBlank(message = "La descripción es obligatoria")
    private String descripcion;

    private BigDecimal salario;

    @NotBlank(message = "La modalidad es obligatoria")
    private String modalidad;

    @NotNull(message = "La fecha de vencimiento es obligatoria")
    @Future(message = "La fecha de vencimiento debe ser futura")
    private LocalDate fechaVencimiento;
    @NotBlank(message = "La ubicación es obligatoria")
    private String ubicacion;

    private List<HabilidadRequerida> habilidades;

    @Data
    public static class HabilidadRequerida {
        @NotNull(message = "El ID de la habilidad es obligatorio")
        private Integer idHabilidad;

        @NotNull(message = "El nivel requerido es obligatorio")
        private Integer nivel; // 1 a 5
    }
}