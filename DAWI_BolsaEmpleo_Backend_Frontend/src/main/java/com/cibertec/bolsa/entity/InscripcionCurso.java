package com.cibertec.bolsa.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "INSCRIPCION_CURSO")
@Data
public class InscripcionCurso {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idInscripcion;
    
    @ManyToOne
    @JoinColumn(name = "idCandidato")
    private Candidato candidato;
    
    @ManyToOne
    @JoinColumn(name = "idCurso")
    private Curso curso;
    
    @Column
    private LocalDateTime fechaInscripcion;
    
    @Column
    private String estado;
    
    @Column
    private Double montoPagado;
}