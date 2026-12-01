package com.gobernacionSIT.sit_backend.service;

import com.gobernacionSIT.sit_backend.dto.request.RegistrarUsuarioRequest;
import com.gobernacionSIT.sit_backend.dto.request.ActualizarPerfilRequest;
import com.gobernacionSIT.sit_backend.dto.request.ActualizarUsuarioRequest;
import com.gobernacionSIT.sit_backend.dto.response.UsuarioResponse;
import com.gobernacionSIT.sit_backend.entity.Rol;
import com.gobernacionSIT.sit_backend.entity.Usuario;
import com.gobernacionSIT.sit_backend.exception.BusinessException;
import com.gobernacionSIT.sit_backend.exception.ResourceNotFoundException;
import com.gobernacionSIT.sit_backend.repository.RolRepository;
import com.gobernacionSIT.sit_backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UsuarioResponse registrar(RegistrarUsuarioRequest request) {
        if (usuarioRepository.existsByUserLogin(request.getUserLogin())) {
            throw new BusinessException("Ya existe un usuario con ese login");
        }

        String nombreRol = request.getNombreRol();
        if (nombreRol == null || nombreRol.isBlank()) {
            nombreRol = "FUNCIONARIO";
        }

        Rol rol = rolRepository.findByNombreRol(nombreRol.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new IllegalArgumentException("Rol no válido"));

        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombre());
        usuario.setApellido(request.getApellido());
        usuario.setUserLogin(request.getUserLogin());
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuario.setCargo(request.getCargo());
        usuario.setTelefono(request.getTelefono());
        usuario.setArea(request.getArea());
        usuario.setUbicacionOficina(request.getUbicacionOficina());
        usuario.setPrimerIngreso(true);
        usuario.setRol(rol);

        Usuario guardado = usuarioRepository.save(usuario);
        return mapToResponse(guardado);
    }

    @Override
    @Transactional
    public UsuarioResponse actualizarPerfil(String userLogin, ActualizarPerfilRequest request) {
        Usuario usuario = usuarioRepository.findByUserLogin(userLogin)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        usuario.setNombre(request.getNombre());
        usuario.setApellido(request.getApellido());
        usuario.setCargo(request.getCargo());
        usuario.setTelefono(request.getTelefono());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        usuario.setArea(request.getArea());
        usuario.setUbicacionOficina(request.getUbicacionOficina());
        usuario.setPrimerIngreso(false);

        return mapToResponse(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean esPrimerIngreso(String userLogin) {
        Usuario usuario = usuarioRepository.findByUserLogin(userLogin)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        return usuario.isPrimerIngreso();
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorUserLogin(String userLogin) {
        Usuario usuario = usuarioRepository.findByUserLogin(userLogin)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        return mapToResponse(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
        return mapToResponse(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarTecnicos() {
        return usuarioRepository.findByRol_NombreRol("TECNICO")
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarPorArea(String area) {
        return usuarioRepository.findByArea(area)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private UsuarioResponse mapToResponse(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getUserLogin(),
            usuario.getCargo(),
            usuario.getTelefono(),
            usuario.getArea(),
            usuario.getUbicacionOficina(),
            usuario.getRol().getNombreRol(),
                usuario.getCreatedAt()
        );
    }

    public List<UsuarioResponse> listarTodos() {
        return usuarioRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UsuarioResponse> listarTodosPaginado(String query, String rol, Pageable pageable) {
        String filtro = query == null || query.isBlank() ? null : query.trim();
        String rolFiltro = rol == null || rol.isBlank() ? null : rol.trim();
        return usuarioRepository.buscarPaginado(filtro, rolFiltro, pageable)
                .map(this::mapToResponse);
    }


    @Override
    @Transactional
    public UsuarioResponse actualizar(Long id, ActualizarUsuarioRequest request) {
        Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        if (request.getNombre() != null && !request.getNombre().isBlank()) {
            usuario.setNombre(request.getNombre().trim());
        }
        if (request.getApellido() != null && !request.getApellido().isBlank()) {
            usuario.setApellido(request.getApellido().trim());
        }
        if (request.getCargo() != null) {
            usuario.setCargo(request.getCargo());
        }
        if (request.getTelefono() != null) {
            usuario.setTelefono(request.getTelefono());
        }
        if (request.getArea() != null) {
            usuario.setArea(request.getArea());
        }
        if (request.getUbicacionOficina() != null) {
            usuario.setUbicacionOficina(request.getUbicacionOficina());
        }

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(request.getPassword()));
            usuario.setPrimerIngreso(true);
        }

        if (request.getNombreRol() != null && !request.getNombreRol().isBlank()) {
            Rol rol = rolRepository.findByNombreRol(request.getNombreRol().trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new BusinessException("Rol no válido"));
         usuario.setRol(rol);
        }

        return mapToResponse(usuarioRepository.save(usuario));
    }
}   