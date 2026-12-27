package io.github.batobad.module05.outils;

import java.util.stream.Gatherer;

public class Operations {

    private Operations() {
    }

    /// Garde les montants jusqu'à ce que leur total atteigne le plafond.
    public static Gatherer<Integer, ?, Integer> jusquAuPlafond(int plafond) {
        return Gatherer.ofSequential(
                () -> new int[1],
                (total, montant, suite) -> {
                    total[0] += montant;
                    return total[0] <= plafond && suite.push(montant);
                });
    }
}
