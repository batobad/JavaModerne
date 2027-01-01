void main() {
    int[] notes = new int[5];
    int total = 0;
    for (int i = 0; i < notes.length; i++) {
        notes[i] = Integer.parseInt(IO.readln("Note " + (i + 1) + " : "));
        total += notes[i];
    }

    double moyenne = (double) total / notes.length;
    int auDessus = 0;
    for (int note : notes) {
        if (note > moyenne) {
            auDessus++;
        }
    }
    IO.println("Moyenne : " + moyenne);
    IO.println("Au-dessus : " + auDessus);
}
