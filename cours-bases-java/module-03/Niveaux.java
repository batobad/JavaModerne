void main() {
    int depense = Integer.parseInt(IO.readln("Dépense : "));

    if (depense >= 5000) {
        IO.println("À valider par la direction");
    } else if (depense >= 1000) {
        IO.println("À valider par le responsable");
    } else {
        IO.println("Acceptée sans validation");
    }
}
