package com.cibertec.bolsa.service;

import com.cibertec.bolsa.dto.DashboardCandidatoDTO;
import com.cibertec.bolsa.dto.OfertaCreateDTO;
import com.cibertec.bolsa.dto.OfertaMatchDTO;
import com.cibertec.bolsa.dto.PostulanteResumenDTO;
import com.cibertec.bolsa.entity.Oferta;

import java.util.List;

public interface OfertaService {
    Oferta publicarOferta(Integer idEmpresa, OfertaCreateDTO dto);
    List<Oferta> listarOfertasPorEmpresa(Integer idEmpresa);
    Oferta obtenerOfertaPorId(Integer idOferta);
    List<OfertaMatchDTO> obtenerOfertasConMatch(Integer idUsuario, String busqueda, String ubicacion);
    List<PostulanteResumenDTO> obtenerPostulantesPorOferta(Integer idOferta);
    List<?> obtenerPostulacionesPorEmpresa(Integer idEmpresa);
    DashboardCandidatoDTO obtenerDashboardCandidato(Integer idUsuario);
    void aceptarPostulante(Integer idPostulacion);
}