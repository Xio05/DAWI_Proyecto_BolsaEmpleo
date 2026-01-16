package com.cibertec.bolsa.controller;

import com.cibertec.bolsa.dto.DashboardEmpresaDTO;
import com.cibertec.bolsa.dto.OfertaCreateDTO;
import com.cibertec.bolsa.dto.PostulanteResumenDTO;
import com.cibertec.bolsa.entity.Oferta;
import com.cibertec.bolsa.repository.OfertaRepository;
import com.cibertec.bolsa.service.EmpresaService;
import com.cibertec.bolsa.service.OfertaService;
import com.cibertec.bolsa.service.impl.ReporteService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/empresa")
@RequiredArgsConstructor
public class EmpresaController {

    private final OfertaService ofertaService;
    private final EmpresaService empresaService;
    private final ReporteService reporteService;
    private final OfertaRepository ofertaRepository;

    //PUBLICAR OFERTA
    @PostMapping("/{idEmpresa}/oferta")
    public ResponseEntity<?> publicarOferta(
            @PathVariable Integer idEmpresa,
            @Valid @RequestBody OfertaCreateDTO dto) {

        Oferta nuevaOferta = ofertaService.publicarOferta(idEmpresa, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaOferta);
    }

    //LISTAR OFERTAS DE LA EMPRESA
    @GetMapping("/{idEmpresa}/ofertas")
    public ResponseEntity<List<Oferta>> getOfertasPorEmpresa(@PathVariable Integer idEmpresa) {
        List<Oferta> ofertas = ofertaService.listarOfertasPorEmpresa(idEmpresa);
        return ResponseEntity.ok(ofertas);
    }
    //OBTENER DETALLE DE UNA OFERTA
    @GetMapping("/oferta/{idOferta}")
    public ResponseEntity<Oferta> getDetalleOferta(@PathVariable Integer idOferta) {
        Oferta oferta = ofertaService.obtenerOfertaPorId(idOferta);
        return ResponseEntity.ok(oferta);
    }

    @GetMapping("/oferta/{idOferta}/postulantes")
    public ResponseEntity<?> obtenerPostulantes(@PathVariable Integer idOferta) {
        var postulantes = ofertaService.obtenerPostulantesPorOferta(idOferta);
        return ResponseEntity.ok(postulantes);
    }

    @GetMapping("/{idEmpresa}/postulaciones")
    public ResponseEntity<?> obtenerTodasPostulaciones(@PathVariable Integer idEmpresa) {
        var postulaciones = ofertaService.obtenerPostulacionesPorEmpresa(idEmpresa);
        return ResponseEntity.ok(postulaciones);
    }

    @GetMapping("/test/{idEmpresa}/postulaciones")
    public ResponseEntity<?> testPostulaciones(@PathVariable Integer idEmpresa) {
        return ResponseEntity.ok(java.util.Arrays.asList(
            java.util.Map.of(
                "candidato", java.util.Map.of("nombre", "Ana García", "ciudad", "Lima"),
                "oferta", java.util.Map.of("titulo", "Desarrollador Java", "ubicacion", "Lima"),
                "matchScore", 92,
                "estado", "POSTULADO",
                "fechaPostulacion", "2024-12-18T09:15:00"
            )
        ));
    }
    @GetMapping("/{idUsuario}/dashboard")
    public ResponseEntity<DashboardEmpresaDTO> getDashboard(@PathVariable Integer idUsuario) {
        return ResponseEntity.ok(empresaService.obtenerDashboard(idUsuario));
    }

    @PostMapping("/postulacion/{id}/aceptar")
    public ResponseEntity<?> aceptarPostulante(@PathVariable Integer id) {
        try {
            ofertaService.aceptarPostulante(id);
            return ResponseEntity.ok().body("{\"message\": \"Candidato aceptado y correo enviado\"}");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }

    @GetMapping("/oferta/{id}/reporte-pdf")
    public void descargarReporte(@PathVariable Integer id, HttpServletResponse response) throws IOException {
        //Obtener datos
        Oferta oferta = ofertaRepository.findById(id).orElseThrow();
        List<PostulanteResumenDTO> postulantes = ofertaService.obtenerPostulantesPorOferta(id);

        //Configurar el navegador para descargar
        response.setContentType("application/pdf");
        String headerKey = "Content-Disposition";
        String headerValue = "attachment; filename=reporte_postulantes_" + id + ".pdf";
        response.setHeader(headerKey, headerValue);

        //Generar Pdf
        reporteService.exportarPostulantesPdf(response, oferta, postulantes);
    }


}