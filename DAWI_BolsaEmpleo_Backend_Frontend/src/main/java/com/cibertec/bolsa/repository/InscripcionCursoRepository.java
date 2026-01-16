package com.cibertec.bolsa.repository;

import com.cibertec.bolsa.entity.InscripcionCurso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface InscripcionCursoRepository extends JpaRepository<InscripcionCurso, Integer> {
    List<InscripcionCurso> findByCandidato_IdCandidatoOrderByFechaInscripcionDesc(Integer idCandidato);
}