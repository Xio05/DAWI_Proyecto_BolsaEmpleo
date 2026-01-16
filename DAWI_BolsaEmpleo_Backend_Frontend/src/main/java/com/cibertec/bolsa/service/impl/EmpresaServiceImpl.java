package com.cibertec.bolsa.service.impl;

import com.cibertec.bolsa.dto.DashboardEmpresaDTO;
import com.cibertec.bolsa.dto.OfertaDTO;
import com.cibertec.bolsa.entity.Empresa;
import com.cibertec.bolsa.entity.Oferta;
import com.cibertec.bolsa.repository.EmpresaRepository;
import com.cibertec.bolsa.repository.OfertaRepository;
import com.cibertec.bolsa.repository.PostulacionRepository;
import com.cibertec.bolsa.service.EmpresaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmpresaServiceImpl implements EmpresaService {

    private final EmpresaRepository empresaRepository;
    private final OfertaRepository ofertaRepository;
    private final PostulacionRepository postulacionRepository;

    @Override
    public DashboardEmpresaDTO obtenerDashboard(Integer idUsuario) {
        //empresa vinculada al usuario
        Empresa empresa = empresaRepository.findByUsuario_IdUsuario(idUsuario)
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada"));
        Integer idEmpresa = empresa.getIdEmpresa();

        DashboardEmpresaDTO dto = new DashboardEmpresaDTO();

        //Contadores
        dto.setTotalPostulantes(postulacionRepository.countByOferta_Empresa_IdEmpresa(idEmpresa));
        dto.setCandidatosTop(postulacionRepository.countByOferta_Empresa_IdEmpresaAndMatchScore(idEmpresa, 100));

        List<Oferta> todasLasOfertas = ofertaRepository.findByEmpresa_IdEmpresaOrderByFechaPublicacionDesc(idEmpresa);
        dto.setOfertasActivas(todasLasOfertas.stream().filter(o -> o.getEstado().equals("ACTIVA")).count());

        //Pie Chart
        Map<String, Long> estadosMap = postulacionRepository.countPostulacionesByEstado(idEmpresa)
                .stream().collect(Collectors.toMap(obj -> (String) obj[0], obj -> (Long) obj[1]));
        dto.setPostulacionesPorEstado(estadosMap);

        //Line Chart
        Map<String, Long> fechasMap = postulacionRepository.countPostulacionesPorFecha(idEmpresa)
                .stream().collect(Collectors.toMap(obj -> obj[0].toString(), obj -> (Long) obj[1]));
        dto.setPostulacionesPorFecha(fechasMap);

        //Pie chart habilidades
        Map<String, Long> skillsMap = new HashMap<>();
        todasLasOfertas.forEach(o -> {
            o.getHabilidades().forEach(h -> {
                String nombreSkill = h.getHabilidad().getNombre();
                skillsMap.put(nombreSkill, skillsMap.getOrDefault(nombreSkill, 0L) + 1);
            });
        });
        dto.setHabilidadesMasPedidas(skillsMap);

        //Últimas 3 ofertas con contadores
        List<OfertaDTO> ultimas = todasLasOfertas.stream().limit(3).map(o -> {
            OfertaDTO odto = new OfertaDTO();
            odto.setIdOferta(o.getIdOferta());
            odto.setTitulo(o.getTitulo());
            odto.setEstado(o.getEstado());
            odto.setCantidadPostulantes(postulacionRepository.countByOferta_IdOferta(o.getIdOferta()));
            odto.setDescripcion(o.getDescripcion());
            odto.setFechaVencimiento(o.getFechaVencimiento() != null ? o.getFechaVencimiento().toString() : "Sin fecha");
            return odto;
        }).collect(Collectors.toList());

        dto.setUltimasOfertas(ultimas);

        return dto;
    }
}
