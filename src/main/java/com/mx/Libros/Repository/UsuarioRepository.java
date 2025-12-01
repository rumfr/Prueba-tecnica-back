package com.mx.Libros.Repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mx.Libros.Entity.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID>{

	Optional<Usuario> findByUsername(String username);
    boolean existsByUsername(String username);
}
