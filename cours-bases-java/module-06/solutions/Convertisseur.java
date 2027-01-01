// Des constantes, visibles par toutes les méthodes du fichier.
final double MILES_PAR_KILOMETRE = 0.621371;
final String QUITTER = "3";

void afficherMenu() {
    IO.println("1. Kilomètres en miles");
    IO.println("2. Celsius en Fahrenheit");
    IO.println("3. Quitter");
}

double enMiles(double kilometres) {
    return kilometres * MILES_PAR_KILOMETRE;
}

double enFahrenheit(double celsius) {
    return celsius * 9 / 5 + 32;
}

double lireNombre(String question) {
    return Double.parseDouble(IO.readln(question));
}

void main() {
    int conversions = 0;
    String choix;

    do {
        afficherMenu();
        choix = IO.readln("Votre choix : ");

        switch (choix) {
            case "1":
                double kilometres = lireNombre("Kilomètres : ");
                IO.println("Miles : " + enMiles(kilometres));
                conversions++;
                break;
            case "2":
                double celsius = lireNombre("Celsius : ");
                IO.println("Fahrenheit : " + enFahrenheit(celsius));
                conversions++;
                break;
            case QUITTER:
                IO.println("Conversions faites : " + conversions);
                break;
            default:
                IO.println("Choix inconnu");
                break;
        }
        IO.println();
    } while (!choix.equals(QUITTER));
}
