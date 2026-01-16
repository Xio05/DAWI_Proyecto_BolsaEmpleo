package com.cibertec.bolsa.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Table(name = "EXPERIENCIA")
@Data
public class Experiencia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "experienciaID")
    private Integer idExperiencia;

    @ManyToOne
    @JoinColumn(name = "candidatoID", nullable = false)
    private Candidato candidato;

    @Column(nullable = false, length = 100)
    private String empresa;

    @Column(nullable = false, length = 100)
    private String puesto;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private Boolean trabajoActual;
}