package io.github.batobad.module01;

import java.time.LocalDate;
import java.util.List;

public class Echeance {

    void main() {
        List<String> departements = List.of("Informatique", "Commercial", "RH");
        LocalDate echeance = LocalDate.of(2025, 12, 31);

        IO.println("Départements : " + departements);
        IO.println("Budget à rendre le " + echeance);
    }
}
