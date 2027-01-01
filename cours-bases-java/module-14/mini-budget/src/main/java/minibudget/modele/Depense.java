package minibudget.modele;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Une dépense d'un département. Elle ne change plus après sa création. */
public class Depense {
    private final LocalDate date;
    private final String libelle;
    private final String departement;
    private final BigDecimal montant;

    public Depense(LocalDate date, String libelle, String departement, BigDecimal montant) {
        if (libelle.trim().isEmpty()) {
            throw new IllegalArgumentException("libellé absent");
        }
        if (departement.trim().isEmpty()) {
            throw new IllegalArgumentException("département absent");
        }
        if (montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("montant incorrect : " + montant);
        }
        this.date = date;
        this.libelle = libelle;
        this.departement = departement;
        this.montant = montant;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getDepartement() {
        return departement;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    @Override
    public String toString() {
        return date + " " + libelle + " (" + departement + ") : " + montant;
    }
}
