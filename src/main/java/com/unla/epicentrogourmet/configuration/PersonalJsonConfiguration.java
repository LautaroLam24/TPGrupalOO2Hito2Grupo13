package com.unla.epicentrogourmet.configuration;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.unla.epicentrogourmet.dto.PersonalAltaRequestDTO;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
public class PersonalJsonConfiguration implements WebMvcConfigurer {

    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        for (var converter : converters) {
            if (converter instanceof MappingJackson2HttpMessageConverter jackson) {
                // Un DNI decimal no puede truncarse y los enums se identifican por nombre.
                var lectorAlta = jackson.getObjectMapper().copy()
                        .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
                        .enable(DeserializationFeature.FAIL_ON_NUMBERS_FOR_ENUMS);
                jackson.registerObjectMappersForType(PersonalAltaRequestDTO.class,
                        tipos -> tipos.put(MediaType.APPLICATION_JSON, lectorAlta));
            }
        }
    }
}
