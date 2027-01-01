import java.util.List;

public class Application {

    static <T> T dernier(List<T> valeurs) {
        return valeurs.get(valeurs.size() - 1);
    }

    public static void main(String[] args) {
        Releve<Integer> montant = new Releve<>(6200, "fichier");
        Releve<String> libelle = new Releve<>("Salon", "clavier");

        int deuxFois = montant.getValeur() * 2;
        System.out.println(deuxFois + ", " + montant.getSource());
        System.out.println(libelle.getValeur().toUpperCase() + ", " + libelle.getSource());

        System.out.println(dernier(List.of(4800, 6200, 780)));
        System.out.println(dernier(List.of("Informatique", "RH")));
    }
}
