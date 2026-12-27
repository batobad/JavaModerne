package io.github.batobad.module07;

import java.util.random.RandomGenerator;
import java.util.random.RandomGeneratorFactory;

public class Hasard {

    void main() {
        RandomGenerator hasard = RandomGenerator.getDefault();
        int montant = hasard.nextInt(100, 5000);
        IO.println("Montant entre 100 et 4999 ? " + (montant >= 100 && montant < 5000));

        RandomGenerator premier = RandomGeneratorFactory.of("L64X128MixRandom").create(42);
        RandomGenerator second = RandomGeneratorFactory.of("L64X128MixRandom").create(42);
        IO.println("Même graine, même nombre ? " + (premier.nextInt(100, 5000) == second.nextInt(100, 5000)));
    }
}
