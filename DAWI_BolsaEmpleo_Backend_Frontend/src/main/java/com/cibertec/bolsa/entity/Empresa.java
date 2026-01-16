package com.cibertec.bolsa.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "EMPRESA")
@Data
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "empresaID")
    private Integer idEmpresa;

    @OneToOne
    @JoinColumn(name = "usuarioID", nullable = false, unique = true)
    private Usuario usuario;

    @Column(nullable = false, length = 100)
    private String nomLegal;

    @Column(nullable = false, unique = true, length = 11)
    private String ruc;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(length = 50)
    private String sector;

    @Column(length = 100)
    private String direccion;

    @Column(length = 100)
    private String paginaWeb;
}