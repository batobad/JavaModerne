import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.DateTimeException;
import java.time.LocalDate;

public class Application {

    static Depense lireLigne(String ligne) {
        String[] morceaux = ligne.split(";");
        if (morceaux.length != 4) {
            throw new IllegalArgumentException("4 valeurs attendues, " + morceaux.length + " trouvées");
        }
        try {
            LocalDate date = LocalDate.parse(morceaux[0]);
            BigDecimal montant = new BigDecimal(morceaux[3]);
            return new Depense(date, morceaux[1], morceaux[2], montant);
        } catch (DateTimeException e) {
            throw new IllegalArgumentException("date incorrecte : " + morceaux[0], e);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("montant incorrect : " + morceaux[3], e);
        }
    }

    public static void main(String[] args) throws IOException {
        BigDecimal total = BigDecimal.ZERO;
        int numero = 0;

        try (BufferedReader lecteur = Files.newBufferedReader(
                Paths.get("depenses-a-verifier.csv"), StandardCharsets.UTF_8)) {
            String ligne = lecteur.readLine();
            while (ligne != null) {
                numero++;
                if (!ligne.trim().isEmpty()) {
                    try {
                        Depense depense = lireLigne(ligne);
                        System.out.println(depense);
                        total = total.add(depense.getMontant());
                    } catch (IllegalArgumentException e) {
                        System.out.println("Ligne " + numero + " ignorée, " + e.getMessage());
                    }
                }
                ligne = lecteur.readLine();
            }
        }
        System.out.println("Total : " + total);
    }
}
