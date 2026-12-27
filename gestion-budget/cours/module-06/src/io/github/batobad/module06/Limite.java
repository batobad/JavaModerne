package io.github.batobad.module06;

import io.github.batobad.module06.service.ServiceTaux;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

public class Limite {

    private final ServiceTaux service = new ServiceTaux();
    private final Semaphore places = new Semaphore(5);
    private final AtomicInteger appelsTermines = new AtomicInteger();

    void main() {
        try (ExecutorService executeur = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 20; i++) {
                executeur.submit(this::appeler);
            }
        }
        IO.println("Appels terminés : " + appelsTermines.get());
    }

    double appeler() throws InterruptedException {
        places.acquire();
        try {
            double taux = service.tauxVersEuro("USD");
            appelsTermines.incrementAndGet();
            return taux;
        } finally {
            places.release();
        }
    }
}
