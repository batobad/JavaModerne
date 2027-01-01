void saluer(String prenom) {
    IO.println("Bonjour " + prenom + " !");
}

void afficherLigne(String libelle, int montant) {
    IO.println(String.format("%-14s %6d", libelle, montant));
}

void main() {
    saluer("Awa");
    afficherLigne("Ordinateurs", 4800);
    afficherLigne("Salon", 6200);
}
