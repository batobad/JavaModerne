package io.github.batobad.module03.paiement;

public record Virement(int montant, String banque) implements Paiement {
}
