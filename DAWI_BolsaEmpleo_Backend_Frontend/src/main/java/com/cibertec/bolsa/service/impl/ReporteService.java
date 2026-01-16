package com.cibertec.bolsa.service.impl;

import com.cibertec.bolsa.dto.PostulanteResumenDTO;
import com.cibertec.bolsa.entity.Oferta;
import com.cibertec.bolsa.entity.*;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import org.springframework.stereotype.Service;

import com.lowagie.text.pdf.draw.LineSeparator;
import java.awt.Color;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.stream.Stream;

@Service
public class ReporteService {

    public void exportarPostulantesPdf(HttpServletResponse response, Oferta oferta, List<PostulanteResumenDTO> postulantes) throws IOException {
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();

        //Título
        Font fontTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
        Paragraph titulo = new Paragraph("Reporte de Postulantes", fontTitulo);
        titulo.setAlignment(Paragraph.ALIGN_CENTER);
        document.add(titulo);

        //Datos de la oferta
        Font fontSub = FontFactory.getFont(FontFactory.HELVETICA, 12);
        document.add(new Paragraph("Oferta: " + oferta.getTitulo(), fontSub));
        document.add(new Paragraph("Empresa: " + oferta.getEmpresa().getNomLegal(), fontSub));
        document.add(new Paragraph("Fecha de Emisión: " + java.time.LocalDate.now(), fontSub));
        document.add(new Paragraph("Total Postulantes: " + postulantes.size(), fontSub));
        document.add(new Paragraph(" "));

        //Tabla
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.setWidths(new float[] {30f, 25f, 15f, 15f, 15f});

        //Cabeceras
        Stream.of("Candidato", "Email", "Match", "Ciudad", "Estado").forEach(headerTitle -> {
            PdfPCell header = new PdfPCell();
            header.setBackgroundColor(java.awt.Color.LIGHT_GRAY);
            header.setBorderWidth(1);
            header.setPhrase(new Phrase(headerTitle, FontFactory.getFont(FontFactory.HELVETICA_BOLD)));
            table.addCell(header);
        });

        //datos
        for (PostulanteResumenDTO p : postulantes) {
            table.addCell(p.getNombre());
            table.addCell(p.getEmail());
            table.addCell(p.getMatchScore() + "%");
            table.addCell(p.getCiudad());
            table.addCell(p.getEstado());
        }

        document.add(table);
        document.close();
    }




    public void exportarCvCandidatoPDF(HttpServletResponse response,
                                       Candidato candidato,
                                       List<Experiencia> experiencias,
                                       List<Educacion> educaciones,
                                       List<CandidatoHabilidad> habilidades) throws IOException {

        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();

        Font fontNombre = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, Color.DARK_GRAY);
        Font fontTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, new Color(50, 50, 150)); // Azulito
        Font fontCuerpo = FontFactory.getFont(FontFactory.HELVETICA, 11, Color.BLACK);
        Font fontNegrita = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.BLACK);
        Font fontSmall = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.GRAY);

        //ENCABEZADO
        Paragraph nombre = new Paragraph(candidato.getNombre() + " " + candidato.getApellido(), fontNombre);
        nombre.setAlignment(Paragraph.ALIGN_CENTER);
        document.add(nombre);

        Paragraph perfil = new Paragraph(candidato.getPerfilProfesional(), fontSmall);
        perfil.setAlignment(Paragraph.ALIGN_CENTER);
        perfil.setSpacingAfter(10);
        document.add(perfil);

        Paragraph contacto = new Paragraph(
                "Email: " + candidato.getUsuario().getEmail() + " | Tel: " + candidato.getTelefono() + " | Ciudad: " + candidato.getCiudad(),
                fontSmall
        );
        contacto.setAlignment(Paragraph.ALIGN_CENTER);
        contacto.setSpacingAfter(20);
        document.add(contacto);

        document.add(new LineSeparator());

        //EXPERIENCIA
        document.add(new Paragraph("\nEXPERIENCIA LABORAL", fontTitulo));
        if (experiencias.isEmpty()) {
            document.add(new Paragraph("No registrada.", fontSmall));
        } else {
            for (Experiencia exp : experiencias) {
                Paragraph puesto = new Paragraph(exp.getPuesto() + " - " + exp.getEmpresa(), fontNegrita);
                puesto.setSpacingBefore(10);
                document.add(puesto);

                String fechas = exp.getFechaInicio() + " a " + (exp.getTrabajoActual() ? "Actualidad" : exp.getFechaFin());
                document.add(new Paragraph(fechas, fontSmall));

                if (exp.getDescripcion() != null) {
                    document.add(new Paragraph(exp.getDescripcion(), fontCuerpo));
                }
            }
        }

        //EDUCACIÓN
        document.add(new Paragraph("\nEDUCACIÓN", fontTitulo));
        if (educaciones.isEmpty()) {
            document.add(new Paragraph("No registrada.", fontSmall));
        } else {
            for (Educacion edu : educaciones) {
                Paragraph carrera = new Paragraph(edu.getCarrera() + " - " + edu.getTipoEstudio(), fontNegrita);
                carrera.setSpacingBefore(10);
                document.add(carrera);

                document.add(new Paragraph(edu.getInstitucion(), fontCuerpo));
                document.add(new Paragraph("Terminado: " + edu.getFechaFin() + " (" + edu.getEstado() + ")", fontSmall));
            }
        }

        //HABILIDADES
        document.add(new Paragraph("\nHABILIDADES", fontTitulo));
        if (habilidades.isEmpty()) {
            document.add(new Paragraph("No registradas.", fontSmall));
        } else {
            com.lowagie.text.List list = new com.lowagie.text.List(com.lowagie.text.List.UNORDERED);
            list.setListSymbol("\u2022 ");
            for (CandidatoHabilidad hab : habilidades) {
                list.add(new ListItem(hab.getHabilidad().getNombre() + " (" + hab.getNivel() + ")", fontCuerpo));
            }
            document.add(list);
        }

        document.close();
    }





}