public class Application {

    static void traiter(String texte) {
        System.out.println("Début : " + texte);
        try {
            System.out.println("Double : " + Integer.parseInt(texte) * 2);
        } catch (NumberFormatException e) {
            System.out.println("Problème : " + e.getMessage());
        } finally {
            System.out.println("Fin");
        }
    }

    public static void main(String[] args) {
        traiter("21");
        traiter("abc");
    }
}
