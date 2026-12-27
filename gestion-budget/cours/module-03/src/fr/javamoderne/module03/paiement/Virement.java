package fr.javamoderne.module03.paiement;

public record Virement(int montant, String banque) implements Paiement {
}
