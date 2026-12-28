package io.github.batobad.module10.moderne;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class Empreinte {

    void main() {
        byte[] octets = "D001".getBytes(StandardCharsets.UTF_8);
        IO.println(Base64.getEncoder().encodeToString(octets));
    }
}
