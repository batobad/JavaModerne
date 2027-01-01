void main() {
    int jour = Integer.parseInt(IO.readln("Jour, de 1 à 7 : "));

    switch (jour) {
        case 1:
            IO.println("Lundi : réunion du budget");
            break;
        case 5:
            IO.println("Vendredi : envoi du rapport");
            break;
        case 6:
        case 7:
            IO.println("Week-end");
            break;
        default:
            IO.println("Journée normale");
            break;
    }
}
