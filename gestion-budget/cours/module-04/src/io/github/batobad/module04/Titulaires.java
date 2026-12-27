package io.github.batobad.module04;

import io.github.batobad.module04.paiement.Carte;
import io.github.batobad.module04.paiement.Especes;
import io.github.batobad.module04.paiement.Paiement;

public class Titulaires {

    void main() {
        IO.println(titulaire(new Carte(120, "Awa Diallo")));
        IO.println(titulaire(new Especes(35)));
        IO.println(estGrosPaiementParCarte(new Carte(1500, "Luc Martin")));
    }

    String titulaire(Paiement paiement) {
        if (paiement instanceof Carte carte) {
            return carte.titulaire();
        }
        return "Pas de titulaire";
    }

    boolean estGrosPaiementParCarte(Paiement paiement) {
        return paiement instanceof Carte carte && carte.montant() > 1000;
    }
}
