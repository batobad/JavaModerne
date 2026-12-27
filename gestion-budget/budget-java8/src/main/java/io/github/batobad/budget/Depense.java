package io.github.batobad.budget;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/** Une dépense de l'entreprise. Chaque sous-classe calcule son montant à sa façon. */
public abstract class Depense {

    private final String id;
    private final String libelle;
    private final LocalDate date;
    private final String departement;
    private final String devise;

    protected Depense(String id, String libelle, LocalDate date, String departement, String devise) {
        this.id = Objects.requireNonNull(id, "id");
        this.libelle = Objects.requireNonNull(libelle, "libelle");
        this.date = Objects.requireNonNull(date, "date");
        this.departement = Objects.requireNonNull(departement, "departement");
        this.devise = Objects.requireNonNull(devise, "devise");
    }

    public String getId() {
        return id;
    }

    public String getLibelle() {
        return libelle;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getDepartement() {
        return departement;
    }

    public String getDevise() {
        return devise;
    }

    /** Montant total, dans la devise de la dépense. */
    public abstract BigDecimal getMontant();

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Depense autre = (Depense) o;
        return id.equals(autre.id)
                && libelle.equals(autre.libelle)
                && date.equals(autre.date)
                && departement.equals(autre.departement)
                && devise.equals(autre.devise);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, libelle, date, departement, devise);
    }
}
