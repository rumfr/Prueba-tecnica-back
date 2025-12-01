package com.mx.Libros.Entity;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Setter;



@Setter
@AllArgsConstructor
@NoArgsConstructor
@XmlRootElement(name = "IsValidISBN13", namespace = "http://webservices.daehosting.com/ISBN")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {"isbn"})
public class IsbnValidationRequest {

    @XmlElement(name = "sISBN", namespace = "http://webservices.daehosting.com/ISBN")
    private String sISBN;

   

}
