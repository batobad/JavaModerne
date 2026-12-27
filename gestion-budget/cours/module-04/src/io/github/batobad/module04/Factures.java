package io.github.batobad.module04;

import io.github.batobad.module04.modele.Facture;
import io.github.batobad.module04.paiement.Carte;
import io.github.batobad.module04.paiement.Especes;
import io.github.batobad.module04.paiement.Virement;

public class Factures {

    void main() {
        IO.println(resumer(new Facture("TechPro", new Carte(1500, "Luc Martin"))));
        IO.println(resumer(new Facture("ExpoSud", new Virement(6200, "Banque du Sud"))));
        IO.println(resumer(new Facture("ImprimPlus", new Especes(35))));
    }

    String resumer(Facture facture) {
        return switch (facture) {
            case Facture(String fournisseur, Carte(int montant, String titulaire)) ->
                titulaire + " a payé " + montant + " EUR à " + fournisseur;
            case Facture(var fournisseur, Virement(var montant, _)) ->
                "Virement de " + montant + " EUR à " + fournisseur;
            case Facture(var fournisseur, Especes _) ->
                "Paiement en espèces à " + fournisseur;
        };
    }
}
