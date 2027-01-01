void main() {
    int[] depenses = {4800, 6200, 1500, 780, 120};
    int total = 0;
    for (int montant : depenses) {
        total += montant;
    }
    IO.println("Total : " + total);
}
