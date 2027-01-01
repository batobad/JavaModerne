void main() {
    final int BUDGET = 12000;

    String libelle = IO.readln("Libellé : ");
    int prix = Integer.parseInt(IO.readln("Prix : "));
    int quantite = Integer.parseInt(IO.readln("Quantité : "));
    int total = prix * quantite;

    IO.println(libelle + " : " + total);
    IO.println("Reste : " + (BUDGET - total));
}
