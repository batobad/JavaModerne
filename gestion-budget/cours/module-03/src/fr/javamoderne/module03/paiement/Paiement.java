package fr.javamoderne.module03.paiement;

public sealed interface Paiement permits Carte, Virement, Especes {

    int montant();
}
