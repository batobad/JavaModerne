void main() {
    String[] libelles = {"Ordinateurs", "Salon", "Écrans"};
    int[] montants = {4800, 6200, 1500};

    for (int i = 0; i < libelles.length; i++) {
        IO.println(String.format("%-15s %8d", libelles[i], montants[i]));
    }
}
