package io.github.batobad.module05;

import java.util.List;
import java.util.stream.Gatherers;

public class Fenetres {

    void main() {
        List<Integer> montants = List.of(100, 200, 300, 400, 500);

        IO.println("Par paquets de 2 : " + montants.stream()
                .gather(Gatherers.windowFixed(2))
                .toList());

        IO.println("Fenêtres de 3 : " + montants.stream()
                .gather(Gatherers.windowSliding(3))
                .toList());

        IO.println("Cumul : " + montants.stream()
                .gather(Gatherers.scan(() -> 0, Integer::sum))
                .toList());
    }
}
