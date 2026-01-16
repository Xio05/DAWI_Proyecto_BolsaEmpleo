package com.cibertec.bolsa.repository;

import com.cibertec.bolsa.entity.Experiencia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExperienciaRepository extends JpaRepository<Experiencia, Integer> {
    List<Experiencia> findByCandidato_IdCandidatoOrderByFechaInicioDesc(Integer idCandidato);
}