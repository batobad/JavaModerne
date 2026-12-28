package io.github.batobad.module09;

import io.github.batobad.module09.modele.Depense;
import java.util.ArrayList;
import java.util.List;

public class Memoire {

    void main() {
        List<Depense> depenses = new ArrayList<>();
        for (int i = 0; i < 5_000_000; i++) {
            depenses.add(new Depense("RH", i));
        }

        System.gc();
        Runtime machine = Runtime.getRuntime();
        long octets = machine.totalMemory() - machine.freeMemory();
        IO.println(depenses.size() + " dépenses : " + octets / 1_000_000 + " Mo");
    }
}
