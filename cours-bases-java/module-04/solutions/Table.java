void main() {
    int nombre = Integer.parseInt(IO.readln("Nombre : "));
    for (int i = 1; i <= 10; i++) {
        IO.println(nombre + " x " + i + " = " + nombre * i);
    }
}
