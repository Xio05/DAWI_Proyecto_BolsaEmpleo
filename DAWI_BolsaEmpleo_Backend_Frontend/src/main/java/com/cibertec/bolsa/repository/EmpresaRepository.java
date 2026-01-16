package com.cibertec.bolsa.repository;

import com.cibertec.bolsa.entity.Empresa;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EmpresaRepository extends JpaRepository<Empresa, Integer> {

    Optional<Empresa> findByUsuario_IdUsuario(Integer idUsuario);

    // Para validar que no se registren dos veces con el mismo RUC
    boolean existsByRuc(String ruc);
}