import java.util.HashMap;
import java.util.Map;

public class Application {
    private static final Map<String, Integer> PLAFONDS = new HashMap<>();

    static {
        PLAFONDS.put("Informatique", 12000);
        PLAFONDS.put("RH", 2000);
    }

    /** Rend le plafond, ou -1 si le département est inconnu. */
    static int plafond(String departement) {
        return PLAFONDS.getOrDefault(departement, -1);
    }

    public static void main(String[] args) {
        int total = plafond("Informatique") + plafond("Rh");
        System.out.println("Budget total : " + total);
    }
}
