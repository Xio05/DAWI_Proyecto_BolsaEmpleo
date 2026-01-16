package com.cibertec.bolsa.mapper;

import com.cibertec.bolsa.dto.CandidatoRegistroDTO;
import com.cibertec.bolsa.dto.LoginResponseDTO;
import com.cibertec.bolsa.entity.Candidato;
import com.cibertec.bolsa.entity.Usuario;
import org.springframework.stereotype.Component;

@Component
public class CandidatoMapper {


    public static Usuario toUsuarioEntity(CandidatoRegistroDTO dto) {
        Usuario usuario = new Usuario();
        usuario.setEmail(dto.getEmail());
        usuario.setPassword(dto.getPassword()); //en el Service se encripta
        usuario.setActivo(true); // Por defecto activo
        return usuario;
    }

    public static Candidato toCandidatoEntity(CandidatoRegistroDTO dto) {
        Candidato candidato = new Candidato();
        candidato.setNombre(dto.getNombre());
        candidato.setApellido(dto.getApellido());
        candidato.setTelefono(dto.getTelefono());
        candidato.setCiudad(dto.getCiudad());
        candidato.setExpectativaSalarial(dto.getExpectativaSalarial());
        return candidato;
    }
    public void actualizarLoginDto(LoginResponseDTO dto, Candidato candidato) {
        dto.setIdPerfil(candidato.getIdCandidato());
        dto.setNombre(candidato.getNombre());
        dto.setApellido(candidato.getApellido());
        dto.setTelefono(candidato.getTelefono());
        dto.setCiudad(candidato.getCiudad());
        dto.setExpectativaSalarial(candidato.getExpectativaSalarial());
        dto.setPerfilProfesional(candidato.getPerfilProfesional());
    }
}