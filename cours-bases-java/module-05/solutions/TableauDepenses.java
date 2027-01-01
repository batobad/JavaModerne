void main() {
    String[] lignes = {
        "Ordinateurs;Informatique;4800",
        "Salon;Commercial;6200",
        "Écrans;Informatique;1500",
        "Brochures;Commercial;780",
        "Forum emploi;RH;120"
    };

    int total = 0;
    for (String ligne : lignes) {
        String[] morceaux = ligne.split(";");
        int montant = Integer.parseInt(morceaux[2]);
        IO.println(String.format("%-14s %-14s %6d", morceaux[0], morceaux[1], montant));
        total += montant;
    }
    IO.println("Total : " + total);
}
