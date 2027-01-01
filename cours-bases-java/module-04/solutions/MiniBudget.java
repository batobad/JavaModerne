void main() {
    final int BUDGET = 12000;
    int nombre = 0;
    int total = 0;
    int maximum = 0;

    int montant = Integer.parseInt(IO.readln("Dépense, 0 pour finir : "));
    while (montant != 0) {
        nombre++;
        total += montant;
        if (montant > maximum) {
            maximum = montant;
        }
        montant = Integer.parseInt(IO.readln("Dépense, 0 pour finir : "));
    }

    IO.println("Nombre : " + nombre);
    IO.println("Total : " + total);
    IO.println("La plus grande : " + maximum);
    if (total > BUDGET) {
        IO.println("Budget dépassé de " + (total - BUDGET));
    } else {
        IO.println("Reste : " + (BUDGET - total));
    }
}
