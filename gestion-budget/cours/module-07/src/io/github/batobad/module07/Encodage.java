package io.github.batobad.module07;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class Encodage {

    void main() throws IOException {
        IO.println("Encodage par défaut : " + Charset.defaultCharset());

        Path fichier = Files.createTempFile("materiel", ".txt");
        Files.writeString(fichier, "Matériel");

        IO.println("Bon encodage : " + Files.readString(fichier));
        IO.println("Mauvais encodage : " + Files.readString(fichier, StandardCharsets.ISO_8859_1));

        Files.delete(fichier);
    }
}
