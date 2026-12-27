package io.github.batobad.module06.service;

import java.time.Duration;

public class ServiceTaux {

    public double tauxVersEuro(String devise) throws InterruptedException {
        Thread.sleep(Duration.ofMillis(100));
        return switch (devise) {
            case "EUR" -> 1.0;
            case "USD" -> 0.9;
            case "GBP" -> 1.2;
            default -> throw new IllegalArgumentException("Devise inconnue : " + devise);
        };
    }
}
