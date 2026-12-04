package com.unla.epicentrogourmet.configuration;

import com.unla.epicentrogourmet.services.implementation.PersonalDemoService;
import com.unla.epicentrogourmet.services.implementation.EmailService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"personal.demo.enabled=true", "personal.demo.unit-ids=1", "spring.datasource.url=${PERSONAL_TEST_DB_URL}",
        "spring.jpa.show-sql=false"})
@AutoConfigureMockMvc
@EnabledIfEnvironmentVariable(named = "PERSONAL_TEST_DB_URL", matches = "jdbc:mysql:.+")
class PersonalDemoLocalTest {

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;
    @MockBean EmailService email;

    @Test
    void soloUnidadesDeclaradasSinIdentidadNiCreacionAutomatica() throws Exception {
        var request = new MockHttpServletRequest();
        request.setRemoteAddr("203.0.113.2");
        assertThat(PersonalDemoService.esLocal(request)).isFalse();
        int cantidadUnidades = db.queryForObject("select count(*) from unidad_de_venta", Integer.class);
        mvc.perform(get("/api/v1/personal").param("unidadId","1")).andExpect(status().isOk()).andExpect(jsonPath("$[0]").exists());
        mvc.perform(get("/api/v1/personal").param("unidadId","2")).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/personal").param("unidadId","999999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/personal").param("dni","30111222"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0]").exists());
        mvc.perform(get("/api/v1/personal").header("X-Forwarded-For", "203.0.113.2"))
                .andExpect(status().isForbidden());

        var response = mvc.perform(get("/api/v1/personal")).andReturn().getResponse();
        var token = response.getCookie("XSRF-TOKEN");
        mvc.perform(post("/api/v1/personal").cookie(token).header("X-XSRF-TOKEN",token.getValue())
                        .contentType("application/json").content("""
                        {"unidadId":1,"tipoEmpleado":"CAJERO","nombre":"Demo","apellido":"Prueba","dni":39123450,
                         "fechaNacimiento":"1995-01-01","fechaIngreso":"2025-01-01",
                         "email":"persona@dominio.com","turno":"NOCHE"}
                        """))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").value("La demo requiere un correo @example.test."));
        assertThat(db.queryForObject("select count(*) from unidad_de_venta", Integer.class)).isEqualTo(cantidadUnidades);
    }
}
