int total(int[] montants) {
    int somme = 0;
    for (int montant : montants) {
        somme += montant;
    }
    return somme;
}

double moyenne(int[] montants) {
    if (montants.length == 0) {
        return 0;
    }
    return (double) total(montants) / montants.length;
}

int maximum(int[] montants) {
    int resultat = 0;
    for (int montant : montants) {
        if (montant > resultat) {
            resultat = montant;
        }
    }
    return resultat;
}

void main() {
    int[] depenses = {4800, 6200, 1500, 780, 120};
    IO.println("Total : " + total(depenses));
    IO.println("Moyenne : " + moyenne(depenses));
    IO.println("Maximum : " + maximum(depenses));
}
