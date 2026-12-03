# Documentación de módulos del sistema SIT

Este documento describe los módulos identificados en el backend disponible. Los roles del sistema son `FUNCIONARIO`, `TECNICO` y `SUPERVISOR`; los endpoints protegidos requieren un JWT en `Authorization: Bearer <token>`, salvo donde se indique lo contrario.

> **Frontend:** el repositorio disponible contiene el backend Spring Boot, pero no incluye el proyecto React ni sus páginas. Por eso no se atribuyen nombres de componentes de frontend; deben completarse al integrar esta documentación con el repositorio del frontend.

## Resumen de módulos

| Módulo | Roles | Tablas principales |
|---|---|---|
| Autenticación y seguridad | Todos | `usuario`, `rol` |
| Gestión de usuarios y roles | Supervisor; usuarios para completar su perfil | `usuario`, `rol` |
| Gestión de solicitudes | Funcionario, Supervisor, Técnico | `solicitud`, `estado_solicitud`, `usuario`, `asignacion_tecnico` |
| Asignación de técnicos | Supervisor, Técnico (consulta y rechazo de su asignación) | `asignacion_tecnico`, `solicitud`, `usuario` |
| Atención técnica y reportes de trabajo | Técnico; Supervisor para consultar reportes | `reporte_trabajo`, `asignacion_tecnico`, `solicitud` |
| Avisos y notificaciones | Supervisor, Funcionario, Técnico | `aviso`, `usuario` |

## 9.1 Módulo de Autenticación y Seguridad

**Propósito:** autentica a los usuarios, emite tokens JWT y limita el acceso a las operaciones de acuerdo con el rol. La API es stateless; las contraseñas se almacenan usando BCrypt.

**Roles:** Funcionario, Técnico, Supervisor.

**Funcionalidades:**

- Iniciar sesión con usuario y contraseña.
- Obtener un JWT y los datos básicos del usuario y su rol.
- Validar el token en las solicitudes protegidas.
- Restringir operaciones mediante autorización por rol.
- Permitir completar el perfil y la contraseña en el primer ingreso antes de usar las demás rutas protegidas.

**Componentes del frontend:** no incluidos en este repositorio. La pantalla de inicio de sesión y el manejo del JWT corresponden al frontend.

**Componentes del backend:** `AuthController`, `SecurityConfig`, `JwtUtils`, `JwtAuthFilter`, `UserDetailsServiceImpl`, `SitUserDetails`, `UsuarioService`, `UsuarioRepository`, entidades `Usuario` y `Rol`, DTOs `LoginRequest`, `LoginResponse`.

**Endpoints:**

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/auth/login` | Público | Valida credenciales y devuelve el JWT, rol e información básica del usuario. |

**Tablas:** `usuario`, `rol`.

**Flujo:** el cliente envía `userLogin` y `password` a `/api/auth/login`; Spring Security valida la contraseña BCrypt contra el usuario, el backend genera un JWT y devuelve el token junto con el identificador, nombre de usuario, rol y estado de primer ingreso. En las siguientes solicitudes, el cliente envía el token como Bearer; el filtro JWT establece la identidad y los controladores aplican las restricciones de acceso.

## 9.2 Módulo de Gestión de Usuarios y Roles

**Propósito:** permite al supervisor registrar, consultar y actualizar cuentas, y administrar los roles disponibles. También permite a cada usuario completar sus datos de perfil.

**Roles:** Supervisor; cualquier usuario autenticado puede actualizar su propio perfil.

**Funcionalidades:**

- Registrar usuarios con los roles existentes; si no se especifica un rol, se asigna `FUNCIONARIO`.
- Consultar usuarios, técnicos y usuarios por área; filtrar y paginar el listado.
- Actualizar datos, rol o contraseña de un usuario (Supervisor).
- Permitir que el usuario autenticado complete su perfil en su primer ingreso.
- Consultar y crear roles permitidos (Supervisor).

**Componentes del frontend:** no incluidos en este repositorio. Las pantallas de administración de usuarios, roles y perfil deben documentarse desde el proyecto frontend.

**Componentes del backend:** `UsuarioController`, `UsuarioService`, `UsuarioServiceImpl`, `UsuarioRepository`, `RolController`, `RolService`, `RolRepository`, entidades `Usuario` y `Rol`, DTOs `RegistrarUsuarioRequest`, `ActualizarUsuarioRequest`, `ActualizarPerfilRequest`, `CrearRolRequest`, `UsuarioResponse`.

**Endpoints:**

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/usuarios` | Supervisor | Registra un usuario y marca su primer ingreso. |
| PUT | `/api/usuarios/me` | Autenticado | Actualiza el perfil del usuario autenticado y finaliza el primer ingreso. |
| GET | `/api/usuarios/{id}` | Supervisor | Consulta un usuario por identificador. |
| GET | `/api/usuarios/tecnicos` | Supervisor | Lista los técnicos. |
| GET | `/api/usuarios/area/{area}` | Supervisor | Lista usuarios de un área. |
| GET | `/api/usuarios/all` | Supervisor | Lista todos los usuarios. |
| GET | `/api/usuarios/page` | Supervisor | Lista usuarios paginados; admite `page`, `size`, `query` y `rol`. |
| PATCH | `/api/usuarios/{id}` | Supervisor | Actualiza datos de la cuenta, rol o contraseña. |
| POST | `/api/roles` | Supervisor | Crea un rol permitido. |
| GET | `/api/roles` | Supervisor | Lista los roles existentes. |

**Tablas:** `usuario`, `rol`.

**Flujo:** el supervisor envía los datos de registro; el servicio verifica que el login no exista, valida el rol, cifra la contraseña con BCrypt y guarda la cuenta con `primer_ingreso=true`. El usuario completa su perfil mediante `/api/usuarios/me`; al guardarlo, el backend actualiza sus datos y marca el primer ingreso como completado. Los roles admitidos son `FUNCIONARIO`, `TECNICO` y `SUPERVISOR`.

## 9.3 Módulo de Gestión de Solicitudes

**Propósito:** permite registrar solicitudes de soporte, consultar su seguimiento y gestionar el ciclo de atención, desde la asignación y el rechazo hasta la conclusión y verificación del funcionario.

**Roles:** Funcionario, Supervisor, Técnico (acciones de atención).

**Funcionalidades:**

- Registrar una solicitud; el sistema asigna un código y el estado inicial `PENDIENTE`.
- Consultar las solicitudes propias (Funcionario o Supervisor).
- Consultar todas las solicitudes (Supervisor).
- Asignar técnico y prioridad (`ALTA`, `MEDIA` o `BAJA`) (Supervisor).
- Atender, rechazar o concluir una solicitud por parte del técnico actualmente asignado.
- Rechazar indicando un motivo de 10 a 500 caracteres.
- Verificar la conclusión de una solicitud propia, únicamente cuando está `CONCLUIDA`.

**Componentes del frontend:** no incluidos en este repositorio. La plantilla proporcionada menciona páginas de Funcionario y Supervisor, pero sus nombres concretos deben confirmarse en el frontend.

**Componentes del backend:** `SolicitudController`, `SolicitudService`, `SolicitudServiceImpl`, `SolicitudResponseMapper`, `SolicitudRepository`, `EstadoSolicitudRepository`, entidad `Solicitud`, DTOs `CrearSolicitudRequest`, `AsignarSolicitudRequest`, `RechazarSolicitudRequest`, `SolicitudResponse`.

**Endpoints:**

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/solicitudes` | Autenticado | Registra una solicitud para el usuario autenticado. |
| GET | `/api/solicitudes/misSolicitudes` | Funcionario, Supervisor | Lista las solicitudes propias. |
| GET | `/api/solicitudes/SolicitudesTecnicas` | Supervisor | Lista todas las solicitudes. |
| PUT | `/api/solicitudes/{id}/asignacion` | Supervisor | Asigna un técnico y establece la prioridad. |
| PATCH | `/api/solicitudes/{id}/atender` | Técnico asignado | Cambia el estado de `PENDIENTE` a `EN_PROCESO`. |
| PATCH | `/api/solicitudes/{id}/rechazar` | Técnico asignado | Rechaza una solicitud pendiente y registra el motivo. |
| PATCH | `/api/solicitudes/{id}/concluir` | Técnico asignado | Cambia el estado de `EN_PROCESO` a `CONCLUIDA`. |
| PATCH | `/api/solicitudes/{id}/verificar` | Funcionario o Supervisor; el servicio exige que sea el solicitante | Marca como verificada una solicitud concluida propia. |

**Tablas:** `solicitud`, `estado_solicitud`, `usuario`, `asignacion_tecnico`.

**Flujo:** el usuario autenticado envía título, tipo y descripción opcional. El servicio asocia la solicitud al usuario, copia su área y ubicación de oficina, genera el código y la guarda como `PENDIENTE`. El supervisor asigna un técnico y prioridad. El técnico asignado puede atenderla, rechazarla con motivo o concluirla después de ponerla en proceso. El solicitante puede verificarla una vez concluida.

## 9.4 Módulo de Asignación de Técnicos

**Propósito:** administra las relaciones entre solicitudes y técnicos, permite que el supervisor asigne o reasigne el trabajo y que el técnico consulte o rechace su asignación.

**Roles:** Supervisor; Técnico para consultar sus propias solicitudes asignadas y rechazar su asignación.

**Funcionalidades:**

- Asignar un técnico a una solicitud (Supervisor).
- Consultar los técnicos y la asignación asociada a una solicitud (Supervisor).
- Consultar solicitudes de un técnico, opcionalmente filtradas por estado (Supervisor o el propio Técnico).
- Rechazar una asignación (Técnico asignado).
- Reasignar una solicitud rechazada a otro técnico.

**Componentes del frontend:** no incluidos en este repositorio. Las vistas de asignación del Supervisor y bandeja del Técnico deben identificarse en el frontend.

**Componentes del backend:** `AsignacionController`, `AsignacionService`, `AsignacionServiceImpl`, `AsignacionTecnicoRepository`, `SolicitudRepository`, `UsuarioRepository`, entidad `AsignacionTecnico`, DTO `AsignarTecnicoRequest`, respuesta `SolicitudResponse`.

**Endpoints:**

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/asignaciones` | Supervisor | Crea o reemplaza la asignación para la solicitud indicada. |
| GET | `/api/asignaciones/tecnicos` | Supervisor | Lista identificadores de técnicos. |
| GET | `/api/asignaciones/solicitud/{solicitudId}/tecnicos` | Supervisor | Devuelve el técnico actualmente asignado a la solicitud, si existe. |
| GET | `/api/asignaciones/tecnico/{tecnicoId}/solicitudes` | Supervisor o Técnico | Lista las solicitudes asignadas; el técnico solo puede consultar las propias. |
| GET | `/api/asignaciones/tecnico/{tecnicoId}/solicitudes/estado/{estadoSolicitud}` | Supervisor o Técnico | Filtra las solicitudes asignadas por estado; el técnico solo puede consultar las propias. |
| DELETE | `/api/asignaciones/rechazar/{idAsignacion}` | Técnico asignado | Elimina la asignación indicada. |

**Tablas:** `asignacion_tecnico`, `solicitud`, `usuario`.

**Flujo:** el supervisor envía `solicitudId` y `tecnicoId`; el servicio valida que la solicitud exista, que el usuario tenga rol `TECNICO` y que la solicitud no esté concluida, y registra la asignación. Si el técnico rechaza, se elimina la asignación. Para reasignar una solicitud que quedó en estado `RECHAZADA`, el servicio de solicitudes vuelve a `PENDIENTE`, limpia el motivo y crea una asignación nueva. La prioridad se administra mediante `PUT /api/solicitudes/{id}/asignacion`.

## 9.5 Módulo de Atención Técnica y Reportes de Trabajo

**Propósito:** permite al técnico registrar el diagnóstico y el trabajo realizado sobre una solicitud, y consultar reportes de trabajo.

**Roles:** Técnico para crear y consultar sus reportes; Supervisor para consultar todos los reportes.

**Funcionalidades:**

- Registrar un reporte vinculado a una asignación y solicitud del técnico autenticado.
- Guardar datos del formulario, equipo, problema, diagnóstico, trabajo realizado, estado final y observaciones.
- Consultar los reportes propios (Técnico).
- Consultar todos los reportes (Supervisor).
- Impedir más de un reporte por solicitud.

**Componentes del frontend:** no incluidos en este repositorio. La pantalla/formulario de atención técnica debe documentarse desde el proyecto frontend.

**Componentes del backend:** `ReporteTrabajoController`, `ReporteTrabajoService`, `ReporteTrabajoServiceImpl`, `ReporteTrabajoRepository`, `AsignacionTecnicoRepository`, entidades `ReporteTrabajo`, `AsignacionTecnico` y `Solicitud`, DTOs `CrearReporteTrabajoRequest`, `ReporteTrabajoResponse`.

**Endpoints:**

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/reportes` | Técnico asignado | Crea un reporte para una solicitud o asignación del técnico autenticado. |
| GET | `/api/reportes/mis-reportes` | Técnico | Lista los reportes del técnico autenticado. |
| GET | `/api/reportes` | Supervisor | Lista todos los reportes. |

**Tablas:** `reporte_trabajo`, `asignacion_tecnico`, `solicitud`, `usuario`.

**Flujo:** el técnico envía `asignacionTecnicoId` o `solicitudId` y los datos del reporte. El servicio resuelve la asignación, valida que pertenezca al técnico autenticado y que la solicitud no tenga ya un reporte, y guarda la información. `diagnostico`, `trabajoRealizado` y `estadoFinal` son obligatorios; el estado final debe ser uno de `SOLUCIONADO`, `PARCIAL`, `PENDIENTE`, `REQUIERE_REPUESTO` o `SERVICIO_EXTERNO`.

## 9.6 Módulo de Avisos y Notificaciones

**Propósito:** permite al supervisor publicar y administrar avisos para funcionarios, técnicos o ambos grupos, y permite que cada usuario consulte los avisos destinados a su rol.

**Roles:** Supervisor para crear y administrar avisos; Funcionario y Técnico para consultar avisos destinados a su grupo.

**Funcionalidades:**

- Crear avisos dirigidos a `FUNCIONARIO`, `TECNICO` o `AMBOS` (Supervisor).
- Consultar avisos activos para el rol del usuario autenticado.
- Consultar avisos por destinatario o por supervisor, con permisos acordes al rol.
- Editar, activar, desactivar o eliminar avisos (Supervisor).

**Componentes del frontend:** no incluidos en este repositorio. Las vistas de administración y consulta de avisos deben identificarse en el frontend.

**Componentes del backend:** `AvisoController`, `AvisoService`, `AvisoRepository`, entidades `Aviso` y `Usuario`, DTOs `AvisoRequest`, `AvisoResponse`.

**Endpoints:**

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/avisos` | Supervisor | Crea un aviso. |
| GET | `/api/avisos` | Funcionario, Técnico, Supervisor | Lista avisos activos; para usuarios regulares filtra por su rol, y para Supervisor devuelve los activos. |
| GET | `/api/avisos/{id}` | Funcionario, Técnico, Supervisor | Consulta un aviso; usuarios regulares solo acceden a avisos activos destinados a su rol o a `AMBOS`. |
| GET | `/api/avisos/destinatario/{destinatario}` | Autenticado en uno de los tres roles | Consulta por destinatario; Funcionario y Técnico solo pueden consultar su propio grupo. |
| GET | `/api/avisos/supervisor/{idSupervisor}` | Supervisor | Lista los avisos de un supervisor. |
| GET | `/api/avisos/todos` | Supervisor | Lista todos los avisos, incluidos los inactivos. |
| PUT | `/api/avisos/{id}` | Supervisor | Actualiza el mensaje y el destinatario. |
| PATCH | `/api/avisos/{id}/estado?activo=true` o `?activo=false` | Supervisor | Activa o desactiva un aviso mediante el parámetro `activo`. |
| DELETE | `/api/avisos/{id}` | Supervisor | Elimina un aviso. |

**Tablas:** `aviso`, `usuario`.

**Flujo:** el supervisor envía el identificador de supervisor, el mensaje y el destinatario. El servicio registra el aviso como activo. Cuando un funcionario o técnico consulta la lista, el backend filtra los avisos activos para su rol y los avisos destinados a `AMBOS`; el supervisor puede administrar y consultar avisos de todos los destinatarios.
