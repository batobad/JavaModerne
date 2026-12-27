package io.github.batobad.module06;

import io.github.batobad.module06.service.ServiceTaux;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Comparaison {

    private static final int NOMBRE_APPELS = 100;

    private final ServiceTaux service = new ServiceTaux();

    void main() {
        IO.println("4 threads classiques : " + mesurer(Executors.newFixedThreadPool(4)) + " ms");
        IO.println("Threads virtuels : " + mesurer(Executors.newVirtualThreadPerTaskExecutor()) + " ms");
    }

    long mesurer(ExecutorService executeur) {
        Instant debut = Instant.now();
        try (executeur) {
            for (int i = 0; i < NOMBRE_APPELS; i++) {
                executeur.submit(() -> service.tauxVersEuro("USD"));
            }
        }
        return Duration.between(debut, Instant.now()).toMillis();
    }
}
