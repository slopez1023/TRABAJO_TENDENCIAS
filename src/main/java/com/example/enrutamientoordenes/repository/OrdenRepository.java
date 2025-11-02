package com.example.enrutamientoordenes.repository;

import com.example.enrutamientoordenes.model.entity.Orden;
import com.example.enrutamientoordenes.model.enums.EstadoGlobal;
import com.example.enrutamientoordenes.model.enums.PrioridadOrden;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrdenRepository extends JpaRepository<Orden, Long> {

    List<Orden> findByEstadoGlobal(EstadoGlobal estadoGlobal);

    List<Orden> findByPrioridad(PrioridadOrden prioridad);

    List<Orden> findByCreadorId(Long creadorId);

    List<Orden> findByCreadaEnBetween(LocalDateTime inicio, LocalDateTime fin);

    @Query("SELECT o FROM Orden o WHERE o.estadoGlobal NOT IN ('COMPLETADA', 'CERRADA') ORDER BY o.creadaEn DESC")
    List<Orden> findOrdenesActivas();

    @Query("SELECT o FROM Orden o WHERE o.estadoGlobal = 'NUEVA' ORDER BY o.prioridad DESC, o.creadaEn ASC")
    List<Orden> findOrdenesNuevasPorPrioridad();
}