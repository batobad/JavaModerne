public class Application {

    public static void main(String[] args) {
        String[] libelles = {"Ordinateurs", "Salon", "Brochures"};
        String[] departements = {"Informatique", "Commercial", "Commercial"};
        int[] montants = {4800, 6200, 780};

        // On veut placer le plus petit montant en premier.
        int echange = montants[0];
        montants[0] = montants[2];
        montants[2] = echange;

        for (int i = 0; i < montants.length; i++) {
            System.out.println(libelles[i] + " (" + departements[i] + ") : " + montants[i]);
        }
    }
}
