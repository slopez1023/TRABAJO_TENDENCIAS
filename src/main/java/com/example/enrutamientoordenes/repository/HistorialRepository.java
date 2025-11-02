package com.example.enrutamientoordenes.repository;

import com.example.enrutamientoordenes.model.entity.Historial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface HistorialRepository extends JpaRepository<Historial, Long> {

    List<Historial> findByOrdenIdOrderByTimestampAsc(Long ordenId);

    List<Historial> findByAreaId(Long areaId);

    List<Historial> findByActorId(Long actorId);

    List<Historial> findByEvento(String evento);

    List<Historial> findByTimestampBetween(LocalDateTime inicio, LocalDateTime fin);

    @Query("SELECT h FROM Historial h WHERE h.orden.id = :ordenId ORDER BY h.timestamp DESC")
    List<Historial> findHistorialCompleto(Long ordenId);
}
