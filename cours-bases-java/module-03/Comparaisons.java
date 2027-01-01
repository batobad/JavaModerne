void main() {
    int budget = 12000;
    int depense = 4800;

    boolean depasse = depense > budget;
    IO.println("Dépasse : " + depasse);
    IO.println("Égal : " + (depense == budget));
    IO.println("Différent : " + (depense != budget));
}
