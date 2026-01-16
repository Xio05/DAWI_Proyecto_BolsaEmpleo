package com.cibertec.bolsa.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CandidatoUpdateDTO {
    private String telefono;
    private String ciudad;
    private BigDecimal expectativaSalarial;
    private String perfilProfesional;
}
