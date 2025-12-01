package com.mx.Libros.Service;

import org.springframework.stereotype.Service;

@Service
public class PortadaService {
	
	 public String obtenerPortada(String isbn) {
	        
	        if (isbn == null || isbn.trim().isEmpty()) {
	            return null;
	        }
	        
	        // Simular una URL de portada basada en el ISBN
	        return "https://ejemplo.com/portadas/" + isbn + ".jpg";
	    }
}
