package com.mx.Libros.Entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Autor {

	@Id
	@GeneratedValue
	private UUID id;
	
	@NotBlank(message = "El nombre no puede estar vacío")
    @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
    @Column(nullable = false, length = 100)
    private String nombre;

	public Autor(
			@NotBlank(message = "El nombre no puede estar vacío") @Size(max = 100, message = "El nombre no puede exceder 100 caracteres") String nombre) {
		this.nombre = nombre;
	}
	
	
}
