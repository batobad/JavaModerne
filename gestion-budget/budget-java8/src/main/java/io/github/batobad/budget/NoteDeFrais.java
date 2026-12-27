package io.github.batobad.budget;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/** Un déplacement remboursé au kilomètre. */
public final class NoteDeFrais extends Depense {

    /** Tarif fictif, choisi pour les exercices. */
    public static final BigDecimal TARIF_KILOMETRE = new BigDecimal("0.50");

    private final int kilometres;
    private final String employe;

    public NoteDeFrais(String id, String libelle, LocalDate date, String departement,
            int kilometres, String employe, String devise) {
        super(id, libelle, date, departement, devise);
        if (kilometres <= 0) {
            throw new IllegalArgumentException("La distance doit être positive");
        }
        this.kilometres = kilometres;
        this.employe = employe;
    }

    public int getKilometres() {
        return kilometres;
    }

    public String getEmploye() {
        return employe;
    }

    @Override
    public BigDecimal getMontant() {
        return TARIF_KILOMETRE.multiply(BigDecimal.valueOf(kilometres));
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            return false;
        }
        NoteDeFrais autre = (NoteDeFrais) o;
        return Objects.equals(kilometres, autre.kilometres) && Objects.equals(employe, autre.employe);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), kilometres, employe);
    }

    @Override
    public String toString() {
        return "NoteDeFrais{id=" + getId() + ", libelle=" + getLibelle() + ", kilometres=" + kilometres + ", employe=" + employe + "}";
    }
}
