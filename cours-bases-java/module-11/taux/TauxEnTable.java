import java.util.HashMap;
import java.util.Map;

/** Des taux que l'on peut mettre à jour. */
public class TauxEnTable implements ServiceTaux {
    private final Map<String, Integer> taux = new HashMap<>();

    public void definir(String devise, int valeur) {
        taux.put(devise, valeur);
    }

    @Override
    public int taux(String devise) {
        return taux.getOrDefault(devise, 1);
    }
}
