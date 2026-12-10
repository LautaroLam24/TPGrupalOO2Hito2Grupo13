# Epicentro Gourmet

**Grupo 13 — Orientación a Objetos 2 — UNLa — 2026**

Epicentro Gourmet es un sistema web para gestionar festivales gastronómicos, unidades de venta, personal, platos y pedidos. También ofrece liquidaciones de haberes, recibos en PDF y reportes de recaudación, canon y rentabilidad según el rol del usuario.

Repositorio: [LautaroLam24/TPGrupalOO2Hito2Grupo13](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13)

## 1. Integrantes

| Integrante | Usuario de GitHub |
|---|---|
| Lautaro Lamaita | [LautaroLam24](https://github.com/LautaroLam24) |
| Gabriel Mendieta | [GabrielMendieta798](https://github.com/GabrielMendieta798) |
| Facundo Simonetta | [facusimonetta](https://github.com/facusimonetta) |
| Mateo Salomon | [MateSalomon15](https://github.com/MateSalomon15) |

## 2. Diagrama de clases

[LINK_AL_DIAGRAMA]
(https://drive.google.com/file/d/17E4o7uPkyZVDVv4HFDbzgA6p935ehxfq/view?usp=sharing)

## 3. Tecnologías

- Java 17 y Spring Boot 3.3.12.
- Maven, con Maven Wrapper incluido.
- MySQL 8.
- Spring Data JPA con Hibernate (`ddl-auto: update`).
- Thymeleaf y Bootstrap 5.3.3 por CDN.
- Spring Security con BCrypt.
- Spring Validation.
- Spring Mail con Gmail SMTP.
- OpenPDF 1.3.39 para generar recibos de sueldo.

## 4. Cómo correr la aplicación

### Requisitos

- Java 17.
- MySQL 8.
- Maven o el wrapper incluido en el repositorio.

### Crear la base de datos

Ejecutar en MySQL:

```sql
CREATE DATABASE epicentro_gourmet;
```

No es necesario crear las tablas manualmente: Hibernate las crea o actualiza al iniciar la aplicación.

### Configurar las variables de entorno

La aplicación requiere estas variables:

```dotenv
DB_URL=jdbc:mysql://localhost:3306/epicentro_gourmet
DB_USERNAME=tu_usuario_mysql
DB_PASSWORD=tu_password_mysql
MAIL_USERNAME=tu_cuenta@gmail.com
MAIL_PASSWORD=xxxxxxxxxxxxxxxx
```

No se deben versionar credenciales reales. `MAIL_PASSWORD` debe ser una [contraseña de aplicación de Google](https://myaccount.google.com/apppasswords), generada con la verificación en dos pasos habilitada. Tiene 16 caracteres y debe guardarse sin espacios. Sin credenciales de correo válidas, las operaciones de envío de mails fallan, aunque el resto de la aplicación puede utilizarse con la base correctamente configurada.

#### IntelliJ IDEA

1. Abrir **Run > Edit Configurations**.
2. Seleccionar la configuración de Spring Boot.
3. Agregar las cinco variables en **Environment variables**.
4. Aplicar los cambios y volver a iniciar la aplicación.

#### Visual Studio Code

Crear `secrets.env` en la raíz con las cinco variables anteriores. El archivo ya está contemplado en `.gitignore`.

En la configuración que inicia `EpicentrogourmetApplication`, usar `.vscode/launch.json` sin un bloque `env` con credenciales:

```json
{
  "version": "0.2.0",
  "configurations": [
    {
      "type": "java",
      "name": "Epicentro Gourmet (local)",
      "request": "launch",
      "mainClass": "com.unla.epicentrogourmet.EpicentrogourmetApplication",
      "cwd": "${workspaceFolder}",
      "envFile": "${workspaceFolder}/secrets.env",
      "console": "integratedTerminal"
    }
  ]
}
```

### Ejecutar

En Linux o macOS:

```bash
./mvnw spring-boot:run
```

En Windows:

```bat
mvnw.cmd spring-boot:run
```

Luego ingresar a [http://localhost:8080](http://localhost:8080).

### Datos de prueba

[`src/main/resources/data.sql`](src/main/resources/data.sql) se ejecuta en cada arranque porque la inicialización SQL está configurada en modo `always`. Sus sentencias usan `INSERT IGNORE`, por lo que no reemplazan filas existentes.

Si la base ya contiene datos cargados manualmente con los mismos IDs, puede ser conveniente recrearla antes de iniciar para evitar datos semilla incompletos o inconsistentes:

```sql
DROP DATABASE epicentro_gourmet;
CREATE DATABASE epicentro_gourmet;
```

Esta operación elimina todos los datos existentes.

## 5. Usuarios de prueba

Todos los usuarios incluidos actualmente en `data.sql` están habilitados.

| Email | Contraseña | Rol | Unidad de venta | Estado |
|---|---|---|---|---|
| `admin@epicentro.com` | `admin` | `ROLE_ADMIN` | No aplica | Habilitado |
| `responsable1@epicentro.com` | `responsable` | `ROLE_RESPONSABLE` | Ruedas de Fuego | Habilitado |
| `responsable2@epicentro.com` | `responsable` | `ROLE_RESPONSABLE` | La Carpa Criolla | Habilitado |
| `responsable3@epicentro.com` | `responsable` | `ROLE_RESPONSABLE` | El Rincón Dulce | Habilitado |
| `cajero@epicentro.com` | `empleado` | `ROLE_EMPLEADO` | Ruedas de Fuego | Habilitado |
| `cocinero@epicentro.com` | `empleado` | `ROLE_EMPLEADO` | Ruedas de Fuego | Habilitado |

## 6. Roles y funcionalidades

**Administrador.** Consulta festivales, unidades asociadas, rankings por recaudación y unidades con mayor canon. También registra nuevas unidades de venta y sus responsables.

**Responsable.** Administra empleados y platos de su unidad, calcula y envía liquidaciones, y consulta plato estrella, recaudación, canon y rentabilidad por festival o entre fechas.

**Empleado.** Consulta sus liquidaciones y descarga recibos en PDF, revisa su historial de festivales y unidades, y verifica si trabaja en la fecha actual.

**Cajero.** Es un empleado especializado. Además de las funciones comunes del empleado, registra pedidos para la unidad y confirma el cierre de caja de los pedidos de su sesión.

## 7. Casos de uso implementados

| ID | Caso de uso | Actor | Responsable | Pull Request |
|---|---|---|---|---|
| CU01 | Ver festivales en la página de inicio | Visitante | Mateo Salomon | [#4](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/4) |
| CU02 | Registrar unidad de venta con su responsable (por corrección de la precorrección, lo hace el Administrador) | Administrador | Gabriel Mendieta (corrección: Lautaro Lamaita) | [#3](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/3), [#6](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/6), [#8](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/8), [#23](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/23) |
| CU03 | Iniciar y cerrar sesión | Todos | Lautaro Lamaita | [#1](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/1) |
| CU04 | Ver festivales | Administrador | Lautaro Lamaita | [#14](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/14) |
| CU05 | Ver unidades de venta de un festival | Administrador | Lautaro Lamaita | [#15](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/15) |
| CU06 | Ranking de unidades por recaudación | Administrador | Lautaro Lamaita | [#16](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/16) |
| CU07 | Unidades con mayor canon | Administrador | Lautaro Lamaita | [#20](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/20) |
| CU08 | Alta de empleado con envío de credenciales por mail | Responsable | Facundo Simonetta (correcciones: Mateo Salomon, Lautaro Lamaita) | [#10](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/10), [#24](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/24), [#27](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/27) |
| CU09 | Modificar empleado | Responsable | Mateo Salomon | [#25](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/25) |
| CU10 | Baja lógica de empleado | Responsable | Mateo Salomon | [#19](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/19) |
| CU11 | Reactivar empleado dado de baja | Responsable | Mateo Salomon | [#21](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/21) |
| CU12 | Filtrar empleados activos | Responsable | Mateo Salomon | [#18](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/18) |
| CU13 | Alta, modificación y baja lógica de platos | Responsable | Gabriel Mendieta | [#17](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/17) |
| CU14 | Filtrar platos activos | Responsable | Gabriel Mendieta | [#22](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/22) |
| CU15 | Calcular canon de la unidad | Responsable | Lautaro Lamaita | [#29](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/29) |
| CU16 | Liquidación de haberes | Responsable | Facundo Simonetta | [#7](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/7), [#30](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/30) |
| CU17 | Reporte de recaudación de un festival | Responsable | Gabriel Mendieta | [#13](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/13) |
| CU18 | Rentabilidad neta de la unidad en un festival | Responsable | Facundo Simonetta | [#31](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/31) |
| CU19 | Rentabilidad neta entre dos fechas | Responsable | Facundo Simonetta | [#32](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/32) |
| CU20 | Plato estrella | Responsable | Gabriel Mendieta | [#12](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/12) |
| CU21 | Ver festivales y unidades en las que trabajó | Empleado | Mateo Salomon | [#26](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/26) |
| CU22 | Ver sueldo por festival y descargar recibo en PDF | Empleado | Facundo Simonetta | [#30](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/30) |
| CU23 | Ver si trabaja hoy y en qué unidad | Empleado | Mateo Salomon | [#28](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/28) |
| CU24 | Cerrar caja al finalizar el día | Cajero | Gabriel Mendieta | [#11](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/11) |
| CU25 | Alta de pedido | Cajero | Gabriel Mendieta | [#9](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/9) |

No son casos de uso: datos de prueba ([#2](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/2), Lautaro Lamaita), corrección de columna ([#5](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/5), Lautaro Lamaita) y mostrar la unidad del usuario en las vistas ([#27](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/27), Lautaro Lamaita).

## 8. Requisitos del grupo

- **Envío de mail:** alta de empleado en CU08 mediante `EmailService.enviarCredenciales`, y liquidaciones de CU16/CU22 mediante `EmailService.enviarLiquidacion`.
- **DTO de reporte:** se utilizan, entre otros, [`ReporteVentaDTO`](src/main/java/com/unla/epicentrogourmet/dto/ReporteVentaDTO.java), [`RankingUnidadDTO`](src/main/java/com/unla/epicentrogourmet/dto/RankingUnidadDTO.java), [`ReporteMayoresCanonDTO`](src/main/java/com/unla/epicentrogourmet/dto/ReporteMayoresCanonDTO.java), `ReporteCanonDTO` y `ReporteRentabilidadNetaDTO`.
- **Generación de PDF:** CU22 genera el recibo de sueldo con OpenPDF desde `LiquidacionPdfService`, lo adjunta al correo y permite descargarlo desde las vistas del empleado.

## 9. Validaciones de carga por integrante

| Validación | Dónde se aplica | Responsable |
|---|---|---|
| El código de la unidad tiene 10 caracteres alfanuméricos, con al menos una letra y un número, y no está repetido | `UnidadDeVentaService.registrarConResponsable` y `UnidadDeVenta.validarCodigo` | Lautaro Lamaita |
| El email del responsable no está repetido | `UnidadDeVentaService.registrarConResponsable` | Lautaro Lamaita |
| El empleado es mayor de edad | `PersonalService.alta` mediante `validarDatos` | Facundo Simonetta |
| El DNI del empleado no está repetido | `PersonalService.alta` | Facundo Simonetta |
| La fecha de ingreso no es futura | `PersonalService.alta` mediante `validarDatos` | Facundo Simonetta |
| Al modificar, el DNI no está repetido por otro empleado | `PersonalService.modificar` mediante `validarModificacion` | Mateo Salomon |
| Al modificar, el empleado sigue siendo mayor de edad | `PersonalService.modificar` mediante `validarModificacion` | Mateo Salomon |
| El precio de venta del plato es mayor que su costo de producción | `PlatoService.alta` y `PlatoService.modificar` mediante `validarDatos` | Gabriel Mendieta |
| No se repite el nombre de un plato activo en la misma unidad | `PlatoService.alta` y `PlatoService.modificar` mediante `validarNombreDisponible` | Gabriel Mendieta |
| El pedido se carga únicamente con la fecha actual | `PedidoService.registrar` | Gabriel Mendieta |
| El pedido sólo se carga si la unidad está en un festival activo y utiliza platos activos de esa unidad | `PedidoService.registrar` mediante `obtenerContextoAutorizado` y la validación de platos | Gabriel Mendieta |

## 10. Metodología de trabajo

- Una rama por caso de uso, creada desde `master`, con la convención principal `CUFuncionalidadNombreApellido`.
- Integración de cambios mediante Pull Request.
- Commits siguiendo Conventional Commits, con prefijos como `feat`, `fix`, `test`, `refactor` y `docs`.
- Se priorizan descripciones en castellano; el historial conserva algunos commits anteriores redactados en inglés.

## ApiRest

| Responsable | Controlador | Método y ruta | Funcionalidad | Pull Request a `api-rest` |
|---|---|---|---|---|
| Gabriel Mendieta | `PersonalRestController` | `POST /api/v1/personal` | Registra un cajero o empleado de cocina en la unidad del responsable. | [#36](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/36)|
| Gabriel Mendieta | `PersonalRestController` | `GET /api/v1/personal` | Consulta el personal de la unidad con unidadId y ocho filtros combinables. | [#36](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/36) |
| Lautaro Lamaita | `FestivalRestController` | `POST /api/v1/festivales` | Crea un festival con sus costos. Valida fechas, nombre repetido y costos mayores a 0. | [#35](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/35) |
| Lautaro Lamaita | `FestivalRestController` | `GET /api/v1/festivales` | Consulta festivales con cuatro filtros combinables: nombre, desde, hasta y estado (EN_CURSO, PROXIMO, FINALIZADO). | [#35](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/35) |
| Mateo Salomon | `EmpleadoRestController` | `GET /api/v1/empleados/{id}/festivales` | Historial de festivales de la unidad del empleado con cuatro filtros combinables: festival, estado, desde y hasta. | [#38](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/38) |
| Mateo Salomon | `EmpleadoRestController` | `POST /api/v1/empleados/{id}/baja` | Da de baja lógicamente a un empleado y deshabilita su usuario. | [#38](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/38) |
| Mateo Salomon | `EmpleadoRestController` | `POST /api/v1/empleados/{id}/reactivacion` | Revierte la baja de un empleado y habilita su usuario. | [#38](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/38) |
| Facundo Simonetta | `LiquidacionRestController` | `POST /api/v1/liquidaciones` | Registra una liquidación de haberes para un empleado de la unidad del responsable. Valida empleado, festival, período y duplicados. | [#39](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/39) |
| Facundo Simonetta | `LiquidacionRestController` | `GET /api/v1/liquidaciones` | Consulta las liquidaciones de la unidad del responsable con tres filtros combinables: empleadoId, festivalId y periodo.|  [#39](https://github.com/LautaroLam24/TPGrupalOO2Hito2Grupo13/pull/39)  |


### Ejecutar Personal desde VS Code

Usar la configuración existente **Epicentro Gourmet (local)** de `.vscode/launch.json`, que carga `secrets.env`. Conservar las variables `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `MAIL_USERNAME` y `MAIL_PASSWORD` usadas por el proyecto.

```dotenv
PERSONAL_DEMO_ENABLED=true
PERSONAL_DEMO_UNIT_IDS=1,2
```

Iniciar con **Run / F5** y abrir [Swagger UI](http://127.0.0.1:8080/swagger-ui.html). Desplegar **Personal**, elegir **Try it out**, completar el JSON o los filtros y ejecutar. Swagger prepara y envía el token CSRF automáticamente.

La demo usa la base indicada por `DB_URL` y exclusivamente las unidades existentes declaradas en `PERSONAL_DEMO_UNIT_IDS`. Declarar solo IDs correspondientes a datos de prueba. En la semilla original los IDs 1 y 2 corresponden a Ruedas de Fuego y La Carpa Criolla. Comprobar su contenido si la base fue modificada. Las altas requieren correo terminado en `@example.test`. Se conserva el envío por el servicio SMTP del proyecto. Un fallo del correo devuelve `201` con `FALLIDO`, conservando el registro creado.

La opción está desactivada por defecto. Para el modo habitual, establecer `PERSONAL_DEMO_ENABLED=false` y reiniciar. En ese modo se requiere la sesión de un responsable y se usa su propia unidad.

El acceso de demo exige una conexión desde localhost y rechaza solicitudes reenviadas por proxy. El POST requiere `unidadId` y el GET permite seleccionarlo opcionalmente.
### Correo de prueba opcional

Para visualizar credenciales ficticias se puede usar Mailpit local:

```bash
docker run --rm -d --name epicentro-mailpit \
  -p 127.0.0.1:1025:1025 -p 127.0.0.1:8025:8025 axllent/mailpit
```

Agregar en `secrets.env` para usar SMTP:

```dotenv
SPRING_MAIL_HOST=127.0.0.1
SPRING_MAIL_PORT=1025
SPRING_MAIL_PROPERTIES_MAIL_SMTP_AUTH=false
SPRING_MAIL_PROPERTIES_MAIL_SMTP_STARTTLS_ENABLE=false
SPRING_MAIL_PROPERTIES_MAIL_SMTP_CONNECTIONTIMEOUT=3000
SPRING_MAIL_PROPERTIES_MAIL_SMTP_TIMEOUT=3000
SPRING_MAIL_PROPERTIES_MAIL_SMTP_WRITETIMEOUT=3000
```

Abrir el [buzón local](http://localhost:8025). Las propiedades SMTP aplican al servicio de correo del proyecto durante esa ejecución.

### POST de Personal

El campo obligatorio `tipoEmpleado` selecciona uno de los dos cuerpos documentados en Swagger. El servidor valida la existencia y autorización de `unidadId` y crea una cuenta activa con rol empleado. Valida la mayoría de edad al día del alta, las fechas de ingreso y nacimiento, el DNI positivo y la unicidad de DNI y correo. Las credenciales se envían por correo después de confirmar la transacción.

**Cajero**

```json
{
  "unidadId": 1,
  "tipoEmpleado": "CAJERO",
  "nombre": "Lucía",
  "apellido": "Benítez",
  "dni": 39123456,
  "fechaNacimiento": "1995-08-12",
  "fechaIngreso": "2026-03-01",
  "email": "lucia.benitez@example.test",
  "turno": "NOCHE"
}
```

**Empleado de cocina**

```json
{
  "unidadId": 2,
  "tipoEmpleado": "COCINA",
  "nombre": "Tomás",
  "apellido": "Ibarra",
  "dni": 40123457,
  "fechaNacimiento": "1997-04-16",
  "fechaIngreso": "2026-04-15",
  "email": "tomas.ibarra@example.test",
  "categoria": "AYUDANTE",
  "especialidad": "Pastas frescas"
}
```

El POST responde `201` con el resumen del empleado, el ID asignado y `estadoEnvioCredenciales`. `ENVIADO` indica que SMTP aceptó el mensaje. `FALLIDO` indica que la cuenta ya se registró y el correo falló. Volver a dar de alta el mismo DNI o correo devuelve `409`.

### GET de Personal

El GET devuelve `200` y un arreglo ordenado por apellido, nombre e ID. Aplica siempre el alcance autorizado del responsable o de la configuración local de demo. Los filtros informados se combinan con AND. Omitir todos incluye activos e inactivos. Una búsqueda sin coincidencias devuelve `[]`.

| Parámetro opcional | Valores y comportamiento |
|---|---|
| `unidadId` | ID positivo de una unidad existente y autorizada. |
| `apellido` | Parte del apellido, sin distinguir mayúsculas. |
| `dni` | Entero positivo, coincidencia exacta. |
| `tipoEmpleado` | `CAJERO` o `COCINA`. |
| `fechaIngresoDesde` | Fecha mínima inclusiva, formato `yyyy-MM-dd`. |
| `fechaIngresoHasta` | Fecha máxima inclusiva en el mismo formato. |
| `turno` | `MANANA`, `TARDE` o `NOCHE`. La consulta admite los turnos históricos. El alta REST admite mañana y noche según la consigna. |
| `categoria` | `COCINERO`, `AYUDANTE` o `LAVAPLATOS`. |
| `baja` | `true` para bajas, `false` para activos. |

```http
GET /api/v1/personal?unidadId=1&apellido=ben&dni=39123456&tipoEmpleado=CAJERO&turno=NOCHE&baja=false
```

Los datos o filtros inválidos reciben `400`, la falta de autenticación `401`, el acceso denegado o un token CSRF inválido `403`, la unidad inexistente `404` y los fallos internos `500`. Los errores de la API usan el campo `error`.

### Pruebas con MySQL

Crear una base **dedicada a tests** con permisos para crear tablas y con la semilla del proyecto. En la misma terminal, con las variables MySQL y de correo ya configuradas:

```bash
mysql -u "$DB_USERNAME" -p -e 'CREATE DATABASE IF NOT EXISTS epicentro_personal_test'
export DB_URL='jdbc:mysql://127.0.0.1:3306/epicentro_personal_test'
export PERSONAL_TEST_DB_URL="$DB_URL"
./mvnw -Dtest=PersonalRestIntegrationTest,AltaPersonalRestServiceTest test
./mvnw test
```

`PERSONAL_TEST_DB_URL` habilita explícitamente la integración sobre MySQL. Las pruebas usan login por formulario, sesión, CSRF y consultas Hibernate reales. El transporte de correo se sustituye en la suite para verificar tanto el éxito como el fallo después de la persistencia.


### POST de Festivales

Crea un festival con sus costos. El servidor valida que la fecha de fin no sea anterior a la de inicio, que el nombre no se repita (sin distinguir mayúsculas ni espacios de los costados) y que los costos sean mayores a 0. El costo de montaje y el plus por antigüedad pueden ser 0.

```json
{
  "nombre": "Festival de la Milanesa",
  "fechaInicio": "2027-03-10",
  "fechaFin": "2027-03-14",
  "costoSuperficie": 500,
  "costoMontaje": 10,
  "plusElectricidad": 2000,
  "sueldoBase": 100000,
  "plusAntiguedad": 5000,
  "plusCocinero": 150000,
  "plusAyudante": 100000,
  "plusLavaplatos": 50000
}
```

El POST responde `201` con el festival creado: ID, fechas, duración en días, estado, cantidad de unidades y costos. Si falta un campo, las fechas están invertidas, el nombre ya existe o un costo no es válido, responde `400` con el motivo en el campo `error`.

### GET de Festivales

El GET devuelve `200` y un arreglo ordenado por fecha de inicio. Los filtros son opcionales y se combinan con AND. Sin filtros devuelve todos. Una búsqueda sin coincidencias devuelve `[]`.

| Parámetro opcional | Valores y comportamiento |
|---|---|
| `nombre` | Parte del nombre, sin distinguir mayúsculas. |
| `desde` | Fecha en formato `yyyy-MM-dd`. Incluye los festivales que terminan ese día o después. |
| `hasta` | Fecha en formato `yyyy-MM-dd`. Incluye los festivales que empiezan ese día o antes. |
| `estado` | `EN_CURSO`, `PROXIMO` o `FINALIZADO`. Se calcula con la fecha del día, no se guarda en la base. |

```
GET /api/v1/festivales?nombre=festival&desde=2026-01-01&hasta=2026-12-31&estado=FINALIZADO
```

Si `desde` es posterior a `hasta`, o una fecha tiene formato inválido, responde `400`. Los endpoints de festivales no requieren iniciar sesión.

### POST de Liquidaciones

Registra una liquidación de haberes para un empleado de la unidad de venta del responsable autenticado. El servidor valida que el empleado pertenezca a su unidad, que no esté dado de baja, que el festival corresponda a dicha unidad y que el período tenga formato `yyyy-MM`. También verifica que no exista una liquidación previa para el mismo empleado, festival y período.

```json
{
  "empleadoId": 1,
  "festivalId": 2,
  "periodo": "2026-12"
}
```

El POST responde `201` con la liquidación registrada, incluyendo su ID, empleado, festival, período, días trabajados, sueldo base, adicionales, factor aplicado, sueldo total y fecha de registro.

La API REST no realiza el envío de correos electrónicos. Por este motivo, el atributo `enviada` no se incluye en la respuesta y su control queda reservado para la aplicación web.

Si faltan campos, los identificadores no son válidos, el empleado o festival no pertenecen a la unidad del responsable, el período tiene un formato incorrecto o ya existe una liquidación para ese período, responde con el error correspondiente.

### GET de Liquidaciones

El GET devuelve `200` y un arreglo de liquidaciones correspondientes a la unidad de venta del responsable autenticado. Los filtros son opcionales y se combinan con AND. Sin filtros, devuelve todas las liquidaciones de su unidad.

| Parámetro opcional | Valores y comportamiento |
| ------------------ | ------------------------ |
| `empleadoId` | Identificador del empleado. |
| `festivalId` | Identificador del festival. |
| `periodo` | Período en formato `yyyy-MM`. |

```http
GET /api/v1/liquidaciones?empleadoId=1&festivalId=2&periodo=2026-12
```

Una búsqueda sin coincidencias devuelve `[]`. Si el período tiene un formato inválido, responde `400`.

Los endpoints de liquidaciones requieren iniciar sesión y tener el rol `RESPONSABLE`. Las consultas y registros se restringen a los empleados y festivales asociados a la unidad de venta del responsable autenticado.
