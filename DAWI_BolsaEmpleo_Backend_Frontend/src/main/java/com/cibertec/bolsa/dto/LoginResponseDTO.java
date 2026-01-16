package com.cibertec.bolsa.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponseDTO {
    private Integer idUsuario;
    private String email;
    private String token; // Simulado
    private String rol;
    private Integer idPerfil; // idCandidato o idEmpresa
    private String nombre;
    private String apellido;

    private String ciudad;
    private BigDecimal expectativaSalarial;
    private String telefono;
    private String perfilProfesional;
    private String sector;
}