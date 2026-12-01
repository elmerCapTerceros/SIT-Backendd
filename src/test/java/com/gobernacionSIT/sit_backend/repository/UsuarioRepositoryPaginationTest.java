package com.gobernacionSIT.sit_backend.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class UsuarioRepositoryPaginationTest {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void paginaUsuariosConFiltrosOpcionales() {
        var pageable = PageRequest.of(
                0,
                10,
                Sort.by(Sort.Order.asc("nombre"), Sort.Order.asc("apellido"))
        );

        var pagina = usuarioRepository.buscarPaginado(null, null, pageable);
        var paginaFiltrada = usuarioRepository.buscarPaginado("ana", "FUNCIONARIO", pageable);

        assertNotNull(pagina);
        assertNotNull(paginaFiltrada);
    }
}
