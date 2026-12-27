package fr.javamoderne.module03.paiement;

public record Carte(int montant, String titulaire) implements Paiement {
}
