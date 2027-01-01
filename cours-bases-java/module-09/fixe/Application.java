import java.util.ArrayList;
import java.util.List;

public class Application {

    public static void main(String[] args) {
        List<String> fixe = List.of("Informatique", "Commercial", "RH");
        List<String> copie = new ArrayList<>(fixe);
        copie.add("Production");
        System.out.println(fixe);
        System.out.println(copie);

        fixe.add("Production");
    }
}
