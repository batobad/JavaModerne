package io.github.batobad.module03;

import io.github.batobad.module03.modele.Rapport;
import java.util.ArrayList;
import java.util.List;

public class Rapports {

    void main() {
        List<String> lignes = new ArrayList<>();
        lignes.add("Écrans : 1500 EUR");

        Rapport rapport = new Rapport("Informatique", lignes);
        lignes.add("Ligne ajoutée après coup");

        IO.println(rapport.lignes());
    }
}
