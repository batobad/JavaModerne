import java.util.HashMap;
import java.util.Map;

public class Application {

    public static void main(String[] args) {
        Map<String, Integer> plafonds = new HashMap<>();
        plafonds.put("Informatique", 12000);
        plafonds.put("Commercial", 6000);
        plafonds.put("RH", 2000);

        System.out.println("RH : " + plafonds.get("RH"));
        System.out.println("Production : " + plafonds.get("Production"));
        System.out.println("Production : " + plafonds.getOrDefault("Production", 0));

        plafonds.put("RH", 2500);
        System.out.println("RH, corrigé : " + plafonds.get("RH"));

        for (Map.Entry<String, Integer> ligne : plafonds.entrySet()) {
            System.out.println(ligne.getKey() + " a droit à " + ligne.getValue());
        }
    }
}
