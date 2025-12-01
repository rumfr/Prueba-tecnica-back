package com.mx.Libros.Entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

@Entity
@Table
@Data
@AllArgsConstructor
public class Libro {

	 	public Libro(String titulo2, String isbn2, Autor autor2) {
		// TODO Auto-generated constructor stub
	}

		@Id
	    @GeneratedValue
	    private UUID id;
	    
	    @NotBlank(message = "El título no puede estar vacío")
	    @Size(max = 200, message = "El título no puede exceder 200 caracteres")
	    @Column(nullable = false, length = 200)
	    private String titulo;
	    
	    @NotBlank(message = "El ISBN no puede estar vacío")
	    @Size(max = 20, message = "El ISBN no puede exceder 20 caracteres")
	    @Column(nullable = false, unique = true, length = 20)
	    private String isbn;
	    
	    @Column(length = 500)
	    private String portadaUrl;
	    
	    @ManyToOne(fetch = FetchType.EAGER)
	    @JoinColumn(name = "autor_id", nullable = false)
	    private Autor autor;
}
