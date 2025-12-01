package com.mx.Libros.Controller;

import java.util.List;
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
import org.springframework.web.multipart.MultipartFile;

import com.mx.Libros.Entity.Libro;
import com.mx.Libros.Service.LibroService;

import io.swagger.v3.oas.annotations.parameters.RequestBody;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/Libros")

public class LibroController {

    @Autowired
    private LibroService libroService;

    @GetMapping
    public ResponseEntity<Page<Libro>> getAllLibros(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "titulo") String sortBy,
            @RequestParam(required = false) String busqueda) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));
        Page<Libro> libros = libroService.findAll(pageable, busqueda);
        return ResponseEntity.ok(libros);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Libro> getLibroById(@PathVariable UUID id) {
        return libroService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Libro> createLibro(@Valid @RequestBody Libro libro) {
        try {
            // Validar ISBN antes de crear
            if (!libroService.validarIsbn(libro.getIsbn())) {
                return ResponseEntity.badRequest().build();
            }
            
            // Verificar si ya existe un libro con el mismo ISBN
            if (libroService.existsByIsbn(libro.getIsbn())) {
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }
            
            Libro libroCreado = libroService.save(libro);
            return new ResponseEntity<>(libroCreado, HttpStatus.CREATED);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Libro> updateLibro(@PathVariable UUID id, @RequestBody Libro libroDetails) {
        try {
            Libro libroActualizado = libroService.update(id, libroDetails);
            return ResponseEntity.ok(libroActualizado);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLibro(@PathVariable UUID id) {
        try {
            libroService.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/validacion/{isbn}")
    public ResponseEntity<Boolean> validarIsbn(@PathVariable String isbn) {
        boolean isValid = libroService.validarIsbn(isbn);
        return ResponseEntity.ok(isValid);
    }

    @PostMapping("/masivo")
    public ResponseEntity<List<Libro>> cargaMasiva(@RequestParam("archivo") MultipartFile archivo) {
        try {
            if (archivo.isEmpty() || !archivo.getContentType().equals("text/csv")) {
                return ResponseEntity.badRequest().build();
            }
            
            List<Libro> librosCreados = libroService.cargaMasiva(archivo);
            return new ResponseEntity<>(librosCreados, HttpStatus.CREATED);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}