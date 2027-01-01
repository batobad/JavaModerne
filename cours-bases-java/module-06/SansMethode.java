void main() {
    int[] informatique = {4800, 1500};
    int[] commercial = {6200, 780};

    int totalInformatique = 0;
    for (int montant : informatique) {
        totalInformatique += montant;
    }

    int totalCommercial = 0;
    for (int montant : commercial) {
        totalCommercial = montant;
    }

    IO.println("Informatique : " + totalInformatique);
    IO.println("Commercial : " + totalCommercial);
}
