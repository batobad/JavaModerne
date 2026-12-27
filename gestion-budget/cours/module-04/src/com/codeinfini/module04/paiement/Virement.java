package com.codeinfini.module04.paiement;

public record Virement(int montant, String banque) implements Paiement {
}
