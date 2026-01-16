package com.cibertec.bolsa.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RegistroHabilidadDTO {


    @NotNull(message = "El ID de la habilidad es obligatorio")
    private Integer idHabilidad;

    @NotNull(message = "El nivel es obligatorio")
    @Min(value = 1, message = "El nivel mínimo es 1")
    @Max(value = 5, message = "El nivel máximo es 5")
    private Integer nivel;
}
