package com.cibertec.bolsa.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "HABILIDAD")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Habilidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "habilidadID")
    private Integer idHabilidad;

    @Column(name = "nombre", nullable = false, unique = true, length = 50)
    private String nombre;

    @ManyToOne
    @JoinColumn(name = "categoriaID", nullable = false)
    private CategoriaHabilidad categoria;
}