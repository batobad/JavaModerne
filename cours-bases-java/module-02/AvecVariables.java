void main() {
    int prix = 1200;
    int quantite = 4;
    int total = prix * quantite;
    int remise = total / 10;

    IO.println("Prix : " + prix);
    IO.println("Total : " + total);
    IO.println("Remise : " + remise);
    IO.println("À payer : " + (total - remise));
}
