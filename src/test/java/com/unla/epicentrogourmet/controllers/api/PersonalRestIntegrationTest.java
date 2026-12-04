package com.unla.epicentrogourmet.controllers.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.unla.epicentrogourmet.services.implementation.EmailService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.MailSendException;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"spring.datasource.url=${PERSONAL_TEST_DB_URL}", "spring.jpa.show-sql=false"})
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named = "PERSONAL_TEST_DB_URL", matches = "jdbc:mysql:.+")
class PersonalRestIntegrationTest {

    private static final String API = "/api/v1/personal";
    private static final String RESPONSABLE = "responsable1@epicentro.com";
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired JdbcTemplate db;
    @MockBean EmailService email;

    private final List<Integer> creados = new ArrayList<>();
    private MockHttpSession session;
    private Cookie token;

    @BeforeEach
    void iniciarSesion() throws Exception {
        session = login(RESPONSABLE, "responsable");
        var respuesta = mvc.perform(get(API).session(session)).andExpect(status().isOk()).andReturn().getResponse();
        token = respuesta.getCookie("XSRF-TOKEN");
        assertThat(token).isNotNull();
        assertThat(respuesta.getHeader("X-XSRF-TOKEN")).isEqualTo(token.getValue());
    }

    private MockHttpSession login(String username, String password) throws Exception {
        var request = mvc.perform(post("/loginprocess").param("username", username).param("password", password))
                .andExpect(redirectedUrl("/loginsuccess")).andReturn().getRequest();
        return (MockHttpSession) request.getSession(false);
    }

    private ObjectNode altaCajero(int dni) {
        return json.createObjectNode().put("unidadId", 1).put("tipoEmpleado", "CAJERO").put("nombre", "Lucía")
                .put("apellido", "Benítez").put("dni", dni).put("fechaNacimiento", "1995-08-12")
                .put("fechaIngreso", "2025-03-01").put("email", "personal-" + dni + "@example.test")
                .put("turno", "NOCHE");
    }

    private ResultActions registrar(ObjectNode datos) throws Exception {
        var resultado = mvc.perform(post(API).session(session).cookie(token).header("X-XSRF-TOKEN", token.getValue())
                .contentType("application/json").content(json.writeValueAsBytes(datos)));
        var respuesta = resultado.andReturn().getResponse();
        if (respuesta.getStatus() == 201) {
            creados.add(json.readTree(respuesta.getContentAsByteArray()).at("/personal/id").intValue());
        }
        return resultado;
    }

    @AfterEach
    void retirarSoloAltasDeEstaPrueba() {
        for (int id : creados) {
            int usuario = db.queryForObject("select user_id from personal where id=?", Integer.class, id);
            db.update("delete from cajero where id=?", id);
            db.update("delete from empleado_cocina where id=?", id);
            db.update("delete from personal where id=?", id);
            db.update("delete from user where id=?", usuario);
        }
    }

    @Test
    void altaConfirmadaAntesDelCorreoYSigueVisibleSiFallaSmtp() throws Exception {
        int dni = ThreadLocalRandom.current().nextInt(50_000_000, 90_000_000);
        var datos = altaCajero(dni);
        doAnswer(invocacion -> {
            assertThat(TransactionSynchronizationManager.isActualTransactionActive()).isFalse();
            assertThat(db.queryForObject("select count(*) from personal where dni=? and unidad_id=1",
                    Integer.class, dni)).isOne();
            throw new MailSendException("SMTP de prueba");
        }).when(email).enviarCredenciales(anyString(), anyString(), anyString(), anyString());

        JsonNode alta = json.readTree(registrar(datos).andExpect(status().isCreated())
                .andExpect(jsonPath("$.estadoEnvioCredenciales").value("FALLIDO")).andReturn()
                .getResponse().getContentAsByteArray()).get("personal");
        assertThat(alta.fieldNames()).toIterable().containsExactlyInAnyOrder(
                "id", "tipoEmpleado", "nombre", "apellido", "dni", "fechaIngreso", "baja", "turno");
        mvc.perform(get(API).session(session).param("apellido", "BEN").param("dni", String.valueOf(dni))
                        .param("tipoEmpleado", "CAJERO").param("turno", "NOCHE").param("baja", "false"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(alta.get("id").intValue()));
        mvc.perform(get(API).session(login("responsable2@epicentro.com", "responsable")).param("dni", String.valueOf(dni)))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
        registrar(datos).andExpect(status().isConflict());
        registrar(datos.put("dni", 39123501)).andExpect(status().isConflict());
        verify(email, times(1)).enviarCredenciales(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void altaCocinaYCambiosDeEstadoDesdeMvc() throws Exception {
        var datos = altaCajero(39123502);
        datos.remove("turno");
        datos.put("tipoEmpleado", "COCINA").put("categoria", "AYUDANTE").put("especialidad", "Pastas");
        JsonNode alta = json.readTree(registrar(datos).andExpect(status().isCreated())
                .andExpect(jsonPath("$.estadoEnvioCredenciales").value("ENVIADO"))
                .andExpect(jsonPath("$.personal.categoria").value("AYUDANTE"))
                .andExpect(jsonPath("$.personal.turno").doesNotExist()).andReturn().getResponse().getContentAsByteArray());
        int id = alta.at("/personal/id").intValue();
        mvc.perform(post("/responsable/empleados/{id}/editar", id).session(session)
                        .param("nombre", "Rosa").param("apellido", "Benítez").param("dni", "39123502")
                        .param("fechaNacimiento", "1995-08-12").param("fechaIngreso", "2025-03-01")
                        .param("categoria", "AYUDANTE").param("especialidad", "Pastas"))
                .andExpect(redirectedUrl("/responsable/empleados"));
        mvc.perform(get("/responsable/empleados").session(session).param("texto", "39123502"))
                .andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Rosa")));
        mvc.perform(post("/responsable/empleados/{id}/baja", id).session(session)).andExpect(status().is3xxRedirection());
        mvc.perform(get(API).session(session).param("categoria","AYUDANTE").param("baja","true").param("dni","39123502"))
                .andExpect(jsonPath("$[0].id").value(id));
        mvc.perform(post("/responsable/empleados/{id}/reactivar", id).session(session)).andExpect(status().is3xxRedirection());
        mvc.perform(get(API).session(session).param("baja","true").param("dni","39123502"))
                .andExpect(content().json("[]"));
    }

    @Test
    @Transactional
    void altaPorFormularioSigueDisponible() throws Exception {
        mvc.perform(post("/responsable/empleados/alta").session(session)
                        .param("nombre","Prueba").param("apellido","MVC").param("dni","39123503")
                        .param("fechaNacimiento","1990-01-01").param("fechaIngreso","2025-03-01")
                        .param("email","form-personal@example.test").param("tipoEmpleado","CAJERO")
                        .param("turno","TARDE"))
                .andExpect(redirectedUrl("/responsable/empleados/alta"));
        mvc.perform(get(API).session(session).param("dni","39123503").param("turno","TARDE"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].apellido").value("MVC"));
    }

    @ParameterizedTest
    @CsvSource({"apellido,PÉR,30111222", "dni,30111222,30111222", "tipoEmpleado,COCINA,32444555",
            "fechaIngresoDesde,2024-01-15,32444555", "fechaIngresoHasta,2022-03-01,30111222",
            "turno,MANANA,30111222", "categoria,COCINERO,32444555", "baja,false,32444555"})
    void filtrosIndividualesSobreMysql(String filtro, String valor, int dniEsperado) throws Exception {
        var resultado = mvc.perform(get(API).session(session).param(filtro, valor)).andExpect(status().isOk())
                .andReturn().getResponse();
        var encontrados = json.readTree(resultado.getContentAsByteArray()).findValuesAsText("dni");
        assertThat(encontrados).contains(String.valueOf(dniEsperado)).doesNotHaveDuplicates();
        if (!filtro.equals("baja")) {
            int otroDni = dniEsperado == 30111222 ? 32444555 : 30111222;
            assertThat(encontrados).doesNotContain(String.valueOf(otroDni));
        }
    }

    @Test
    void altasConcurrentesConMismoDniDejanUnaCuenta() throws Exception {
        int dni = 39123505;
        var primero = altaCajero(dni);
        var segundo = primero.deepCopy().put("email", "segundo-" + dni + "@example.test");
        var salida = new CountDownLatch(1);
        var ejecutor = Executors.newFixedThreadPool(2);
        try {
            var resultados = List.of(primero, segundo).stream().map(datos -> ejecutor.submit(() -> {
                salida.await();
                return registrar(datos).andReturn().getResponse().getStatus();
            })).toList();
            salida.countDown();
            assertThat(List.of(resultados.get(0).get(20, TimeUnit.SECONDS),
                    resultados.get(1).get(20, TimeUnit.SECONDS))).containsExactlyInAnyOrder(201, 409);
            assertThat(db.queryForObject("select count(*) from user where username in (?,?)", Integer.class,
                    primero.get("email").asText(), segundo.get("email").asText())).isOne();
        } finally {
            ejecutor.shutdownNow();
        }
    }

    @Test
    void filtrosIncompatiblesYRangoInvalido() throws Exception {
        mvc.perform(get(API).session(session).param("tipoEmpleado","CAJERO").param("categoria","AYUDANTE"))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
        mvc.perform(get(API).session(session).param("turno","NOCHE").param("categoria","COCINERO"))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
        mvc.perform(get(API).session(session).param("apellido","%_"))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
        mvc.perform(get(API).session(session).param("fechaIngresoDesde","2025-02-01").param("fechaIngresoHasta","2025-01-01"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").exists());
    }

    @ParameterizedTest
    @CsvSource({"tipoEmpleado,OTRO", "turno,TARDE", "fechaIngreso,2999-01-01", "fechaIngreso,1990-01-01",
            "nombre,'  '", "email,invalido", "rol,ADMIN", "password,arbitraria", "baja,true",
            "categoria,COCINERO"})
    void rechazaDatosInvalidosYCamposAjenos(String campo, String valor) throws Exception {
        registrar(altaCajero(39123504).put(campo, valor)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
        verifyNoInteractions(email);
    }

    @Test
    void validaEdadYCamposDelSubtipo() throws Exception {
        var datos = altaCajero(39123504);
        registrar(datos.put("fechaNacimiento", LocalDate.now().minusYears(18).plusDays(1).toString()))
                .andExpect(status().isBadRequest());
        datos = altaCajero(39123504);
        registrar(datos.deepCopy().put("dni", 39123504.9)).andExpect(status().isBadRequest());
        registrar(datos.deepCopy().put("dni", 0)).andExpect(status().isBadRequest());
        registrar(datos.deepCopy().put("turno", 0)).andExpect(status().isBadRequest());
        datos.remove("turno");
        registrar(datos).andExpect(status().isBadRequest());
        registrar(datos.put("tipoEmpleado", "COCINA").put("especialidad", "Pastas")).andExpect(status().isBadRequest());
        verifyNoInteractions(email);
    }

    @Test
    void aceptaCumpleaniosDieciochoYFechasInclusivas() throws Exception {
        var hoy = LocalDate.now();
        var datos = altaCajero(39123506).put("fechaNacimiento", hoy.minusYears(18).toString())
                .put("fechaIngreso", hoy.toString());
        registrar(datos).andExpect(status().isCreated());
        mvc.perform(get(API).session(session).param("fechaIngresoDesde", hoy.toString())
                        .param("fechaIngresoHasta", hoy.toString()).param("dni", "39123506"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].dni").value(39123506));
    }

    @Test
    void unidadObligatoriaExistenteYDelResponsable() throws Exception {
        var datos = altaCajero(39123508);
        registrar(datos.put("unidadId", 999999)).andExpect(status().isNotFound());
        registrar(datos.put("unidadId", 2)).andExpect(status().isForbidden());
        datos.remove("unidadId");
        registrar(datos).andExpect(status().isBadRequest());
        mvc.perform(get(API).session(session).param("unidadId", "999999")).andExpect(status().isNotFound());
        mvc.perform(get(API).session(session).param("unidadId", "2")).andExpect(status().isForbidden());
        mvc.perform(get(API).session(session).param("unidadId", "1").param("dni", "30111222")
                        .param("tipoEmpleado", "CAJERO").param("baja", "false"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].dni").value(30111222));
        verifyNoInteractions(email);
    }

    @Test
    void requiereSesionRolYCsrf() throws Exception {
        mvc.perform(get(API)).andExpect(status().isUnauthorized());
        mvc.perform(post(API)).andExpect(status().isUnauthorized());
        mvc.perform(post(API).session(session)).andExpect(status().isForbidden());
        var empleado = login("cajero@epicentro.com", "empleado");
        mvc.perform(get(API).session(empleado)).andExpect(status().isForbidden());
        mvc.perform(post(API).session(empleado).cookie(token).header("X-XSRF-TOKEN",token.getValue()))
                .andExpect(status().isForbidden());
    }

    @Test
    void openApiDescribeAmbasVariantesYOchoFiltros() throws Exception {
        var documento = json.readTree(mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray());
        var ruta = documento.at("/paths/~1api~1v1~1personal");
        assertThat(ruta.at("/get/parameters").size()).isEqualTo(9);
        var cuerpo = ruta.at("/post/requestBody/content/application~1json");
        assertThat(cuerpo.path("examples").size()).isEqualTo(2);
        var esquema = cuerpo.path("schema");
        if (esquema.has("$ref")) {
            esquema = documento.at(esquema.get("$ref").asText().substring(1));
        }
        assertThat(esquema.path("oneOf").size()).isEqualTo(2);
        assertThat(esquema.at("/discriminator/propertyName").asText()).isEqualTo("tipoEmpleado");
        for (var variante : esquema.path("oneOf")) {
            var subtipo = documento.at(variante.get("$ref").asText().substring(1));
            assertThat(subtipo.toString()).doesNotContain("#/components/schemas/AltaPersonal\"");
            var propiedades = subtipo.has("properties") ? subtipo.path("properties") : subtipo.at("/allOf/1/properties");
            assertThat(propiedades.at("/tipoEmpleado/enum").size()).isOne();
        }
        assertThat(ruta.at("/post/responses/409").isMissingNode()).isFalse();
    }
}
