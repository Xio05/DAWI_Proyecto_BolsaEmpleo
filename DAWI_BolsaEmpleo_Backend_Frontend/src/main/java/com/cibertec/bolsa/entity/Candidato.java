package com.cibertec.bolsa.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "CANDIDATO")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Candidato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "candidatoID")
    private Integer idCandidato;

    @OneToOne
    @JoinColumn(name = "usuarioID", nullable = false, unique = true) // FK exacta
    private Usuario usuario;

    @Column(nullable = false, length = 50)
    private String nombre;

    @Column(nullable = false, length = 50)
    private String apellido;

    @Column(length = 20)
    private String telefono;

    @Column(length = 50)
    private String ciudad;

    @Column(name = "perfilProfesional", columnDefinition = "TEXT")
    private String perfilProfesional;

    @Column(name = "expSalarial")
    private BigDecimal expectativaSalarial;

    @OneToMany(mappedBy = "candidato", fetch = FetchType.EAGER)
    private List<CandidatoHabilidad> habilidades;
}