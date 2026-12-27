package io.github.batobad.module07;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Fichiers {

    void main() throws IOException {
        Path fichier = Files.createTempFile("depenses", ".txt");

        Files.writeString(fichier, "Ordinateurs;4800\nÉcrans;1500\n");
        String contenu = Files.readString(fichier);
        IO.print(contenu);
        IO.println("Nombre de lignes : " + contenu.lines().count());

        Files.delete(fichier);
    }
}
