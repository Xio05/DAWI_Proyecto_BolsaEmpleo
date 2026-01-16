package com.cibertec.bolsa.service.impl;

import com.cibertec.bolsa.dto.DashboardCandidatoDTO;
import com.cibertec.bolsa.dto.OfertaCreateDTO;
import com.cibertec.bolsa.dto.OfertaMatchDTO;
import com.cibertec.bolsa.dto.PostulanteResumenDTO;
import com.cibertec.bolsa.entity.*;
import com.cibertec.bolsa.mapper.OfertaMapper;
import com.cibertec.bolsa.repository.*;
import com.cibertec.bolsa.service.OfertaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OfertaServiceImpl implements OfertaService {

    private final OfertaRepository ofertaRepository;
    private final EmpresaRepository empresaRepository;
    private final OfertaHabilidadRepository ofertaHabilidadRepository;
    private final HabilidadRepository habilidadRepository;
    private final OfertaMapper ofertaMapper;
    private final CandidatoRepository candidatoRepository;
    private final PostulacionRepository postulacionRepository;
    private final EducacionRepository educacionRepository;
    private final ExperienciaRepository experienciaRepository;
    private final CursoRepository cursoRepository;
    private final EmailService emailService;
    @Override
    @Transactional
    public Oferta publicarOferta(Integer idEmpresa, OfertaCreateDTO dto) {

        //Buscar la empresa
        Empresa empresa = empresaRepository.findById(idEmpresa)
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada"));

        // Mapper
        Oferta oferta = ofertaMapper.crearDtoAEntidad(dto, empresa);

        //Procesar las Habilidades
        if (dto.getHabilidades() != null) {

            for (OfertaCreateDTO.HabilidadRequerida skillDto : dto.getHabilidades()) {

                // Busca la habilidad en la BD
                Habilidad habilidadDb = habilidadRepository.findById(skillDto.getIdHabilidad())
                        .orElseThrow(() -> new RuntimeException("Habilidad no encontrada ID: " + skillDto.getIdHabilidad()));

                //relación
                OfertaHabilidad relacion = new OfertaHabilidad();
                relacion.setHabilidad(habilidadDb);
                relacion.setNivelRequerido(skillDto.getNivel());
                relacion.setOferta(oferta);
                oferta.getHabilidades().add(relacion);
            }
        }

        return ofertaRepository.save(oferta);
    }


    @Override
    @Transactional(readOnly = true)
    public List<Oferta> listarOfertasPorEmpresa(Integer idEmpresa) {
        return ofertaRepository.findByEmpresa_IdEmpresaOrderByFechaPublicacionDesc(idEmpresa);
    }
    @Override
    public Oferta obtenerOfertaPorId(Integer idOferta) {
        return ofertaRepository.findById(idOferta)
                .orElseThrow(() -> new RuntimeException("Oferta no encontrada"));
    }

    @Override
    public List<OfertaMatchDTO> obtenerOfertasConMatch(Integer idUsuario, String busqueda, String ubicacion) {

        //Obtener Candidato y sus Skills
        Candidato candidato = candidatoRepository.findByUsuario_IdUsuario(idUsuario)
                .orElseThrow(() -> new RuntimeException("Perfil de candidato no encontrado."));

        List<CandidatoHabilidad> skillsCandidato = candidato.getHabilidades();

        //Buscar Ofertas Activas, Aplicando filtros si existen
        String textoFiltro = (busqueda != null && !busqueda.isEmpty()) ? busqueda : null;
        String ubicacionFiltro = (ubicacion != null && !ubicacion.isEmpty()) ? ubicacion : null;

        List<Oferta> ofertas = ofertaRepository.buscarOfertasActivas(textoFiltro, ubicacionFiltro);

        //Procesar Match
        List<OfertaMatchDTO> resultados = new ArrayList<>();

        for (Oferta oferta : ofertas) {

            int porcentaje = calcularMatch(oferta.getHabilidades(), skillsCandidato);

            //Mapear
            OfertaMatchDTO dto = ofertaMapper.ofertaToMatchDTO(oferta, porcentaje);
            resultados.add(dto);
        }

        //Ordenar segun match
        resultados.sort((a, b) -> b.getMatchPorcentaje().compareTo(a.getMatchPorcentaje()));

        return resultados;
    }

    //ALGORITMO DE MATCH
    private int calcularMatch(List<OfertaHabilidad> requeridas, List<CandidatoHabilidad> delCandidato) {
        // Si la oferta no pide nada el match es 0
        if (requeridas == null || requeridas.isEmpty()) {
            return 0;
        }

        double puntos = 0;
        double totalRequeridos = requeridas.size();// Total de habilidades a evaluar

        // Va una por una revisando qué habilidades pide la oferta
        for (OfertaHabilidad req : requeridas) {
            CandidatoHabilidad skillEncontrada = null;

            // Busca si el candidato tiene esa habilidad específica
            if (delCandidato != null) {
                for (CandidatoHabilidad candSkill : delCandidato) {
                    if (candSkill.getHabilidad().getIdHabilidad().equals(req.getHabilidad().getIdHabilidad())) {
                        skillEncontrada = candSkill;
                        break;// encuentra, deja de buscar
                    }
                }
            }
            // COMPARACIÓN DE NIVELES de la hab. encontrada
            if (skillEncontrada != null) {
                double nivelCand = skillEncontrada.getNivel();  // Nivel que tiene el candidato
                double nivelReq = req.getNivelRequerido();      // Nivel que pide la empresa

                //Si el candidato cumple o supera el nivel le da 1 punto completo
                if (nivelCand >= nivelReq) {
                    puntos += 1.0;

                    //Sino, si el candidato sabe pero menos de lo pedido le da un puntaje parcial
                    // si Tiene nivel 2 y piden 4 = Suma 0.5 puntos
                } else {
                    puntos += (nivelCand / nivelReq);
                }
            }
            // Si no se encontro nada suma 0 puntos
        }
        // Convertir los puntos acumulados a porcentaje
        return (int) Math.round((puntos / totalRequeridos) * 100);
    }


    @Override
    public List<PostulanteResumenDTO> obtenerPostulantesPorOferta(Integer idOferta) {
        List<Postulacion> postulaciones = postulacionRepository.findByOferta_IdOfertaOrderByMatchScoreDesc(idOferta);

        return postulaciones.stream().map(p -> {
            PostulanteResumenDTO dto = new PostulanteResumenDTO();
            dto.setIdPostulacion(p.getIdPostulacion());
            dto.setNombre(p.getCandidato().getNombre() + " " + p.getCandidato().getApellido());
            dto.setCiudad(p.getCandidato().getCiudad());
            dto.setEmail(p.getCandidato().getUsuario().getEmail());
            dto.setMatchScore(p.getMatchScore());
            dto.setEstado(p.getEstado());
            dto.setFechaPostulacion(p.getFechaPostulacion());
            return dto;
        }).collect(Collectors.toList());
    }
    @Override
    public List<?> obtenerPostulacionesPorEmpresa(Integer idUsuario) {
        try {
            var empresa = empresaRepository.findByUsuario_IdUsuario(idUsuario)
                    .orElseThrow(() -> new RuntimeException("Empresa no encontrada para usuario: " + idUsuario));
            
            List<Oferta> ofertas = ofertaRepository.findByEmpresa_IdEmpresaOrderByFechaPublicacionDesc(empresa.getIdEmpresa());
            System.out.println("Ofertas encontradas para empresa " + empresa.getIdEmpresa() + ": " + ofertas.size());
            
            List<com.cibertec.bolsa.entity.Postulacion> todasPostulaciones = new ArrayList<>();
            
            for (Oferta oferta : ofertas) {
                List<com.cibertec.bolsa.entity.Postulacion> postulaciones = 
                    postulacionRepository.findByOferta_IdOfertaOrderByMatchScoreDesc(oferta.getIdOferta());
                System.out.println("Postulaciones para oferta " + oferta.getIdOferta() + ": " + postulaciones.size());
                todasPostulaciones.addAll(postulaciones);
            }
            
            System.out.println("Total postulaciones: " + todasPostulaciones.size());
            return todasPostulaciones;
        } catch (Exception e) {
            System.err.println("Error obteniendo postulaciones: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @Override
    public DashboardCandidatoDTO obtenerDashboardCandidato(Integer idUsuario) {
        DashboardCandidatoDTO dashboard = new DashboardCandidatoDTO();

        //obtener candidato
        Candidato candidato = candidatoRepository.findByUsuario_IdUsuario(idUsuario)
                .orElseThrow(() -> new RuntimeException("perfil no encontrado"));

        //contar postulaciones
        long postas = postulacionRepository.findByCandidato_IdCandidatoOrderByFechaPostulacionDesc(candidato.getIdCandidato()).size();
        dashboard.setPostulacionesActivas(postas);

        //obtener todas las ofertas con match
        List<OfertaMatchDTO> todasLasOfertas = obtenerOfertasConMatch(idUsuario, null, null);
        List<Curso> cursos = cursoRepository.findAll().stream()
                .limit(3)
                .toList();
        dashboard.setTopCursos(cursos);

        //compatibles los que tienen más de 60%
        long compatibles = todasLasOfertas.stream().filter(o -> o.getMatchPorcentaje() >= 60).count();
        dashboard.setTotalOfertasCompatibles(compatibles);

        dashboard.setTopOfertas(todasLasOfertas.stream().limit(3).toList());
        dashboard.setPorcentajePerfil(calcularProgresoPerfil(candidato));
        return dashboard;
    }

    private int calcularProgresoPerfil(Candidato c) {
        int puntos = 0;

        // campos básicos
        if (c.getTelefono() != null && !c.getTelefono().isEmpty()) puntos += 15;
        if (c.getCiudad() != null && !c.getCiudad().isEmpty()) puntos += 15;
        if (c.getPerfilProfesional() != null && !c.getPerfilProfesional().isEmpty()) puntos += 20;
        if (c.getExpectativaSalarial() != null) puntos += 10;
        if (c.getHabilidades() != null && !c.getHabilidades().isEmpty()) puntos += 20;

        var listaEdu = educacionRepository.findByCandidato_IdCandidatoOrderByFechaInicioDesc(c.getIdCandidato());
        if (!listaEdu.isEmpty()) puntos += 10;

        var listaExp = experienciaRepository.findByCandidato_IdCandidatoOrderByFechaInicioDesc(c.getIdCandidato());
        if (!listaExp.isEmpty()) puntos += 10;

        return Math.min(puntos, 100); // que no pase de 100
    }

    @Transactional
    public void aceptarPostulante(Integer idPostulacion) {
        Postulacion p = postulacionRepository.findById(idPostulacion).orElseThrow();

        p.setEstado("ACEPTADO");
        postulacionRepository.save(p);

        //CORREO
        emailService.enviarCorreoAceptacion(
                p.getCandidato().getUsuario().getEmail(), // destinatario
                p.getCandidato().getNombre(),
                p.getOferta().getEmpresa().getNomLegal(),
                p.getOferta().getTitulo()
        );
    }


}