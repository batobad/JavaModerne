package io.github.batobad.module03;

import io.github.batobad.module03.paiement.Carte;
import io.github.batobad.module03.paiement.Especes;
import io.github.batobad.module03.paiement.Paiement;
import io.github.batobad.module03.paiement.Virement;
import java.util.List;

public class Paiements {

    void main() {
        List<Paiement> paiements = List.of(
                new Carte(120, "Awa Diallo"),
                new Virement(4800, "Banque du Sud"),
                new Especes(35));

        int total = 0;
        for (Paiement paiement : paiements) {
            IO.println(paiement);
            total += paiement.montant();
        }
        IO.println("Total : " + total + " EUR");
    }
}
