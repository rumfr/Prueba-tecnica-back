package com.mx.Libros.Service;


import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.mx.Libros.Entity.Autor;
import com.mx.Libros.Entity.Libro;
import com.mx.Libros.Repository.AutorRepository;
import com.mx.Libros.Repository.LibroRepository;
import com.mx.Libros.Util.Normalizador;

import jakarta.transaction.Transactional;



@Service
public class LibroService {

    @Autowired
    private LibroRepository libroRepository;

    @Autowired
    private AutorRepository autorRepository;

    @Autowired
    private Normalizador normalizador;

    @Autowired
    private IsbnService isbnService;

    @Autowired
    private PortadaService portadaService;

    // Si necesitas usar AutorService (para la carga masiva mejorada)
    @Autowired
    private AutorService autorService;

    public Page<Libro> findAll(Pageable pageable, String busqueda) {
        if (busqueda != null && !busqueda.trim().isEmpty()) {
            return libroRepository.buscarPorTituloOAutor(busqueda, pageable);
        }
        return libroRepository.findAll(pageable);
    }

    public Optional<Libro> findById(UUID id) {
        return libroRepository.findById(id);
    }

    public Optional<Libro> findByIsbn(String isbn) {
        return libroRepository.findByIsbn(isbn);
    }

    public boolean existsByIsbn(String isbn) {
        return libroRepository.existsByIsbn(isbn);
    }

    @Transactional
    public Libro save(Libro libro) {
        // Normalizar título
        libro.setTitulo(normalizador.normalizarTexto(libro.getTitulo()));
        
        // Obtener URL de portada automáticamente
        String portadaUrl = portadaService.obtenerPortada(libro.getIsbn());
        libro.setPortadaUrl(portadaUrl);
        
        return libroRepository.save(libro);
    }

    @Transactional
    public Libro update(UUID id, Libro libroDetails) {
        return libroRepository.findById(id).map(libro -> {
            if (libroDetails.getTitulo() != null) {
                libro.setTitulo(normalizador.normalizarTexto(libroDetails.getTitulo()));
            }
            if (libroDetails.getIsbn() != null) {
                libro.setIsbn(libroDetails.getIsbn());
                // Actualizar portada si cambió el ISBN
                String nuevaPortadaUrl = portadaService.obtenerPortada(libroDetails.getIsbn());
                libro.setPortadaUrl(nuevaPortadaUrl);
            }
            if (libroDetails.getAutor() != null) {
                libro.setAutor(libroDetails.getAutor());
            }
            if (libroDetails.getPortadaUrl() != null) {
                libro.setPortadaUrl(libroDetails.getPortadaUrl());
            }
            return libroRepository.save(libro);
        }).orElseThrow(() -> new RuntimeException("Libro no encontrado con ID: " + id));
    }

    @Transactional
    public void deleteById(UUID id) {
        if (!libroRepository.existsById(id)) {
            throw new RuntimeException("Libro no encontrado con ID: " + id);
        }
        libroRepository.deleteById(id);
    }

    public boolean validarIsbn(String isbn) {
        return isbnService.validarIsbn(isbn);
    }

    @Transactional
    public List<Libro> cargaMasiva(MultipartFile archivo) {
        List<Libro> librosGuardados = new ArrayList();
        
        try (BufferedReader br = new BufferedReader(new InputStreamReader(archivo.getInputStream()))) {
            String linea;
            boolean primeraLinea = true;
            
            while ((linea = br.readLine()) != null) {
                // Saltar cabecera si existe
                if (primeraLinea) {
                    primeraLinea = false;
                    if (linea.toLowerCase().contains("titulo") || linea.toLowerCase().contains("isbn")) {
                        continue; // Saltar línea de cabecera
                    }
                }
                
                String[] datos = linea.split(",");
                if (datos.length >= 3) {
                    String titulo = normalizador.normalizarTexto(datos[0].trim());
                    String isbn = datos[1].trim();
                    String autorNombre = normalizador.normalizarTexto(datos[2].trim());
                    
                    // Validar ISBN antes de procesar
                    if (!isbnService.validarIsbn(isbn)) {
                        System.err.println("ISBN inválido, saltando línea: " + isbn);
                        continue;
                    }
                    
                    // Verificar si el libro ya existe por ISBN
                    if (libroRepository.existsByIsbn(isbn)) {
                        System.err.println("Libro con ISBN ya existe, saltando: " + isbn);
                        continue;
                    }
                    
                    // Buscar autor existente
                    Autor autor = autorService.findByNombreExacto(autorNombre);
                    
                    // Crear libro
                    Libro libro = new Libro(titulo, isbn, autor);
                    String portadaUrl = portadaService.obtenerPortada(isbn);
                    libro.setPortadaUrl(portadaUrl);
                    
                    librosGuardados.add(libroRepository.save(libro));
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Error en carga masiva: " + e.getMessage(), e);
        }
        
        return librosGuardados;
    }

    public Optional<Libro> findByAutorId(UUID autorId) {
        return libroRepository.findById(autorId);
    }

    public long count() {
        return libroRepository.count();
    }
}
