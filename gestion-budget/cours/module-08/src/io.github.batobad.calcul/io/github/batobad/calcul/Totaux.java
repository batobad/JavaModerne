package io.github.batobad.calcul;

import io.github.batobad.calcul.interne.Verification;
import java.util.List;

public class Totaux {

    public static int additionner(List<Integer> montants) {
        int total = 0;
        for (int montant : montants) {
            Verification.verifier(montant);
            total = total + montant;
        }
        return total;
    }
}
