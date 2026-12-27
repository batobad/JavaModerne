package io.github.batobad.budget;

import java.math.RoundingMode;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/// Convertit toutes les dépenses en euros, avec un thread virtuel par dépense.
public class Convertisseur {

    private final ServiceTaux service;

    public Convertisseur(ServiceTaux service) {
        this.service = service;
    }

    public List<DepenseConvertie> enEuros(List<Depense> depenses) {
        try (var executeur = Executors.newVirtualThreadPerTaskExecutor()) {
            var taches = depenses.stream()
                    .map(depense -> executeur.submit(() -> convertir(depense)))
                    .toList();
            return taches.stream().map(Convertisseur::attendre).toList();
        }
    }

    private DepenseConvertie convertir(Depense depense) {
        var euros = depense.montant()
                .multiply(service.tauxVersEuro(depense.devise()))
                .setScale(2, RoundingMode.HALF_UP);
        return new DepenseConvertie(depense, euros);
    }

    private static DepenseConvertie attendre(Future<DepenseConvertie> tache) {
        try {
            return tache.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Conversion interrompue", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Conversion impossible", e.getCause());
        }
    }
}
