void doublerNombre(int montant) {
    montant = montant * 2;
}

void doublerCases(int[] montants) {
    for (int i = 0; i < montants.length; i++) {
        montants[i] = montants[i] * 2;
    }
}

void main() {
    int montant = 100;
    doublerNombre(montant);
    IO.println("Nombre : " + montant);

    int[] montants = {100, 200};
    doublerCases(montants);
    IO.println("Tableau : " + montants[0] + " et " + montants[1]);
}
