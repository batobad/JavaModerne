package io.github.batobad.budget;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/** Un abonnement payé chaque mois. */
public final class Abonnement extends Depense {

    private final BigDecimal mensualite;
    private final int mois;

    public Abonnement(String id, String libelle, LocalDate date, String departement,
            BigDecimal mensualite, int mois, String devise) {
        super(id, libelle, date, departement, devise);
        if (mensualite.signum() <= 0 || mois <= 0) {
            throw new IllegalArgumentException("La mensualité et la durée doivent être positives");
        }
        this.mensualite = mensualite;
        this.mois = mois;
    }

    public BigDecimal getMensualite() {
        return mensualite;
    }

    public int getMois() {
        return mois;
    }

    @Override
    public BigDecimal getMontant() {
        return mensualite.multiply(BigDecimal.valueOf(mois));
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            return false;
        }
        Abonnement autre = (Abonnement) o;
        return Objects.equals(mensualite, autre.mensualite) && Objects.equals(mois, autre.mois);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), mensualite, mois);
    }

    @Override
    public String toString() {
        return "Abonnement{id=" + getId() + ", libelle=" + getLibelle() + ", mensualite=" + mensualite + ", mois=" + mois + "}";
    }
}
