void main() {
    int[] montants = new int[3];
    String[] libelles = new String[3];

    IO.println("Avant : " + montants[0] + " et " + libelles[0]);

    montants[0] = 4800;
    libelles[0] = "Ordinateurs";
    IO.println("Après : " + montants[0] + " et " + libelles[0]);
}
