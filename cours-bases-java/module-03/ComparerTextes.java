void main() {
    String reponse = IO.readln("Continuer ? ");

    IO.println("Avec == : " + (reponse == "oui"));
    IO.println("Avec equals : " + reponse.equals("oui"));
}
