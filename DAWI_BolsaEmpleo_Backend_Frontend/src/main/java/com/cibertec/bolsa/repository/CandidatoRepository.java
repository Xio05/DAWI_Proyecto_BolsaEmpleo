package com.cibertec.bolsa.repository;

import com.cibertec.bolsa.entity.Candidato;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CandidatoRepository extends JpaRepository<Candidato, Integer> {

    Optional<Candidato> findByUsuario_IdUsuario(Integer idUsuario);
    Optional<Candidato> findByUsuario_Email(String email);
}