void main() {
    final String ATTENDU = "java25";
    int essais = 0;
    boolean trouve = false;

    while (!trouve && essais < 3) {
        String saisie = IO.readln("Mot de passe : ");
        essais++;
        trouve = saisie.equals(ATTENDU);
    }

    if (trouve) {
        IO.println("Accès autorisé");
    } else {
        IO.println("Compte bloqué");
    }
}
