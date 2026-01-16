package com.cibertec.bolsa.controller;

import com.cibertec.bolsa.entity.Candidato;
import com.cibertec.bolsa.entity.Postulacion;
import com.cibertec.bolsa.entity.Usuario;
import com.cibertec.bolsa.repository.*;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@RequiredArgsConstructor
public class WebController {

    private final HabilidadRepository habilidadRepository;
    private final CursoRepository cursoRepository;
    private final PostulacionRepository postulacionRepository;
    private final EducacionRepository educacionRepository;
    private final ExperienciaRepository experienciaRepository;
    private final CandidatoHabilidadRepository candidatoHabilidadRepository;
    private final CandidatoRepository candidatoRepository;
    //Página de Inicio
    @GetMapping("/")
    public String index() {
        return "index";
    }

    //Login para Candidato
    @GetMapping("/auth/login-candidato")
    public String loginCandidato() {
        return "auth/login-candidato";
    }

    //Registro para Candidato
    @GetMapping("/auth/registro-candidato")
    public String registroCandidato() {
        return "auth/registro-candidato";
    }
    @GetMapping("/candidato/dashboard")
    public String dashboardCandidato(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) return "redirect:/auth/login-candidato";

        model.addAttribute("usuarioSesion", usuario);
        return "candidato/dashboard";
    }
    @GetMapping("/candidato/perfil")
    public String perfilCandidato(Model model, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/auth/login-candidato";
        }
        Candidato candidato = candidatoRepository.findByUsuario_IdUsuario(usuario.getIdUsuario())
                .orElse(new Candidato());
        model.addAttribute("candidato", candidato);
        var listaHabilidades = habilidadRepository.findAllByOrderByNombreAsc();
        model.addAttribute("habilidades", listaHabilidades);
        model.addAttribute("experiencias", experienciaRepository.findByCandidato_IdCandidatoOrderByFechaInicioDesc(candidato.getIdCandidato()));
        model.addAttribute("educaciones", educacionRepository.findByCandidato_IdCandidatoOrderByFechaInicioDesc(candidato.getIdCandidato()));
        return "candidato/perfil";
    }

    //Login de Empresa
    @GetMapping("/auth/login-empresa")
    public String loginEmpresa() {
        return "auth/login-empresa";
    }

    //Registro de Empresa
    @GetMapping("/auth/registro-empresa")
    public String registroEmpresa() {
        return "auth/registro-empresa";
    }

    @GetMapping("/empresa/dashboard")
    public String dashboardEmpresa(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) return "redirect:/auth/login-empresa";
        model.addAttribute("usuarioSesion", usuario);
        return "empresa/dashboard";
    }

    @GetMapping("/empresa/publicar")
    public String publicarOferta(Model model) {
        model.addAttribute("skillsDisponibles", habilidadRepository.findAllByOrderByNombreAsc());
        return "empresa/publicar-oferta";
    }

    @GetMapping("/empresa/mis-ofertas")
    public String misOfertasEmpresa() {
        return "empresa/mis-ofertas";
    }

    @GetMapping("/empresa/oferta/{id}")
    public String verDetalleOferta(@PathVariable Integer id, Model model) {
        // Pasa el ID al modelo para que el JS lo pueda usar
        model.addAttribute("idOferta", id);
        return "empresa/ver-oferta";
    }

    @GetMapping("/empresa/postulaciones")
    public String postulacionesEmpresa(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/auth/login-empresa";
        }
        model.addAttribute("usuarioSesion", usuario);
        return "empresa/postulaciones";
    }

    @GetMapping("/candidato/buscar-ofertas")
    public String verBuscadorOfertas(HttpSession session, Model model) {
        // RECUPERAR USUARIO
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/auth/login-candidato";
        } else {
            model.addAttribute("usuarioSesion", usuario);
        }
        return "candidato/buscar-ofertas";
    }

    @GetMapping("/candidato/capacitaciones")
    public String capacitacionesCandidato(Model model) {
        var cursos = cursoRepository.findAll();
        model.addAttribute("cursos", cursos);
        return "candidato/capacitaciones";
    }

    @GetMapping("/candidato/curso/{id}")
    public String detalleCurso(@PathVariable Integer id, Model model) {
        var curso = cursoRepository.findById(id).orElseThrow();
        model.addAttribute("curso", curso);
        return "candidato/detalle-curso";
    }

    @GetMapping("/candidato/postulaciones")
    public String postulacionesCandidato(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/auth/login-candidato";
        }
        model.addAttribute("usuarioSesion", usuario);
        return "candidato/postulaciones";
    }

    @GetMapping("/candidato/oferta/{id}")
    public String detalleOfertaCandidato(@PathVariable Integer id, HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/auth/login-candidato";
        }
        model.addAttribute("idOferta", id);
        model.addAttribute("usuarioSesion", usuario);
        return "candidato/detalle-oferta";
    }

    @GetMapping("/empresa/candidato-detalle/{idPostulacion}")
    public String verDetalleCandidato(@PathVariable Integer idPostulacion, Model model) {
        Postulacion p = postulacionRepository.findById(idPostulacion)
                .orElseThrow(() -> new RuntimeException("Postulación no encontrada"));

        Candidato candidato = p.getCandidato();

        model.addAttribute("candidato", candidato);
        model.addAttribute("match", p.getMatchScore());
        model.addAttribute("usuario", candidato.getUsuario());

        model.addAttribute("experiencias", experienciaRepository.findByCandidato_IdCandidatoOrderByFechaInicioDesc(candidato.getIdCandidato()));
        model.addAttribute("educaciones", educacionRepository.findByCandidato_IdCandidatoOrderByFechaInicioDesc(candidato.getIdCandidato()));

        model.addAttribute("habilidades", candidatoHabilidadRepository.findByCandidato_IdCandidato(candidato.getIdCandidato()));

        return "empresa/detalle-candidato";
    }


}
