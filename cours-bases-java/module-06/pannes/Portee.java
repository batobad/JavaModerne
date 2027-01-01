int total(int[] montants) {
    int somme = 0;
    for (int montant : montants) {
        somme += montant;
    }
    return somme;
}

void main() {
    int[] depenses = {4800, 1500};
    total(depenses);
    IO.println(somme);
}
