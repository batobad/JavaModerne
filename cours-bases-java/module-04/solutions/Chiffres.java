void main() {
    int nombre = Integer.parseInt(IO.readln("Nombre : "));
    int chiffres = 0;
    do {
        nombre = nombre / 10;
        chiffres++;
    } while (nombre > 0);
    IO.println("Chiffres : " + chiffres);
}
