package io.github.batobad.module06;

import io.github.batobad.module06.service.ServiceTaux;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Subtask;

public class Groupe {

    private final ServiceTaux service = new ServiceTaux();

    void main() throws InterruptedException {
        comparer("USD", "GBP");
        comparer("USD", "XYZ");
    }

    void comparer(String premiere, String seconde) throws InterruptedException {
        try (var groupe = StructuredTaskScope.open()) {
            Subtask<Double> a = groupe.fork(() -> service.tauxVersEuro(premiere));
            Subtask<Double> b = groupe.fork(() -> service.tauxVersEuro(seconde));

            groupe.join();
            IO.println(premiere + " : " + a.get() + ", " + seconde + " : " + b.get());
        } catch (StructuredTaskScope.FailedException e) {
            IO.println("Échec : " + e.getCause().getMessage());
        }
    }
}
