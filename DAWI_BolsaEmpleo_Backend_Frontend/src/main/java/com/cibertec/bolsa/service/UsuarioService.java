package com.cibertec.bolsa.service;

import com.cibertec.bolsa.dto.CandidatoRegistroDTO;
import com.cibertec.bolsa.entity.Usuario;
import com.cibertec.bolsa.dto.LoginRequestDTO;
import com.cibertec.bolsa.dto.LoginResponseDTO;
import com.cibertec.bolsa.dto.EmpresaRegistroDTO;

public interface UsuarioService {

    Usuario registrarCandidato(CandidatoRegistroDTO dto);
    LoginResponseDTO validarLogin(LoginRequestDTO dto);
    Usuario registrarEmpresa(EmpresaRegistroDTO dto);
    Usuario buscarPorEmail(String email);
}