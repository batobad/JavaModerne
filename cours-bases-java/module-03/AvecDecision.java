void main() {
    int budget = 12000;
    int depense = Integer.parseInt(IO.readln("Dépense : "));

    if (depense > budget) {
        IO.println("Refusée : il manque " + (depense - budget));
    } else {
        IO.println("Acceptée : il reste " + (budget - depense));
    }
}
