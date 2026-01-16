package com.cibertec.bolsa.mapper;

import com.cibertec.bolsa.dto.OfertaCreateDTO;
import com.cibertec.bolsa.dto.OfertaMatchDTO;
import com.cibertec.bolsa.entity.Empresa;
import com.cibertec.bolsa.entity.Oferta;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class OfertaMapper {

    public Oferta crearDtoAEntidad(OfertaCreateDTO dto, Empresa empresa) {
        Oferta oferta = new Oferta();
        oferta.setEmpresa(empresa);
        oferta.setTitulo(dto.getTitulo());
        oferta.setDescripcion(dto.getDescripcion());
        oferta.setSalario(dto.getSalario());
        oferta.setModalidad(dto.getModalidad());
        oferta.setFechaVencimiento(dto.getFechaVencimiento());
        oferta.setUbicacion(dto.getUbicacion());
        oferta.setEstado("ACTIVA"); // Por defecto
        return oferta;
    }

    public OfertaMatchDTO ofertaToMatchDTO(Oferta oferta, Integer porcentajeMatch) {
        OfertaMatchDTO dto = new OfertaMatchDTO();

        dto.setIdOferta(oferta.getIdOferta());
        dto.setTitulo(oferta.getTitulo());
        dto.setUbicacion(oferta.getUbicacion());
        dto.setModalidad(oferta.getModalidad());
        dto.setSalario(oferta.getSalario());
        dto.setFechaPublicacion(LocalDate.from(oferta.getFechaPublicacion()));

        if (oferta.getEmpresa() != null) {
            dto.setEmpresaNombre(oferta.getEmpresa().getNomLegal());
        }

        dto.setMatchPorcentaje(porcentajeMatch);

        return dto;
    }

}