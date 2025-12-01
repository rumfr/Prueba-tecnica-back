package com.mx.Libros.Entity;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlRootElement(name = "IsValidISBN10", namespace = "http://webservices.daehosting.com/ISBN")
@XmlAccessorType(XmlAccessType.FIELD)
public class Isbn10ValidationRequest {

    @XmlElement(name = "sISBN", namespace = "http://webservices.daehosting.com/ISBN")
    private String sISBN;

}
