package com.mx.Libros.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;
import org.springframework.ws.soap.client.core.SoapActionCallback;

import com.mx.Libros.Entity.IsbnValidationRequest;
import com.mx.Libros.Entity.IsbnValidationResponse;

@Service
public class IsbnService extends WebServiceGatewaySupport{
	
	 @Autowired
	    private WebServiceTemplate webServiceTemplate;

	    private static final String SOAP_ACTION_10 = "http://webservices.daehosting.com/ISBN/IsValidISBN10";
	    private static final String SOAP_ACTION_13 = "http://webservices.daehosting.com/ISBN/IsValidISBN13";

	    public boolean validarIsbn(String isbn) {
	        if (isbn == null || isbn.trim().isEmpty()) {
	            return false;
	        }

	        String isbnLimpio = isbn.replaceAll("-", "").trim();
	        
	        try {
	            if (isbnLimpio.length() == 10) {
	                return validarIsbn10(isbnLimpio);
	            } else if (isbnLimpio.length() == 13) {
	                return validarIsbn13(isbnLimpio);
	            } else {
	                return false;
	            }
	        } catch (Exception e) {
	            System.err.println("Error llamando servicio SOAP ISBN: " + e.getMessage());
	            return validarIsbnBasico(isbnLimpio);
	        }
	    }

	    private boolean validarIsbn10(String isbn) {
	        try {
	            IsbnValidationRequest request = new IsbnValidationRequest(isbn);
	            
	            IsbnValidationResponse response = (IsbnValidationResponse) webServiceTemplate
	                .marshalSendAndReceive("https://webservices.daehosting.com/services/ISBNService.wso",
	                    request,
	                    new SoapActionCallback(SOAP_ACTION_10));
	            
	            return response != null && response.isValid();
	        } catch (Exception e) {
	            System.err.println("Error validando ISBN-10: " + e.getMessage());
	            return validarIsbn10Basico(isbn);
	        }
	    }

	    private boolean validarIsbn13(String isbn) {
	        try {
	            IsbnValidationRequest request = new IsbnValidationRequest(isbn);
	            
	            IsbnValidationResponse response = (IsbnValidationResponse) webServiceTemplate
	                .marshalSendAndReceive("https://webservices.daehosting.com/services/ISBNService.wso",
	                    request,
	                    new SoapActionCallback(SOAP_ACTION_13));
	            
	            return response != null && response.isValid();
	        } catch (Exception e) {
	            System.err.println("Error validando ISBN-13: " + e.getMessage());
	            return validarIsbn13Basico(isbn);
	        }
	    }

	    // Métodos de validación básica como fallback
	    private boolean validarIsbnBasico(String isbn) {
	        String isbnLimpio = isbn.replaceAll("-", "").trim();
	        return isbnLimpio.length() == 10 || isbnLimpio.length() == 13;
	    }

	    private boolean validarIsbn10Basico(String isbn) {
	        try {
	            if (!isbn.matches("[0-9]{9}[0-9X]")) {
	                return false;
	            }
	            
	            int suma = 0;
	            for (int i = 0; i < 9; i++) {
	                int digito = Character.getNumericValue(isbn.charAt(i));
	                suma += (digito * (10 - i));
	            }
	            
	            char ultimoChar = isbn.charAt(9);
	            int ultimoDigito = (ultimoChar == 'X' || ultimoChar == 'x') ? 10 : Character.getNumericValue(ultimoChar);
	            
	            suma += ultimoDigito;
	            return suma % 11 == 0;
	        } catch (Exception e) {
	            return false;
	        }
	    }

	    private boolean validarIsbn13Basico(String isbn) {
	        try {
	            if (!isbn.matches("[0-9]{13}")) {
	                return false;
	            }
	            
	            int suma = 0;
	            for (int i = 0; i < 12; i++) {
	                int digito = Character.getNumericValue(isbn.charAt(i));
	                suma += (digito * ((i % 2 == 0) ? 1 : 3));
	            }
	            
	            int checksum = 10 - (suma % 10);
	            if (checksum == 10) checksum = 0;
	            
	            return checksum == Character.getNumericValue(isbn.charAt(12));
	        } catch (Exception e) {
	            return false;
	        }
	    }
	
}
