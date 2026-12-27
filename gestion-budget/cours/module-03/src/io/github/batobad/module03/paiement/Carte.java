package io.github.batobad.module03.paiement;

public record Carte(int montant, String titulaire) implements Paiement {
}
