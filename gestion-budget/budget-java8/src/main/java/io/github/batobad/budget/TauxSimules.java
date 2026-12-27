package io.github.batobad.budget;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** Taux fictifs, avec une attente qui imite un appel réseau. */
public class TauxSimules implements ServiceTaux {

    private static final Map<String, BigDecimal> TAUX;

    static {
        Map<String, BigDecimal> taux = new HashMap<>();
        taux.put("EUR", BigDecimal.ONE);
        taux.put("USD", new BigDecimal("0.90"));
        taux.put("GBP", new BigDecimal("1.20"));
        // Parité fixe : 1 euro vaut 655,957 francs CFA.
        taux.put("XOF", new BigDecimal("0.00152449017"));
        TAUX = Collections.unmodifiableMap(taux);
    }

    private final long attenteMillis;

    public TauxSimules(long attenteMillis) {
        this.attenteMillis = attenteMillis;
    }

    @Override
    public BigDecimal tauxVersEuro(String devise) {
        try {
            Thread.sleep(attenteMillis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Appel interrompu", e);
        }
        BigDecimal taux = TAUX.get(devise);
        if (taux == null) {
            throw new IllegalArgumentException("Devise inconnue : " + devise);
        }
        return taux;
    }
}
