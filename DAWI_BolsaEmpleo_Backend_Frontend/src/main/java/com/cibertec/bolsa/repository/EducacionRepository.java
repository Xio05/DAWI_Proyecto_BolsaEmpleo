package com.cibertec.bolsa.repository;

import com.cibertec.bolsa.entity.Educacion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EducacionRepository extends JpaRepository<Educacion, Integer> {
    List<Educacion> findByCandidato_IdCandidatoOrderByFechaInicioDesc(Integer idCandidato);
}