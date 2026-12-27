package io.github.batobad.module04;

import io.github.batobad.module04.paiement.Carte;
import io.github.batobad.module04.paiement.Especes;
import io.github.batobad.module04.paiement.Paiement;
import io.github.batobad.module04.paiement.Virement;

public class Descriptions {

    void main() {
        IO.println(decrire(new Carte(120, "Awa Diallo")));
        IO.println(decrire(new Virement(4800, "Banque du Sud")));
        IO.println(decrire(new Especes(35)));
    }

    String decrire(Paiement paiement) {
        return switch (paiement) {
            case Carte carte -> "Carte de " + carte.titulaire();
            case Virement virement -> "Virement depuis " + virement.banque();
            case Especes especes -> "Espèces : " + especes.montant() + " EUR";
        };
    }
}
