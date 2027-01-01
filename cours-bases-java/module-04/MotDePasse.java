void main() {
    final String ATTENDU = "java25";
    String saisie;

    do {
        saisie = IO.readln("Mot de passe : ");
    } while (!saisie.equals(ATTENDU));

    IO.println("Accès autorisé");
}
