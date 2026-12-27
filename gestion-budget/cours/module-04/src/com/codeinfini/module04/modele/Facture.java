package com.codeinfini.module04.modele;

import com.codeinfini.module04.paiement.Paiement;

public record Facture(String fournisseur, Paiement paiement) {
}
