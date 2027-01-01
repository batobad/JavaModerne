int total(int[] montants) {
    int somme = 0;
    for (int montant : montants) {
        somme += montant;
    }
    return somme;
}

void main() {
    int[] informatique = {4800, 1500};
    int[] commercial = {6200, 780};

    IO.println("Informatique : " + total(informatique));
    IO.println("Commercial : " + total(commercial));
}
