void main() {
    int nombre = 0;
    int total = 0;
    int maximum = 0;

    for (int i = 1; i <= 4; i++) {
        int montant = Integer.parseInt(IO.readln("Dépense : "));
        nombre++;
        total += montant;
        if (montant > maximum) {
            maximum = montant;
        }
    }
    IO.println("Nombre : " + nombre);
    IO.println("Total : " + total);
    IO.println("Maximum : " + maximum);
}
