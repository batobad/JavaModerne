void main() {
    int nombre = Integer.parseInt(IO.readln("Nombre de dépenses : "));
    String mot = nombre > 1 ? "dépenses" : "dépense";
    IO.println(nombre + " " + mot);
}
