package com.gobernacionSIT.sit_backend.service;

import com.gobernacionSIT.sit_backend.dto.request.RegistrarUsuarioRequest;
import com.gobernacionSIT.sit_backend.dto.request.ActualizarPerfilRequest;
import com.gobernacionSIT.sit_backend.dto.request.ActualizarUsuarioRequest;
import com.gobernacionSIT.sit_backend.dto.response.UsuarioResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UsuarioService {

    UsuarioResponse registrar(RegistrarUsuarioRequest request);

    UsuarioResponse actualizarPerfil(String userLogin, ActualizarPerfilRequest request);

    boolean esPrimerIngreso(String userLogin);

    UsuarioResponse buscarPorUserLogin(String userLogin);

    UsuarioResponse buscarPorId(Long id);

    List<UsuarioResponse> listarTecnicos();

    List<UsuarioResponse> listarPorArea(String area);

    List<UsuarioResponse> listarTodos();

    Page<UsuarioResponse> listarTodosPaginado(String query, String rol, Pageable pageable);

    UsuarioResponse actualizar(Long id, ActualizarUsuarioRequest request);

}