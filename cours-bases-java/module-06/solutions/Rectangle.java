int aire(int largeur, int hauteur) {
    return largeur * hauteur;
}

int perimetre(int largeur, int hauteur) {
    return 2 * (largeur + hauteur);
}

void main() {
    IO.println("Aire : " + aire(3, 5));
    IO.println("Périmètre : " + perimetre(3, 5));
}
