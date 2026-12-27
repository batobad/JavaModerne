package io.github.batobad.rapport;

import io.github.batobad.calcul.Totaux;
import java.util.List;

public class Rapport {

    void main() {
        int total = Totaux.additionner(List.of(4800, 1500));
        IO.println("Total Informatique : " + total);
    }
}
