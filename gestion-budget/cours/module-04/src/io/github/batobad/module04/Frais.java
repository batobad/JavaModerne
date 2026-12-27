package io.github.batobad.module04;

import io.github.batobad.module04.paiement.Carte;
import io.github.batobad.module04.paiement.Especes;
import io.github.batobad.module04.paiement.Paiement;
import io.github.batobad.module04.paiement.Virement;

public class Frais {

    void main() {
        IO.println(frais(new Carte(1500, "Luc Martin")));
        IO.println(frais(new Carte(120, "Awa Diallo")));
        IO.println(frais(new Virement(4800, "Banque du Sud")));
        IO.println(frais(null));
    }

    int frais(Paiement paiement) {
        return switch (paiement) {
            case null -> 0;
            case Carte carte when carte.montant() > 1000 -> carte.montant() / 100;
            case Carte _ -> 1;
            case Virement _ -> 2;
            case Especes _ -> 0;
        };
    }
}
