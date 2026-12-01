package com.gobernacionSIT.sit_backend.controller;

import com.gobernacionSIT.sit_backend.dto.request.RegistrarUsuarioRequest;
import com.gobernacionSIT.sit_backend.dto.request.ActualizarPerfilRequest;
import com.gobernacionSIT.sit_backend.dto.request.ActualizarUsuarioRequest;
import com.gobernacionSIT.sit_backend.dto.response.UsuarioResponse;
import com.gobernacionSIT.sit_backend.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping
    @PreAuthorize("hasRole('SUPERVISOR')")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistrarUsuarioRequest request) {
        UsuarioResponse response = usuarioService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UsuarioResponse> actualizarPerfil(
            @Valid @RequestBody ActualizarPerfilRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(
                usuarioService.actualizarPerfil(authentication.getName(), request)
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SUPERVISOR')")
    public ResponseEntity<UsuarioResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.buscarPorId(id));
    }

    @GetMapping("/tecnicos")
    @PreAuthorize("hasRole('SUPERVISOR')")
    public ResponseEntity<List<UsuarioResponse>> listarTecnicos() {
        return ResponseEntity.ok(usuarioService.listarTecnicos());
    }

    @GetMapping("/area/{area}")
    @PreAuthorize("hasRole('SUPERVISOR')")
    public ResponseEntity<List<UsuarioResponse>> listarPorArea(@PathVariable String area) {
        return ResponseEntity.ok(usuarioService.listarPorArea(area));
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('SUPERVISOR')")
    public ResponseEntity<List<UsuarioResponse>> listarTodos() {
        return ResponseEntity.ok(usuarioService.listarTodos());
    }

    @GetMapping("/page")
    @PreAuthorize("hasRole('SUPERVISOR')")
    public ResponseEntity<Page<UsuarioResponse>> listarTodosPaginado(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String rol) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La página debe ser >= 0 y el tamaño debe estar entre 1 y 100."
            );
        }
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Order.asc("nombre"), Sort.Order.asc("apellido"))
        );
        return ResponseEntity.ok(usuarioService.listarTodosPaginado(query, rol, pageable));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('SUPERVISOR')")
    public ResponseEntity<UsuarioResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarUsuarioRequest request) {
        return ResponseEntity.ok(usuarioService.actualizar(id, request));
    }

}
