int moyenne(int a, int b) {
    return (a + b) / 2;
}

double moyenne(double a, double b) {
    return (a + b) / 2;
}

double moyenne(int[] valeurs) {
    int somme = 0;
    for (int valeur : valeurs) {
        somme += valeur;
    }
    return (double) somme / valeurs.length;
}

void main() {
    int[] notes = {12, 15, 8};
    IO.println(moyenne(10, 13));
    IO.println(moyenne(10.0, 13.0));
    IO.println(moyenne(notes));
}
