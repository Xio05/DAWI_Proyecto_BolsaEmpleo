package com.cibertec.bolsa.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "OFERTA")
@Data
public class Oferta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ofertaID")
    private Integer idOferta;

    @ManyToOne
    @JoinColumn(name = "empresaID", nullable = false)
    private Empresa empresa;

    @Column(nullable = false, length = 100)
    private String titulo;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String descripcion;

    @Column(precision = 10, scale = 2)
    private BigDecimal salario;

    @Column(length = 50)
    private String modalidad;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime fechaPublicacion;

    private LocalDate fechaVencimiento;

    @Column(nullable = false)
    private String ubicacion;

    @Column(nullable = false, length = 20)
    private String estado;

    @OneToMany(mappedBy = "oferta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OfertaHabilidad> habilidades = new ArrayList<>();
}