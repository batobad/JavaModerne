package io.github.batobad.module05;

import java.util.LinkedHashMap;
import java.util.List;

public class Ordre {

    void main() {
        List<Integer> montants = List.of(4800, 6200, 1500);
        IO.println("Premier : " + montants.getFirst());
        IO.println("Dernier : " + montants.getLast());
        IO.println("À l'envers : " + montants.reversed());

        LinkedHashMap<String, Integer> parMois = new LinkedHashMap<>();
        parMois.put("Janvier", 9045);
        parMois.put("Février", 7400);
        IO.println("Dernier mois : " + parMois.lastEntry());
    }
}
