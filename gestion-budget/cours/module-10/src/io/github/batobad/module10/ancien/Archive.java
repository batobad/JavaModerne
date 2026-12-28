package io.github.batobad.module10.ancien;

import javax.xml.bind.DatatypeConverter;

public class Archive {

    public static void main(String[] args) {
        byte[] code = DatatypeConverter.parseHexBinary("44303031");
        Integer taille = new Integer(code.length);
        System.out.println(new String(code) + " : " + taille + " octets");
    }
}
