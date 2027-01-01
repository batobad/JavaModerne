import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Application {

    public static void main(String[] args) throws IOException {
        Path fichier = Paths.get("depenses.csv");

        try (BufferedReader lecteur = Files.newBufferedReader(fichier, StandardCharsets.UTF_8)) {
            String ligne = lecteur.readLine();
            while (ligne != null) {
                String[] morceaux = ligne.split(";");
                System.out.println(morceaux[1] + " : " + morceaux[3]);
                ligne = lecteur.readLine();
            }
        }
    }
}
