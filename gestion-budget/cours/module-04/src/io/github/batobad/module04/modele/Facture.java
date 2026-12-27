package io.github.batobad.module04.modele;

import io.github.batobad.module04.paiement.Paiement;

public record Facture(String fournisseur, Paiement paiement) {
}
