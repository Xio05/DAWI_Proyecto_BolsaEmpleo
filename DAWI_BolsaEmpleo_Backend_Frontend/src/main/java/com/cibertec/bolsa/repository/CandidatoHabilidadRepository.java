package com.cibertec.bolsa.repository;

import com.cibertec.bolsa.entity.CandidatoHabilidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CandidatoHabilidadRepository extends JpaRepository<CandidatoHabilidad, Integer> {

    List<CandidatoHabilidad> findByCandidato_IdCandidato(Integer idCandidato);

    // Validar duplicados antes de guardar
    boolean existsByCandidato_IdCandidatoAndHabilidad_IdHabilidad(Integer idCandidato, Integer idHabilidad);
}