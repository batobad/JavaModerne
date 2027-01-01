void main() {
    String departement = IO.readln("Département : ");
    int montant = Integer.parseInt(IO.readln("Montant : "));

    int plafond;
    switch (departement) {
        case "Informatique":
            plafond = 12000;
            break;
        case "Commercial":
            plafond = 7000;
            break;
        case "RH":
            plafond = 2000;
            break;
        default:
            plafond = 0;
            break;
    }

    if (montant > plafond) {
        IO.println("Dépassement de " + (montant - plafond));
    } else {
        IO.println("Dans le budget");
    }
}
