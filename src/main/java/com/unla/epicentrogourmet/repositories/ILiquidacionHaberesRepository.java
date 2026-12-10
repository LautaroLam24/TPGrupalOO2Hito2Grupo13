
package com.unla.epicentrogourmet.repositories;

import com.unla.epicentrogourmet.entities.LiquidacionHaberes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ILiquidacionHaberesRepository
        extends JpaRepository<LiquidacionHaberes, Long> {

    List<LiquidacionHaberes> findByPersonalUserUsernameOrderByPeriodoDesc(
            String username
    );

    Optional<LiquidacionHaberes> findByIdAndPersonalUserUsername(
            Long id,
            String username
    );

    Optional<LiquidacionHaberes> findByPersonalIdAndFestivalIdAndPeriodo(
            int personalId,
            int festivalId,
            String periodo
    );

    @Query("select l from LiquidacionHaberes l " +
            "where exists (" +
            "   select u from UnidadDeVenta u join u.staff p " +
            "   where u.responsable.username = :username " +
            "     and p.id = l.personal.id " +
            "     and exists (" +
            "         select f from Festival f join f.unidades fu " +
            "         where f.id = l.festival.id and fu.id = u.id" +
            "     )" +
            ") " +
            "and (:empleadoId is null or l.personal.id = :empleadoId) " +
            "and (:festivalId is null or l.festival.id = :festivalId) " +
            "and (:periodo is null or l.periodo = :periodo) " +
            "order by l.periodo desc, l.fechaEnvio desc")

    List<LiquidacionHaberes> buscarParaResponsable(
            @Param("username") String username,
            @Param("empleadoId") Integer empleadoId,
            @Param("festivalId") Integer festivalId,
            @Param("periodo") String periodo
    );
}
