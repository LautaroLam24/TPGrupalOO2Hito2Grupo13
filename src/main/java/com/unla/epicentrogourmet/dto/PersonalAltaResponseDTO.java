package com.unla.epicentrogourmet.dto;

public record PersonalAltaResponseDTO(PersonalResponseDTO personal, EstadoEnvio estadoEnvioCredenciales) {
    public enum EstadoEnvio { ENVIADO, FALLIDO }
}
