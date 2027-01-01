void main() {
    int[][] grille = new int[3][3];
    int valeur = 1;
    for (int ligne = 0; ligne < 3; ligne++) {
        for (int colonne = 0; colonne < 3; colonne++) {
            grille[ligne][colonne] = valeur;
            valeur++;
        }
    }

    int diagonale = 0;
    for (int ligne = 0; ligne < 3; ligne++) {
        for (int colonne = 0; colonne < 3; colonne++) {
            IO.print(grille[ligne][colonne] + " ");
        }
        IO.println();
        diagonale += grille[ligne][ligne];
    }
    IO.println("Diagonale : " + diagonale);
}
