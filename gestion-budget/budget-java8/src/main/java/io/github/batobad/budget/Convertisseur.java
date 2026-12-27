package io.github.batobad.budget;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Convertit toutes les dépenses en euros, avec un appel au service de taux par dépense. */
public class Convertisseur {

    private static final int TAILLE_POOL = 4;

    private final ServiceTaux service;

    public Convertisseur(ServiceTaux service) {
        this.service = service;
    }

    public Map<Depense, BigDecimal> enEuros(List<Depense> depenses) {
        ExecutorService pool = Executors.newFixedThreadPool(TAILLE_POOL);
        try {
            List<Future<BigDecimal>> taches = new ArrayList<>();
            for (Depense depense : depenses) {
                taches.add(pool.submit(() -> convertir(depense)));
            }
            Map<Depense, BigDecimal> resultat = new LinkedHashMap<>();
            for (int i = 0; i < depenses.size(); i++) {
                resultat.put(depenses.get(i), taches.get(i).get());
            }
            return Collections.unmodifiableMap(resultat);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Conversion interrompue", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Conversion impossible", e.getCause());
        } finally {
            pool.shutdownNow();
        }
    }

    private BigDecimal convertir(Depense depense) {
        return depense.getMontant()
                .multiply(service.tauxVersEuro(depense.getDevise()))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
