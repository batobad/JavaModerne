package io.github.batobad.module05;

import io.github.batobad.module05.outils.Operations;
import java.util.List;

public class Plafond {

    void main() {
        List<Integer> montants = List.of(100, 200, 300, 400, 500);

        List<Integer> acceptes = montants.stream()
                .gather(Operations.jusquAuPlafond(700))
                .toList();
        IO.println(acceptes);
    }
}
