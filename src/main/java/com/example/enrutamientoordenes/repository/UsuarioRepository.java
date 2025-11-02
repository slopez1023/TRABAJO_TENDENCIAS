package com.example.enrutamientoordenes.repository;

import com.example.enrutamientoordenes.model.entity.Usuario;
import com.example.enrutamientoordenes.model.enums.RolUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    List<Usuario> findByRol(RolUsuario rol);

    List<Usuario> findByAreaId(Long areaId);

    List<Usuario> findByActivoTrue();

    boolean existsByEmail(String email);
}