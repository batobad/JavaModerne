public class Application {

    static String delai(Priorite priorite) {
        switch (priorite) {
            case HAUTE:
                return "aujourd'hui";
            case NORMALE:
                return "cette semaine";
            default:
                return "ce mois-ci";
        }
    }

    public static void main(String[] args) {
        Priorite priorite = Priorite.HAUTE;
        System.out.println(priorite + " : " + delai(priorite));
        System.out.println(priorite == Priorite.HAUTE);

        for (Priorite valeur : Priorite.values()) {
            System.out.println(valeur + " : " + delai(valeur));
        }
    }
}
