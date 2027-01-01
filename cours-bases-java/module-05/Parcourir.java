void main() {
    int[] depenses = {4800, 6200, 1500, 780, 120};
    int total = 0;

    for (int i = 0; i < depenses.length; i++) {
        IO.println("Case " + i + " : " + depenses[i]);
        total += depenses[i];
    }
    IO.println("Total : " + total);
}
