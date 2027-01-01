int total(int[] montants) {
    int somme = 0;
    for (int montant : montants) {
        somme += montant;
    }
    return somme;
}

boolean depasse(int[] montants, int budget) {
    return total(montants) > budget;
}

void main() {
    int[] commercial = {6200, 780};
    IO.println("Dépassement : " + depasse(commercial, 7000));
}
