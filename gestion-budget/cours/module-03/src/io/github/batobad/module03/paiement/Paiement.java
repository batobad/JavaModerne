package io.github.batobad.module03.paiement;

public sealed interface Paiement permits Carte, Virement, Especes {

    int montant();
}
