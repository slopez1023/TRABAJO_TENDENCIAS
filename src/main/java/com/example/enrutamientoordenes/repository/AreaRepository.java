package com.example.enrutamientoordenes.repository;

import com.example.enrutamientoordenes.model.entity.Area;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AreaRepository extends JpaRepository<Area, Long> {

    Optional<Area> findByNombre(String nombre);

    List<Area> findByActivaTrue();

    boolean existsByNombre(String nombre);
}