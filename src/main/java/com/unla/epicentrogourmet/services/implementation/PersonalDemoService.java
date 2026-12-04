package com.unla.epicentrogourmet.services.implementation;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;
import java.util.List;

@Service
public class PersonalDemoService {

    private final boolean habilitada;
    private final List<Integer> unidades;

    public PersonalDemoService(@Value("${personal.demo.enabled:false}") boolean habilitada,
                               @Value("${personal.demo.unit-ids:}") String ids) {
        this.habilitada = habilitada;
        this.unidades = Arrays.stream(ids.split(",")).map(String::trim).filter(id -> !id.isEmpty())
                .map(Integer::valueOf).distinct().toList();
        if (habilitada && (unidades.isEmpty() || unidades.stream().anyMatch(id -> id <= 0))) {
            throw new IllegalStateException("La demo requiere PERSONAL_DEMO_UNIT_IDS con IDs positivos de unidades de prueba.");
        }
    }

    public boolean habilitada() {
        return habilitada;
    }

    public static boolean esLocal(HttpServletRequest request) {
        return (request.getRemoteAddr().equals("127.0.0.1") || request.getRemoteAddr().equals("::1")
                || request.getRemoteAddr().equals("0:0:0:0:0:0:0:1"))
                && request.getHeader("Forwarded") == null && request.getHeader("X-Forwarded-For") == null;
    }

    public List<Integer> unidadesPermitidas() {
        var attributes = RequestContextHolder.getRequestAttributes();
        if (!habilitada || !(attributes instanceof ServletRequestAttributes servlet)
                || !esLocal(servlet.getRequest())) {
            throw new AccessDeniedException("La demostración de Personal requiere acceso local directo.");
        }
        return unidades;
    }
}
