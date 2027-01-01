void main() {
    int[] depenses = new int[100];
    int nombre = 0;

    int montant = Integer.parseInt(IO.readln("Dépense, 0 pour finir : "));
    while (montant != 0 && nombre < depenses.length) {
        depenses[nombre] = montant;
        nombre++;
        montant = Integer.parseInt(IO.readln("Dépense, 0 pour finir : "));
    }

    for (int i = 0; i < nombre; i++) {
        IO.println("Dépense " + (i + 1) + " : " + depenses[i]);
    }
}
