package com.unla.epicentrogourmet.services.implementation;

import com.unla.epicentrogourmet.dto.EstadoEmpleadoDTO;
import com.unla.epicentrogourmet.dto.EstadoFestival;
import com.unla.epicentrogourmet.dto.FestivalHistorialDTO;
import com.unla.epicentrogourmet.entities.Festival;
import com.unla.epicentrogourmet.entities.Personal;
import com.unla.epicentrogourmet.entities.UnidadDeVenta;
import com.unla.epicentrogourmet.exceptions.EmpleadoApiException;
import com.unla.epicentrogourmet.repositories.IFestivalRepository;
import com.unla.epicentrogourmet.repositories.IPersonalRepository;
import com.unla.epicentrogourmet.repositories.IUnidadDeVentaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/** Lógica de la API REST de empleados (Hito 3): historial de festivales, baja y reactivación. */
@Service
public class EmpleadoApiService {

    private final IPersonalRepository personalRepository;
    private final IUnidadDeVentaRepository unidadRepository;
    private final IFestivalRepository festivalRepository;

    public EmpleadoApiService(IPersonalRepository personalRepository,
                              IUnidadDeVentaRepository unidadRepository,
                              IFestivalRepository festivalRepository) {
        this.personalRepository = personalRepository;
        this.unidadRepository = unidadRepository;
        this.festivalRepository = festivalRepository;
    }

    /** GET: festivales de la unidad del empleado, filtrados por nombre, estado y rango de fechas. */
    @Transactional(readOnly = true)
    public List<FestivalHistorialDTO> historialFestivales(int empleadoId, String festival,
                                                          EstadoFestival estado,
                                                          LocalDate desde, LocalDate hasta) {
        Personal personal = buscar(empleadoId);

        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new EmpleadoApiException(HttpStatus.BAD_REQUEST, "La fecha 'desde' (" + desde
                    + ") no puede ser posterior a la fecha 'hasta' (" + hasta + ").");
        }

        UnidadDeVenta unidad = unidadRepository.findByPersonal(personal).orElse(null);
        if (unidad == null) {
            return List.of();
        }

        LocalDate hoy = LocalDate.now();
        String buscado = (festival == null || festival.isBlank()) ? null : normalizar(festival);

        return festivalRepository.findByUnidadId(unidad.getId()).stream()
                .filter(f -> buscado == null || normalizar(f.getNombre()).contains(buscado))
                // el festival se solapa con el rango [desde, hasta]
                .filter(f -> desde == null || !f.getFechaFin().isBefore(desde))
                .filter(f -> hasta == null || !f.getFechaInicio().isAfter(hasta))
                .filter(f -> estado == null || estadoDe(f, hoy) == estado)
                .map(f -> new FestivalHistorialDTO(f.getNombre(), unidad.getNombreComercial(),
                        f.getFechaInicio(), f.getFechaFin(), estadoDe(f, hoy)))
                .toList();
    }

    /** POST: baja lógica. El empleado queda marcado y su usuario deshabilitado. */
    @Transactional
    public EstadoEmpleadoDTO darDeBaja(int empleadoId) {
        Personal personal = buscar(empleadoId);
        if (personal.isBaja()) {
            throw new EmpleadoApiException(HttpStatus.CONFLICT, "El empleado ya está dado de baja.");
        }
        personal.setBaja(true);
        personal.getUser().setEnabled(false);
        personalRepository.save(personal);
        return aDTO(personal, "El empleado fue dado de baja y ya no puede iniciar sesión.");
    }

    /** POST: revierte la baja lógica. */
    @Transactional
    public EstadoEmpleadoDTO reactivar(int empleadoId) {
        Personal personal = buscar(empleadoId);
        if (!personal.isBaja()) {
            throw new EmpleadoApiException(HttpStatus.CONFLICT, "El empleado ya está activo.");
        }
        personal.setBaja(false);
        personal.getUser().setEnabled(true);
        personalRepository.save(personal);
        return aDTO(personal, "El empleado fue reactivado y puede volver a iniciar sesión.");
    }

    private Personal buscar(int id) {
        return personalRepository.findById(id).orElseThrow(() ->
                new EmpleadoApiException(HttpStatus.NOT_FOUND, "No existe un empleado con ID " + id + "."));
    }

    private EstadoEmpleadoDTO aDTO(Personal p, String mensaje) {
        return new EstadoEmpleadoDTO(p.getId(), p.getApellido() + ", " + p.getNombre(), p.isBaja(), mensaje);
    }

    private EstadoFestival estadoDe(Festival festival, LocalDate hoy) {
        if (festival.estaActivo(hoy)) {
            return EstadoFestival.EN_CURSO;
        }
        return hoy.isBefore(festival.getFechaInicio()) ? EstadoFestival.PROXIMO : EstadoFestival.FINALIZADO;
    }

    /** Minúsculas y sin tildes, para que "asado" encuentre "Festival del Asado" y "ceréal" a "cereal". */
    private String normalizar(String texto) {
        return Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
}
