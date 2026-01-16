package com.cibertec.bolsa.service.impl;

import com.cibertec.bolsa.dto.CandidatoRegistroDTO;
import com.cibertec.bolsa.dto.EmpresaRegistroDTO;
import com.cibertec.bolsa.entity.Candidato;
import com.cibertec.bolsa.entity.Empresa;
import com.cibertec.bolsa.entity.Rol;
import com.cibertec.bolsa.entity.Usuario;
import com.cibertec.bolsa.mapper.CandidatoMapper;
import com.cibertec.bolsa.mapper.EmpresaMapper;
import com.cibertec.bolsa.repository.CandidatoRepository;
import com.cibertec.bolsa.repository.EmpresaRepository;
import com.cibertec.bolsa.repository.RolRepository;
import com.cibertec.bolsa.repository.UsuarioRepository;
import com.cibertec.bolsa.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.cibertec.bolsa.dto.LoginRequestDTO;
import com.cibertec.bolsa.dto.LoginResponseDTO;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {

    private final EmpresaMapper empresaMapper;
    private final CandidatoMapper candidatoMapper;
    private final UsuarioRepository usuarioRepository;
    private final CandidatoRepository candidatoRepository;
    private final RolRepository rolRepository;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder; // Inyección
    private final EmpresaRepository empresaRepository;

    @Override
    @Transactional
    public Usuario registrarCandidato(CandidatoRegistroDTO dto) {

        //VALIDACION de correo existente
        if (usuarioRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("El correo " + dto.getEmail() + " ya está registrado.");
        }

        // Buscar el Rol "CANDIDATO"
        Rol rolCandidato = rolRepository.findByNombre("CANDIDATO")
                .orElseThrow(() -> new RuntimeException("ERROR: El rol CANDIDATO no existe en la BD."));

        //Convertir DTO a Entity Usuario
        Usuario usuario = CandidatoMapper.toUsuarioEntity(dto);
        usuario.setRol(rolCandidato);
        usuario.setPassword(passwordEncoder.encode(dto.getPassword()));

        //Primero se guarda este para tener el id
        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        //Convertir DTO a Entity Candidato
        Candidato candidato = CandidatoMapper.toCandidatoEntity(dto);

        //Se une el Candidato con el Usuario recién creado
        candidato.setUsuario(usuarioGuardado);

        candidatoRepository.save(candidato);

        return usuarioGuardado;
    }



    @Override
    public LoginResponseDTO validarLogin(LoginRequestDTO dto) {

        //Validaciones
        Usuario usuario = usuarioRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new RuntimeException("Error: Usuario no encontrado."));

        if (!passwordEncoder.matches(dto.getPassword(), usuario.getPassword())) {
            throw new RuntimeException("Error: Contraseña incorrecta.");
        }
        if (!usuario.getActivo()) throw new RuntimeException("Cuenta inactiva.");

        LoginResponseDTO response = new LoginResponseDTO();
        response.setIdUsuario(usuario.getIdUsuario());
        response.setEmail(usuario.getEmail());
        response.setRol(usuario.getRol().getNombre());
        response.setToken("TOKEN-SIMULADO-12345");

        //Mappers
        if ("CANDIDATO".equalsIgnoreCase(usuario.getRol().getNombre())) {
            candidatoRepository.findByUsuario_IdUsuario(usuario.getIdUsuario())
                    .ifPresent(c -> candidatoMapper.actualizarLoginDto(response, c)); // <--- LIMPIO ✨

        } else if ("EMPRESA".equalsIgnoreCase(usuario.getRol().getNombre())) {
            empresaRepository.findByUsuario_IdUsuario(usuario.getIdUsuario())
                    .ifPresent(e -> empresaMapper.actualizarLoginDto(response, e));   // <--- LIMPIO ✨
        }

        return response;
    }

    @Override
    @Transactional
    public Usuario registrarEmpresa(EmpresaRegistroDTO dto) {

        //Validar duplicados
        if (usuarioRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new RuntimeException("Error: El correo ya está registrado.");
        }
        if (empresaRepository.existsByRuc(dto.getRuc())) {
            throw new RuntimeException("Error: El RUC ya está registrado.");
        }

        //crear Usuario
        Usuario usuario = new Usuario();
        usuario.setEmail(dto.getEmail());
        usuario.setPassword(passwordEncoder.encode(dto.getPassword()));
        usuario.setRol(rolRepository.findByNombre("EMPRESA")
                .orElseThrow(() -> new RuntimeException("Error: Rol EMPRESA no encontrado.")));
        usuario.setActivo(true);

        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        Empresa empresa = empresaMapper.registrarDtoAEntidad(dto, usuarioGuardado);

        empresaRepository.save(empresa);

        return usuarioGuardado;
    }
    @Override
    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con email: " + email));
    }





}