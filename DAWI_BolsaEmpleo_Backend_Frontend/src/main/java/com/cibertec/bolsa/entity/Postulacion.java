package com.cibertec.bolsa.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "POSTULACION")
@Data
public class Postulacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "postulacionID")
    private Integer idPostulacion;

    @ManyToOne
    @JoinColumn(name = "ofertaID", nullable = false)
    private Oferta oferta;

    @ManyToOne
    @JoinColumn(name = "candidatoID", nullable = false)
    private Candidato candidato;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime fechaPostulacion;

    @Column(nullable = false, length = 20)
    private String estado;

    @Column(name = "match_score")
    private Integer matchScore;
}