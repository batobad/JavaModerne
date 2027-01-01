void main() {
    IO.println("1. Ajouter une dépense");
    IO.println("2. Voir le total");
    IO.println("3. Quitter");
    String choix = IO.readln("Votre choix : ");

    switch (choix) {
        case "1":
            IO.println("Dépense ajoutée");
            break;
        case "2":
            IO.println("Total : 13400");
            break;
        case "3":
            IO.println("Au revoir");
            break;
        default:
            IO.println("Choix inconnu");
            break;
    }
}
