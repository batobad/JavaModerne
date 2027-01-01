void main() {
    int[][] ventes = {
        {10, 20, 30},
        {40, 50, 60}
    };

    IO.println("Ligne 1, colonne 2 : " + ventes[1][2]);

    for (int[] ligne : ventes) {
        int total = 0;
        for (int vente : ligne) {
            IO.print(vente + "  ");
            total += vente;
        }
        IO.println("= " + total);
    }
}
