void main() {
    int total = 0;
    for (int i = 1; i <= 3; i++) {
        total += Integer.parseInt(IO.readln("Dépense " + i + " : "));
    }
    IO.println("Total : " + total);
}
