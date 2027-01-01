void main() {
    int[] depenses = {4800, 6200, 1500, 780, 120};

    IO.println("Première : " + depenses[0]);
    IO.println("Dernière : " + depenses[4]);
    IO.println("Nombre de cases : " + depenses.length);

    depenses[4] = 150;
    IO.println("Dernière, corrigée : " + depenses[4]);
}
