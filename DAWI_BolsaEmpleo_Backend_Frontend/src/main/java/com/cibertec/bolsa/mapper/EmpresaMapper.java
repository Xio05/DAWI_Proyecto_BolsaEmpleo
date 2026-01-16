package com.cibertec.bolsa.mapper;

import com.cibertec.bolsa.dto.EmpresaRegistroDTO;
import com.cibertec.bolsa.dto.LoginResponseDTO;
import com.cibertec.bolsa.entity.Empresa;
import com.cibertec.bolsa.entity.Usuario;
import org.springframework.stereotype.Component;

@Component
public class EmpresaMapper {

    public Empresa registrarDtoAEntidad(EmpresaRegistroDTO dto, Usuario usuario) {
        Empresa empresa = new Empresa();
        empresa.setUsuario(usuario);
        empresa.setNomLegal(dto.getNomLegal());
        empresa.setRuc(dto.getRuc());
        empresa.setSector(dto.getSector());
        empresa.setDireccion(dto.getDireccion());
        empresa.setPaginaWeb(dto.getPaginaWeb());
        empresa.setDescripcion(dto.getDescripcion());
        return empresa;
    }

    public void actualizarLoginDto(LoginResponseDTO dto, Empresa empresa) {
        dto.setIdPerfil(empresa.getIdEmpresa());
        dto.setNombre(empresa.getNomLegal());
        dto.setSector(empresa.getSector());
    }

}