void main() {
    int age = Integer.parseInt(IO.readln("Âge : "));
    boolean etudiant = true;

    if (age >= 12 && age <= 17) {
        IO.println("Adolescent");
    }
    if (age < 12 || etudiant) {
        IO.println("Tarif réduit");
    }
    if (!etudiant) {
        IO.println("Plein tarif");
    }
}
