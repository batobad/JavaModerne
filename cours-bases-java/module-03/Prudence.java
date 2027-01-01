void main() {
    int total = 4800;
    int quantite = 0;

    if (quantite != 0 && total / quantite > 1000) {
        IO.println("Produit cher");
    } else {
        IO.println("Pas de calcul possible, ou produit bon marché");
    }
}
