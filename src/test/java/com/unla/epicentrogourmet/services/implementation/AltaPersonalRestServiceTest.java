package com.unla.epicentrogourmet.services.implementation;

import com.unla.epicentrogourmet.dto.AltaPersonalForm;
import com.unla.epicentrogourmet.dto.CajeroAltaRequestDTO;
import com.unla.epicentrogourmet.dto.CredencialesAltaDTO;
import com.unla.epicentrogourmet.dto.PersonalResponseDTO;
import com.unla.epicentrogourmet.dto.TipoEmpleado;
import com.unla.epicentrogourmet.entities.Turno;
import com.unla.epicentrogourmet.exceptions.PersonalDuplicadoException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AltaPersonalRestServiceTest {

    private final PersonalService personal = mock(PersonalService.class);
    private final EmailService email = mock(EmailService.class);
    private final AltaPersonalRestService alta = new AltaPersonalRestService(personal, email);

    @Test
    void fallaDePersistenciaImpideEnviarCredenciales() {
        var solicitud = new CajeroAltaRequestDTO();
        solicitud.setUnidadId(1);
        solicitud.setTurno(CajeroAltaRequestDTO.TurnoAlta.NOCHE);
        when(personal.altaRest(any(AltaPersonalForm.class), eq("responsable"), eq(1)))
                .thenThrow(new PersonalDuplicadoException("DNI duplicado"));
        assertThatThrownBy(() -> alta.registrar("responsable", solicitud))
                .isInstanceOf(PersonalDuplicadoException.class);
        verifyNoInteractions(email);
    }

    @Test
    void credencialesQuedanEnElCanalDeCorreo() {
        var solicitud = new CajeroAltaRequestDTO();
        solicitud.setUnidadId(1);
        solicitud.setTurno(CajeroAltaRequestDTO.TurnoAlta.NOCHE);
        var resumen = new PersonalResponseDTO(20, TipoEmpleado.CAJERO, "Rosa", "Costa", 37800112,
                LocalDate.of(2025, 3, 1), false, Turno.NOCHE, null, null);
        var credenciales = new CredencialesAltaDTO("Rosa Costa", "rosa@example.test", "valor-de-prueba");
        when(personal.altaRest(any(AltaPersonalForm.class), eq("responsable"), eq(1)))
                .thenReturn(new PersonalService.AltaRegistrada(resumen, credenciales));

        var respuesta = alta.registrar("responsable", solicitud);

        verify(email).enviarCredenciales("rosa@example.test", "Rosa Costa", "rosa@example.test", "valor-de-prueba");
        assertThat(respuesta.personal()).isEqualTo(resumen);
        assertThat(respuesta.toString()).doesNotContain("valor-de-prueba", "rosa@example.test");
        assertThat(credenciales.toString()).doesNotContain("valor-de-prueba");
    }
}
