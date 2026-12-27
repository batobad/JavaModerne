// Solution de l'exercice 2 du module 1.
// Depuis le dossier gestion-budget : java cours/module-01/Depenses.java
// Dans un fichier compact, ces imports sont facultatifs. Ils montrent d'où vient chaque classe.

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

final Path FICHIER = Path.of("budget-java8/src/main/resources/depenses.csv");

void main() throws IOException {
    IO.println("Dépenses de l'entreprise");
    for (String ligne : Files.readAllLines(FICHIER)) {
        if (!ligne.isBlank() && !ligne.startsWith("#")) {
            afficher(ligne);
        }
    }
}

void afficher(String ligne) {
    String[] colonnes = ligne.split(";");
    IO.println("- " + colonnes[3] + " : " + colonnes[2] + " (" + colonnes[4] + ")");
}
