package com.mx.Libros.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.mx.Libros.Entity.Autor;
import com.mx.Libros.Repository.AutorRepository;
import com.mx.Libros.Util.Normalizador;


@ExtendWith(MockitoExtension.class)
public class AutorServiceSpringBootTest {
    @Mock
    private AutorRepository autorRepository;

    @Mock
    private Normalizador normalizador;

    @InjectMocks
    private AutorService autorService;

    private Autor autor;
    private UUID autorId;

    @BeforeEach
    void setUp() {
        autorId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        autor = new Autor("GABRIEL GARCIA MARQUEZ");
        autor.setId(autorId);
    }

    @Test
    void testFindAllAutores() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        List<Autor> autores = Arrays.asList(autor);
        Page<Autor> page = new PageImpl<>(autores, pageable, autores.size());
        
        when(autorRepository.findAll(pageable)).thenReturn(page);

        // Act
        Page<Autor> result = autorService.findAll(pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(autor, result.getContent().get(0));
        verify(autorRepository, times(1)).findAll(pageable);
    }

    @Test
    void testFindAutorById() {
        // Arrange
        when(autorRepository.findById(autorId)).thenReturn(Optional.of(autor));

        // Act
        Optional<Autor> result = autorService.findById(autorId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(autor, result.get());
        verify(autorRepository, times(1)).findById(autorId);
    }

    @Test
    void testFindAutorByIdNotFound() {
        // Arrange
        when(autorRepository.findById(autorId)).thenReturn(Optional.empty());

        // Act
        Optional<Autor> result = autorService.findById(autorId);

        // Assert
        assertFalse(result.isPresent());
        verify(autorRepository, times(1)).findById(autorId);
    }

    @Test
    void testCreateAutor() {
        // Arrange
        Autor autorToSave = new Autor("gabriel garcia marquez");
        Autor autorSaved = new Autor("GABRIEL GARCIA MARQUEZ");
        autorSaved.setId(autorId);
        
        when(normalizador.normalizarTexto("gabriel garcia marquez")).thenReturn("GABRIEL GARCIA MARQUEZ");
        when(autorRepository.save(autorToSave)).thenReturn(autorSaved);

        // Act
        Autor result = autorService.save(autorToSave);

        // Assert
        assertNotNull(result);
        assertEquals(autorId, result.getId());
        assertEquals("GABRIEL GARCIA MARQUEZ", result.getNombre());
        verify(normalizador, times(1)).normalizarTexto("gabriel garcia marquez");
        verify(autorRepository, times(1)).save(autorToSave);
    }

    @Test
    void testUpdateAutor() {
        // Arrange
        Autor autorDetails = new Autor("jorge luis borges");
        Autor autorExistente = new Autor("GABRIEL GARCIA MARQUEZ");
        autorExistente.setId(autorId);
        
        when(autorRepository.findById(autorId)).thenReturn(Optional.of(autorExistente));
        when(normalizador.normalizarTexto("jorge luis borges")).thenReturn("JORGE LUIS BORGES");
        when(autorRepository.save(autorExistente)).thenReturn(autorExistente);

        // Act
        Autor result = autorService.update(autorId, autorDetails);

        // Assert
        assertNotNull(result);
        assertEquals("JORGE LUIS BORGES", result.getNombre());
        verify(autorRepository, times(1)).findById(autorId);
        verify(normalizador, times(1)).normalizarTexto("jorge luis borges");
        verify(autorRepository, times(1)).save(autorExistente);
    }

    @Test
    void testUpdateAutorNotFound() {
        // Arrange
        Autor autorDetails = new Autor("jorge luis borges");
        when(autorRepository.findById(autorId)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> autorService.update(autorId, autorDetails));
        
        assertTrue(exception.getMessage().contains("no encontrado"));
        verify(autorRepository, times(1)).findById(autorId);
        verify(autorRepository, never()).save(any(Autor.class));
    }

    @Test
    void testDeleteAutor() {
        // Arrange
        when(autorRepository.findById(autorId)).thenReturn(Optional.of(autor));
        doNothing().when(autorRepository).deleteById(autorId);

        // Act
        autorService.deleteById(autorId);

        // Assert
        verify(autorRepository, times(1)).findById(autorId);
        verify(autorRepository, times(1)).deleteById(autorId);
    }

    @Test
    void testDeleteAutorNotFound() {
        // Arrange
        when(autorRepository.findById(autorId)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> autorService.deleteById(autorId));
        
        assertTrue(exception.getMessage().contains("no encontrado"));
        verify(autorRepository, times(1)).findById(autorId);
        verify(autorRepository, never()).deleteById(autorId);
    }

    @Test
    void testFindByNombreContaining() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        String nombre = "gabriel";
        String nombreNormalizado = "GABRIEL GARCIA MARQUEZ";
        List<Autor> autores = Arrays.asList(autor);
        Page<Autor> page = new PageImpl<>(autores, pageable, autores.size());
        
        when(normalizador.normalizarTexto(nombre)).thenReturn(nombreNormalizado);
        when(autorRepository.findByNombreContainingIgnoreCase(nombreNormalizado, pageable)).thenReturn(page);

        // Act
        Page<Autor> result = autorService.findByNombreContaining(nombre, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(normalizador, times(1)).normalizarTexto(nombre);
        verify(autorRepository, times(1)).findByNombreContainingIgnoreCase(nombreNormalizado, pageable);
    }

    @Test
    void testFindByNombreExacto() {
        // Arrange
        String nombre = "gabriel garcia marquez";
        String nombreNormalizado = "GABRIEL GARCIA MARQUEZ";
        
        when(normalizador.normalizarTexto(nombre)).thenReturn(nombreNormalizado);
        when(autorRepository.findByNombre(nombreNormalizado)).thenReturn(autor);

        // Act
        Autor result = autorService.findByNombreExacto(nombre);

        // Assert
        assertNotNull(result);
        assertEquals(autor, result);
        verify(normalizador, times(1)).normalizarTexto(nombre);
        verify(autorRepository, times(1)).findByNombre(nombreNormalizado);
    }

    @Test
    void testExistsById() {
        // Arrange
        when(autorRepository.existsById(autorId)).thenReturn(true);

        // Act
        boolean result = autorService.existsById(autorId);

        // Assert
        assertTrue(result);
        verify(autorRepository, times(1)).existsById(autorId);
    }}
