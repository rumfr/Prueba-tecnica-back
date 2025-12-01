package com.mx.Libros.Controller;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mx.Libros.Entity.Autor;
import com.mx.Libros.Service.AutorService;

import io.swagger.v3.oas.annotations.parameters.RequestBody;
import jakarta.validation.Valid;

@RestController
@RequestMapping(path="/api/autores")
public class AutorController {

    @Autowired
    private AutorService autorService;

    @GetMapping
    public ResponseEntity<Page<Autor>> getAllAutores(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "nombre") String sortBy,
            @RequestParam(required = false) String nombre) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        
        Page<Autor> autores;
        if (nombre != null && !nombre.trim().isEmpty()) {
            autores = autorService.findByNombreContaining(nombre, pageable);
        } else {
            autores = autorService.findAll(pageable);
        }
        
        return ResponseEntity.ok(autores);
    }

    @PostMapping
    public ResponseEntity<Autor> createAutor(@Valid @RequestBody Autor autor) {
        try {
            Autor autorCreado = autorService.save(autor);
            return new ResponseEntity<>(autorCreado, HttpStatus.CREATED);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Autor> updateAutor(@PathVariable UUID id, @RequestBody Autor autorDetails) {
        try {
            Autor autorActualizado = autorService.update(id, autorDetails);
            return ResponseEntity.ok(autorActualizado);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAutor(@PathVariable UUID id) {
        try {
            autorService.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
