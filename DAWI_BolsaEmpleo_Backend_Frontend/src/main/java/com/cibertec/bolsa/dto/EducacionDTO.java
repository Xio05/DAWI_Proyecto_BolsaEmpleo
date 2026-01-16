package com.cibertec.bolsa.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Data;
import java.time.LocalDate;

@Data
public class EducacionDTO {

    @NotBlank(message = "La institución es obligatoria")
    private String institucion;

    @NotBlank(message = "La carrera/curso es obligatorio")
    private String carrera;

    @NotBlank(message = "El tipo de estudio es obligatorio")
    private String tipoEstudio;

    @NotNull(message = "La fecha de inicio es obligatoria")
    @PastOrPresent(message = "La fecha de inicio no puede ser futura")
    private LocalDate fechaInicio;

    private LocalDate fechaFin;

    @NotBlank(message = "El estado es obligatorio")
    private String estado;
}