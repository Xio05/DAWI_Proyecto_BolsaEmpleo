package com.cibertec.bolsa.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "oferta_habilidad")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OfertaHabilidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "oferta_id", nullable = false)
    @JsonIgnore
    private Oferta oferta;

    @ManyToOne
    @JoinColumn(name = "habilidadID", nullable = false)
    private Habilidad habilidad;

    @Column(nullable = false)
    private Integer nivelRequerido; // 1 al 5
}