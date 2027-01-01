void main() {
    String ligne = "Salon;Commercial;6200";
    String[] morceaux = ligne.split(";");

    String libelle = morceaux[0];
    String departement = morceaux[1];
    int montant = Integer.parseInt(morceaux[2]);

    IO.println(libelle + ", pour " + departement);
    IO.println("Avec 10 % de plus : " + (montant + montant / 10));
}
