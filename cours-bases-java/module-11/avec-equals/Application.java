import java.util.HashSet;
import java.util.Set;

public class Application {

    public static void main(String[] args) {
        Depense a = new Depense("Salon", 6200);
        Depense b = new Depense("Salon", 6200);
        System.out.println("equals : " + a.equals(b));

        Set<Depense> depenses = new HashSet<>();
        depenses.add(a);
        depenses.add(b);
        System.out.println("Taille : " + depenses.size());
    }
}
