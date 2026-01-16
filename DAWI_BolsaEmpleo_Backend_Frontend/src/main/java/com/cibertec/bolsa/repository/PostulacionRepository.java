package com.cibertec.bolsa.repository;

import com.cibertec.bolsa.entity.Postulacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PostulacionRepository extends JpaRepository<Postulacion, Integer> {
    // Ver postulantes de una oferta específica (empresa)
    List<Postulacion> findByOferta_IdOfertaOrderByMatchScoreDesc(Integer idOferta);

    // Ver mis postulaciones (Candidato)
    List<Postulacion> findByCandidato_IdCandidatoOrderByFechaPostulacionDesc(Integer idCandidato);

    // Validar si ya se postulo (candidato)
    boolean existsByOferta_IdOfertaAndCandidato_IdCandidato(Integer idOferta, Integer idCandidato);


    // contar todas las postulaciones de las ofertas (empresa)
    long countByOferta_Empresa_IdEmpresa(Integer idEmpresa);

    // contar postulantes con match 100% (empresa)
    long countByOferta_Empresa_IdEmpresaAndMatchScore(Integer idEmpresa, Integer matchScore);

    //gráfico de torta, contar por estado
    @Query("SELECT p.estado, COUNT(p) FROM Postulacion p WHERE p.oferta.empresa.idEmpresa = :id " +
            "GROUP BY p.estado")
    List<Object[]> countPostulacionesByEstado(@Param("id") Integer idEmpresa);

    //gráfico de líneas
    @Query("SELECT CAST(p.fechaPostulacion AS date), COUNT(p) FROM Postulacion p " +
            "WHERE p.oferta.empresa.idEmpresa = :id " +
            "GROUP BY CAST(p.fechaPostulacion AS date) ORDER BY CAST(p.fechaPostulacion AS date) ASC")
    List<Object[]> countPostulacionesPorFecha(@Param("id") Integer idEmpresa);

    // contar postulantes por oferta específica
    long countByOferta_IdOferta(Integer idOferta);

}