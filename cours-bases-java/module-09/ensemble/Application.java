import java.util.HashSet;
import java.util.Set;

public class Application {

    public static void main(String[] args) {
        Set<String> departements = new HashSet<>();
        System.out.println(departements.add("Commercial"));
        System.out.println(departements.add("RH"));
        System.out.println(departements.add("Commercial"));
        System.out.println("Taille : " + departements.size());
        System.out.println("Contient RH : " + departements.contains("RH"));
    }
}
