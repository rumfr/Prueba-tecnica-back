package com.mx.Libros.Util;

import org.springframework.stereotype.Component;
import java.text.Normalizer;

@Component
public class Normalizador {

	 public String normalizarTexto(String texto) {
	        if (texto == null) return null;
	        
	        texto = Normalizer.normalize(texto, Normalizer.Form.NFD)
	                .replaceAll("[^\\p{ASCII}]", "");
	        texto = texto.toUpperCase();
	        texto = texto.replaceAll("\\s+", " ").trim();
	        texto = texto.replaceAll("\\d", "");
	        
	        return texto;
	    }
}
