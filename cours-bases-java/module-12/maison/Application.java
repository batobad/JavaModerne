public class Application {

    static int montant(int numero, String ligne) {
        String[] morceaux = ligne.split(";");
        try {
            return Integer.parseInt(morceaux[1]);
        } catch (NumberFormatException e) {
            throw new LigneInvalideException(numero, "montant incorrect", e);
        }
    }

    public static void main(String[] args) {
        System.out.println(montant(1, "Salon;6200"));
        System.out.println(montant(2, "Brochures;78O"));
    }
}
