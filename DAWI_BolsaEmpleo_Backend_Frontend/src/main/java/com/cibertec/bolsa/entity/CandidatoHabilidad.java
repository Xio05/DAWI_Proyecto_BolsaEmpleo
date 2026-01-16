package com.cibertec.bolsa.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "CANDIDATO_HABILIDAD")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CandidatoHabilidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne
    @JsonIgnore
    @JoinColumn(name = "candidatoID", nullable = false)
    private Candidato candidato;

    @ManyToOne
    @JoinColumn(name = "habilidadID", nullable = false)
    private Habilidad habilidad;

    @Column(name = "nivel", nullable = false)
    private Integer nivel;
}