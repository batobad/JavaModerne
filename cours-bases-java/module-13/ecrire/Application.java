import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

public class Application {

    public static void main(String[] args) throws IOException {
        Path fichier = Paths.get("journal.txt");

        try (BufferedWriter sortie = Files.newBufferedWriter(fichier, StandardCharsets.UTF_8)) {
            sortie.write("Écrans;1500.50");
            sortie.newLine();
        }

        try (BufferedWriter sortie = Files.newBufferedWriter(fichier, StandardCharsets.UTF_8,
                StandardOpenOption.APPEND)) {
            sortie.write("Brochures;780.25");
            sortie.newLine();
        }

        System.out.println("Taille : " + Files.size(fichier) + " octets");
    }
}
