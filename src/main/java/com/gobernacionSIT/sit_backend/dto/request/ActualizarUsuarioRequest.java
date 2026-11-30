package com.gobernacionSIT.sit_backend.dto.request;

import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class ActualizarUsuarioRequest {
    private String nombre;
    private String apellido;
    private String password;
    private String cargo;
    private String telefono;
    private String area;
    private String ubicacionOficina;
    private String nombreRol;
}