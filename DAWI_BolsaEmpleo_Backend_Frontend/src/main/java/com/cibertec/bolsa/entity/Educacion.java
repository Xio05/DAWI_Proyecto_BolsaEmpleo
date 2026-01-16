package com.cibertec.bolsa.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Table(name = "EDUCACION")
@Data
public class Educacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "educacionID")
    private Integer idEducacion;

    @ManyToOne
    @JoinColumn(name = "candidatoID", nullable = false)
    private Candidato candidato;

    @Column(nullable = false, length = 100)
    private String institucion;

    @Column(nullable = false, length = 100)
    private String carrera;

    @Column(nullable = false, length = 50)
    private String tipoEstudio;

    private LocalDate fechaInicio;
    private LocalDate fechaFin;

    @Column(length = 50)
    private String estado;
}