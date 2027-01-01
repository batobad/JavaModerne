void main() {
    int total = 0;
    int montant = Integer.parseInt(IO.readln("Dépense, 0 pour finir : "));

    while (montant != 0) {
        total += montant;
        montant = Integer.parseInt(IO.readln("Dépense, 0 pour finir : "));
    }
    IO.println("Total : " + total);
}
