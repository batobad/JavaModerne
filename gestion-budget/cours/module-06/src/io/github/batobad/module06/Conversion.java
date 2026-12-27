package io.github.batobad.module06;

import io.github.batobad.module06.service.ServiceTaux;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Conversion {

    private final ServiceTaux service = new ServiceTaux();

    void main() throws InterruptedException, ExecutionException {
        try (ExecutorService executeur = Executors.newVirtualThreadPerTaskExecutor()) {
            Future<Double> dollar = executeur.submit(() -> service.tauxVersEuro("USD"));
            Future<Double> livre = executeur.submit(() -> service.tauxVersEuro("GBP"));

            IO.println("Dollar : " + dollar.get());
            IO.println("Livre : " + livre.get());
        }
    }
}
