package com.unla.epicentrogourmet.services.implementation;

import com.unla.epicentrogourmet.dto.PersonalAltaRequestDTO;
import com.unla.epicentrogourmet.dto.PersonalAltaResponseDTO;
import com.unla.epicentrogourmet.dto.PersonalAltaResponseDTO.EstadoEnvio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;

@Service
public class AltaPersonalRestService {

    private static final Logger LOG = LoggerFactory.getLogger(AltaPersonalRestService.class);

    private final PersonalService personal;
    private final EmailService email;

    public AltaPersonalRestService(PersonalService personal, EmailService email) {
        this.personal = personal;
        this.email = email;
    }

    public PersonalAltaResponseDTO registrar(String username, PersonalAltaRequestDTO solicitud) {
        var alta = personal.altaRest(solicitud.aFormulario(), username, solicitud.getUnidadId());
        var credenciales = alta.credenciales();
        EstadoEnvio estado = EstadoEnvio.ENVIADO;
        try {
            email.enviarCredenciales(credenciales.email(), credenciales.nombreEmpleado(),
                    credenciales.email(), credenciales.passwordTemporal());
        } catch (MailException ex) {
            LOG.warn("Falló el envío de credenciales para personal #{}", alta.personal().id());
            estado = EstadoEnvio.FALLIDO;
        }
        return new PersonalAltaResponseDTO(alta.personal(), estado);
    }
}
