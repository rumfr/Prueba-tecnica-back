package com.mx.Libros.Service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.mx.Libros.Controller.AutorController;
import com.mx.Libros.Entity.Autor;

@WebMvcTest(AutorController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AutorControllerTest {


    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AutorService autorService;

    @Autowired
    private ObjectMapper objectMapper;

    private Autor autor;
    private UUID autorId;

    @BeforeEach
    void setUp() {
        autorId = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        autor = new Autor("GABRIEL GARCIA MARQUEZ");
        autor.setId(autorId);
    }

    @Test
    void testGetAllAutores() throws Exception {
        // Arrange
        PageRequest pageable = PageRequest.of(0, 10);
        List<Autor> autores = Arrays.asList(autor);
        Page<Autor> page = new PageImpl<>(autores, pageable, autores.size());
        
        when(autorService.findAll(any(PageRequest.class))).thenReturn(page);

        // Act & Assert
        mockMvc.perform(get("/api/autores")
                .param("page", "0")
                .param("size", "10")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void testGetAutorById() throws Exception {
        // Arrange
        when(autorService.findById(autorId)).thenReturn(Optional.of(autor));

        // Act & Assert
        mockMvc.perform(get("/api/autores/{id}", autorId) 
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(autorId.toString())))
                .andExpect(jsonPath("$.nombre", is("GABRIEL GARCIA MARQUEZ")));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void testGetAutorByIdNotFound() throws Exception {
        // Arrange
        when(autorService.findById(autorId)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/api/autores/{id}", autorId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void testCreateAutor() throws Exception {
        // Arrange
        Autor autorToCreate = new Autor("Gabriel Garcia Marquez");
        when(autorService.save(any(Autor.class))).thenReturn(autor);

        // Act & Assert
        mockMvc.perform(post("/api/autores")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(autorToCreate)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(autorId.toString())))
                .andExpect(jsonPath("$.nombre", is("GABRIEL GARCIA MARQUEZ")));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void testCreateAutorValidationError() throws Exception {
        // Arrange
        Autor autorInvalid = new Autor(""); // Nombre vacío

        // Act & Assert
        mockMvc.perform(post("/api/autores")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(autorInvalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void testUpdateAutor() throws Exception {
        // Arrange
        Autor autorDetails = new Autor("Jorge Luis Borges");
        Autor autorUpdated = new Autor("JORGE LUIS BORGES");
        autorUpdated.setId(autorId);
        
        when(autorService.update(eq(autorId), any(Autor.class))).thenReturn(autorUpdated);

        // Act & Assert
        mockMvc.perform(patch("/api/autores/{id}", autorId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(autorDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(autorId.toString())))
                .andExpect(jsonPath("$.nombre", is("JORGE LUIS BORGES")));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void testUpdateAutorNotFound() throws Exception {
        // Arrange
        Autor autorDetails = new Autor("Jorge Luis Borges");
        when(autorService.update(eq(autorId), any(Autor.class)))
                .thenThrow(new RuntimeException("Autor no encontrado"));

        // Act & Assert
        mockMvc.perform(patch("/api/autores/{id}", autorId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(autorDetails)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void testDeleteAutor() throws Exception {
        // Arrange
        doNothing().when(autorService).deleteById(autorId);

        // Act & Assert
        mockMvc.perform(delete("/api/autores/{id}", autorId))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void testDeleteAutorNotFound() throws Exception {
        // Arrange
        doThrow(new RuntimeException("Autor no encontrado"))
                .when(autorService).deleteById(autorId);

        // Act & Assert
        mockMvc.perform(delete("/api/autores/{id}", autorId))
                .andExpect(status().isNotFound());
    }
}
