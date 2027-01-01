import java.util.HashMap;
import java.util.Map;

public class Plafonds {
    private static final Map<String, Integer> PLAFONDS = new HashMap<>();

    static {
        PLAFONDS.put("Informatique", 12000);
        PLAFONDS.put("Commercial", 6000);
        PLAFONDS.put("RH", 2000);
    }

    public static int de(String departement) {
        return PLAFONDS.getOrDefault(departement, 0);
    }

    public static void main(String[] args) {
        System.out.println("RH : " + Plafonds.de("RH"));
    }
}
