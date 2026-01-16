package com.cibertec.bolsa.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "CURSO")
@Data
public class Curso {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idCurso;
    
    @Column(nullable = false)
    private String nombre;
    
    @Column(nullable = false)
    private String proveedor;
    
    @Column(nullable = false)
    private Integer duracionHoras;
    
    @Column(columnDefinition = "TEXT")
    private String descripcion;
    
    @Column
    private String habilidades;
    
    @Column
    private String urlImagen;
    
    @Column
    private Double precio;
}
