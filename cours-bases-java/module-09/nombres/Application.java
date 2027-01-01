import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Application {

    public static void main(String[] args) {
        List<Integer> montants = new ArrayList<>();
        montants.add(4800);
        montants.add(6200);
        montants.add(780);

        int total = 0;
        for (int montant : montants) {
            total += montant;
        }
        System.out.println("Total : " + total);
        System.out.println("Maximum : " + Collections.max(montants));

        Collections.sort(montants);
        System.out.println("Triés : " + montants);

        Integer a = 6200;
        Integer b = 6200;
        System.out.println("== : " + (a == b));
        System.out.println("equals : " + a.equals(b));
    }
}
