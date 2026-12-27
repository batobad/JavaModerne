package io.github.batobad.calcul.interne;

public class Verification {

    public static void verifier(int montant) {
        if (montant < 0) {
            throw new IllegalArgumentException("Montant négatif : " + montant);
        }
    }
}
