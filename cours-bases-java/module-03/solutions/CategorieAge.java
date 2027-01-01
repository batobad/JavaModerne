void main() {
    int age = Integer.parseInt(IO.readln("Âge : "));

    if (age < 12) {
        IO.println("Enfant");
    } else if (age < 18) {
        IO.println("Adolescent");
    } else {
        IO.println("Adulte");
    }
}
