package com.example.enrutamientoordenes.repository;

import com.example.enrutamientoordenes.model.entity.OrdenArea;
import com.example.enrutamientoordenes.model.enums.EstadoParcial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrdenAreaRepository extends JpaRepository<OrdenArea, Long> {

    List<OrdenArea> findByOrdenId(Long ordenId);

    List<OrdenArea> findByAreaId(Long areaId);

    List<OrdenArea> findByAsignadoAId(Long usuarioId);

    List<OrdenArea> findByEstadoParcial(EstadoParcial estadoParcial);

    Optional<OrdenArea> findByOrdenIdAndAreaId(Long ordenId, Long areaId);

    @Query("SELECT oa FROM OrdenArea oa WHERE oa.estadoParcial IN ('EN_PROGRESO', 'PENDIENTE') " +
            "AND oa.iniciadaEn IS NOT NULL " +
            "ORDER BY oa.iniciadaEn ASC")
    List<OrdenArea> findOrdenesEnProcesoOPendientes();

    @Query("SELECT oa FROM OrdenArea oa WHERE oa.asignadoA.id = :agenteId " +
            "AND oa.estadoParcial NOT IN ('COMPLETADA', 'CERRADA_SIN_SOLUCION')")
    List<OrdenArea> findOrdenesActivasPorAgente(@Param("agenteId") Long agenteId);
    @Query("SELECT DISTINCT oa.orden FROM OrdenArea oa")
    List<com.example.enrutamientoordenes.model.entity.Orden> findDistinctOrdenes();

}