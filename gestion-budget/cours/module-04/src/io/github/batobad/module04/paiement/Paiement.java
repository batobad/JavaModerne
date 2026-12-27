package io.github.batobad.module04.paiement;

public sealed interface Paiement permits Carte, Virement, Especes {

    int montant();
}
