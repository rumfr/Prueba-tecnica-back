package com.mx.Libros.Repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mx.Libros.Entity.Libro;

public interface LibroRepository extends JpaRepository<Libro, UUID>{
	
	Page<Libro> findAll(Pageable pageable);
    
    @Query("SELECT l FROM Libro l WHERE " +
           "LOWER(l.titulo) LIKE LOWER(CONCAT('%', :busqueda, '%')) OR " +
           "LOWER(l.autor.nombre) LIKE LOWER(CONCAT('%', :busqueda, '%'))")
    Page<Libro> buscarPorTituloOAutor(@Param("busqueda") String busqueda, Pageable pageable);
    
    Optional<Libro> findByIsbn(String isbn);
    boolean existsByIsbn(String isbn);

}
