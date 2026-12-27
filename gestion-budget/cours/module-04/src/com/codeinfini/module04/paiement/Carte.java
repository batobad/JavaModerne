package com.codeinfini.module04.paiement;

public record Carte(int montant, String titulaire) implements Paiement {
}
