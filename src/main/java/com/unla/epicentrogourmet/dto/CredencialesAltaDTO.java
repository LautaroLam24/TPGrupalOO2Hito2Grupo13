package com.unla.epicentrogourmet.dto;

public record CredencialesAltaDTO(
        String nombreEmpleado,
        String email,
        String passwordTemporal) {
    @Override
    public String toString() {
        return "CredencialesAltaDTO[datos reservados]";
    }
}