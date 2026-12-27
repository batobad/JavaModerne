package io.github.batobad.module05;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Creation {

    void main() {
        List<String> departements = List.of("Informatique", "Commercial", "RH");
        Map<String, Integer> budgets = Map.of("Informatique", 12000, "RH", 2000);

        IO.println(departements);
        IO.println(budgets.get("RH"));

        try {
            departements.add("Juridique");
        } catch (UnsupportedOperationException _) {
            IO.println("Cette liste ne peut pas changer");
        }

        List<String> modifiable = new ArrayList<>(departements);
        modifiable.add("Juridique");
        IO.println(modifiable);
    }
}
