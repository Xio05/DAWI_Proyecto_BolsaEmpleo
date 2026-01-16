package com.cibertec.bolsa.repository;

import com.cibertec.bolsa.entity.Oferta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OfertaRepository extends JpaRepository<Oferta, Integer> {
    // Para que la empresa vea SUS ofertas
    List<Oferta> findByEmpresa_IdEmpresaOrderByFechaPublicacionDesc(Integer idEmpresa);

    // Para que el candidato vea ofertas ACTIVAS
    @Query("SELECT o FROM Oferta o WHERE o.estado = 'ACTIVA' " +
            "AND (:ubicacion IS NULL OR o.ubicacion = :ubicacion) " +
            "AND (:texto IS NULL OR o.titulo LIKE %:texto% OR o.descripcion LIKE %:texto%)")
    List<Oferta> buscarOfertasActivas(@Param("texto") String texto,
                                      @Param("ubicacion") String ubicacion);
}