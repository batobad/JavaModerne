package io.github.batobad.module04.paiement;

public record Virement(int montant, String banque) implements Paiement {
}
