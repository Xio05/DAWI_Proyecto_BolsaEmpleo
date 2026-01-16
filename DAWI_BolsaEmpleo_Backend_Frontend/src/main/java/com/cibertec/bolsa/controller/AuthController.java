package com.cibertec.bolsa.controller;

import com.cibertec.bolsa.dto.CandidatoRegistroDTO;
import com.cibertec.bolsa.dto.EmpresaRegistroDTO;
import com.cibertec.bolsa.entity.Usuario;
import com.cibertec.bolsa.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.cibertec.bolsa.dto.LoginResponseDTO;
import com.cibertec.bolsa.dto.LoginRequestDTO;


@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioService usuarioService;

    @PostMapping("/registro-candidato")
    public ResponseEntity<?> registrarCandidato(@Valid @RequestBody CandidatoRegistroDTO dto) {
        var usuarioCreado = usuarioService.registrarCandidato(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioCreado);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO dto, HttpSession session) { //Recibe Session
        LoginResponseDTO respuesta = usuarioService.validarLogin(dto);
        Usuario usuario = usuarioService.buscarPorEmail(dto.getEmail());
        session.setAttribute("usuario", usuario); // Guarda en Memoria del Servidor
        return ResponseEntity.ok(respuesta);
    }
    @PostMapping("/registro-empresa")
    public ResponseEntity<?> registrarEmpresa(@Valid @RequestBody EmpresaRegistroDTO dto) {
        Usuario nuevoUsuario = usuarioService.registrarEmpresa(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoUsuario);
    }
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate(); // Borra la sesión del servidor
        return ResponseEntity.ok().build();
    }

}
