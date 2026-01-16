package com.cibertec.bolsa.repository;

import com.cibertec.bolsa.entity.OfertaHabilidad;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OfertaHabilidadRepository extends JpaRepository<OfertaHabilidad, Integer> {
    List<OfertaHabilidad> findByOferta_IdOferta(Integer idOferta);

    void deleteByOferta_IdOferta(Integer idOferta);
}