package io.github.batobad.module03;

import io.github.batobad.module03.modele.DepassementException;

public class Depassements {

    void main() {
        try {
            verifier("Commercial", 7000, 7600);
        } catch (DepassementException e) {
            IO.println(e.getMessage());
        }
    }

    void verifier(String departement, int plafond, int depenses) {
        if (depenses > plafond) {
            throw new DepassementException(departement, plafond, depenses);
        }
    }
}
