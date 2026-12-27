package io.github.batobad.module07;

public class Textes {

    void main() {
        String saisie = """
                  Ordinateurs

                  Salon
                Écrans
                """;

        IO.println("Ligne vide ? " + "   ".isBlank());
        IO.println("Nettoyé : [" + "  Salon  ".strip() + "]");
        IO.println("=".repeat(20));

        saisie.lines()
                .filter(ligne -> !ligne.isBlank())
                .map(String::strip)
                .forEach(IO::println);
    }
}
