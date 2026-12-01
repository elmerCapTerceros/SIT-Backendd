package com.gobernacionSIT.sit_backend.repository;

import com.gobernacionSIT.sit_backend.entity.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    @Query("select u from Usuario u join fetch u.rol where u.userLogin = :userLogin")
    Optional<Usuario> findByUserLogin(String userLogin);

    boolean existsByUserLogin(String userLogin);

    List<Usuario> findByRol_NombreRol(String nombreRol);

    List<Usuario> findByArea(String area);

    @EntityGraph(attributePaths = "rol")
    @Query("""
            select u from Usuario u
            where (coalesce(:rol, '') = '' or upper(u.rol.nombreRol) = upper(coalesce(:rol, '')))
              and (
                  coalesce(:query, '') = ''
                  or lower(coalesce(u.nombre, '')) like lower(concat('%', :query, '%'))
                  or lower(coalesce(u.apellido, '')) like lower(concat('%', :query, '%'))
                  or lower(coalesce(u.userLogin, '')) like lower(concat('%', :query, '%'))
                  or lower(coalesce(u.cargo, '')) like lower(concat('%', :query, '%'))
                  or lower(coalesce(u.area, '')) like lower(concat('%', :query, '%'))
                  or lower(coalesce(u.telefono, '')) like lower(concat('%', :query, '%'))
              )
            """)
    Page<Usuario> buscarPaginado(
            @Param("query") String query,
            @Param("rol") String rol,
            Pageable pageable);

}
