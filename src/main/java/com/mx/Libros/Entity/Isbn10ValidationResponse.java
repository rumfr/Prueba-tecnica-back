package com.mx.Libros.Entity;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlRootElement(name = "IsValidISBN10Response", namespace = "http://webservices.daehosting.com/ISBN")
@XmlAccessorType(XmlAccessType.FIELD)
public class Isbn10ValidationResponse {

	@XmlElement(name = "IsValidISBN10Result", namespace = "http://webservices.daehosting.com/ISBN")
    private boolean isValid;
}
