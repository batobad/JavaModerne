package io.github.batobad.module10.ancien;

import java.nio.charset.StandardCharsets;
import javax.xml.bind.DatatypeConverter;

public class Empreinte {

    public static void main(String[] args) {
        byte[] octets = "D001".getBytes(StandardCharsets.UTF_8);
        System.out.println(DatatypeConverter.printBase64Binary(octets));
    }
}
