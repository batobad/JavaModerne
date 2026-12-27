package io.github.batobad.budget;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/** Un achat ponctuel auprès d'un fournisseur. */
public final class Achat extends Depense {

    private final BigDecimal prix;
    private final String fournisseur;

    public Achat(String id, String libelle, LocalDate date, String departement,
            BigDecimal prix, String fournisseur, String devise) {
        super(id, libelle, date, departement, devise);
        if (prix.signum() <= 0) {
            throw new IllegalArgumentException("Le prix doit être positif");
        }
        this.prix = prix;
        this.fournisseur = fournisseur;
    }

    public BigDecimal getPrix() {
        return prix;
    }

    public String getFournisseur() {
        return fournisseur;
    }

    @Override
    public BigDecimal getMontant() {
        return prix;
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) {
            return false;
        }
        Achat autre = (Achat) o;
        return Objects.equals(prix, autre.prix) && Objects.equals(fournisseur, autre.fournisseur);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), prix, fournisseur);
    }

    @Override
    public String toString() {
        return "Achat{id=" + getId() + ", libelle=" + getLibelle() + ", prix=" + prix + ", fournisseur=" + fournisseur + "}";
    }
}
