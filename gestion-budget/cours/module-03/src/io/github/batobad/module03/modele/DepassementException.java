package io.github.batobad.module03.modele;

public class DepassementException extends RuntimeException {

    public DepassementException(String departement, int plafond, int depenses) {
        if (depenses <= plafond) {
            throw new IllegalArgumentException("Le budget n'est pas dépassé");
        }
        int depassement = depenses - plafond;
        super(departement + " dépasse son budget de " + depassement + " EUR");
    }
}
