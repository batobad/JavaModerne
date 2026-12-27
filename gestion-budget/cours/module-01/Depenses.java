// Solution de l'exercice 2 du module 1.
// Depuis le dossier gestion-budget : java cours/module-01/Depenses.java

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
