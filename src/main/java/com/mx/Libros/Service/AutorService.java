package com.mx.Libros.Service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.mx.Libros.Entity.Autor;
import com.mx.Libros.Repository.AutorRepository;
import com.mx.Libros.Util.Normalizador;

import jakarta.transaction.Transactional;

@Service
public class AutorService {

		@Autowired
		private AutorRepository autorRepository;
		@Autowired
		private Normalizador normalizador;

	    public AutorService(AutorRepository autorRepository, Normalizador normalizador) {
	        this.autorRepository = autorRepository;
	        this.normalizador = normalizador;
	    }

	    public Page<Autor> findAll(Pageable pageable) {
	        return autorRepository.findAll(pageable);
	    }

	    public Optional<Autor> findById(UUID id) {
	        return autorRepository.findById(id);
	    }

	    public Page<Autor> findByNombreContaining(String nombre, Pageable pageable) {
	        String nombreNormalizado = normalizador.normalizarTexto(nombre);
	        return autorRepository.findByNombreContainingIgnoreCase(nombreNormalizado, pageable);
	    }

	    @Transactional
	    public Autor save(Autor autor) {
	        autor.setNombre(normalizador.normalizarTexto(autor.getNombre()));
	        return autorRepository.save(autor);
	    }

	    @Transactional
	    public Autor update(UUID id, Autor autorDetails) {
	        return autorRepository.findById(id).map(autor -> {
	            if (autorDetails.getNombre() != null) {
	                autor.setNombre(normalizador.normalizarTexto(autorDetails.getNombre()));
	            }
	            return autorRepository.save(autor);
	        }).orElseThrow(() -> new RuntimeException("Autor no encontrado con ID: " + id));
	    }

	    @Transactional
	    public void deleteById(UUID id) {
	        Autor autor = autorRepository.findById(id)
	                .orElseThrow(() -> new RuntimeException("Autor no encontrado con ID: " + id));
	        autorRepository.deleteById(id);
	    }

	    public boolean existsById(UUID id) {
	        return autorRepository.existsById(id);
	    }

	    public Autor findByNombreExacto(String nombre) {
	        String nombreNormalizado = normalizador.normalizarTexto(nombre);
	        return autorRepository.findByNombre(nombreNormalizado);
	    }
}
