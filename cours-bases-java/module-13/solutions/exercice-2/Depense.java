import java.math.BigDecimal;
import java.time.LocalDate;

public class Depense {
    private final LocalDate date;
    private final String libelle;
    private final String departement;
    private final BigDecimal montant;

    public Depense(LocalDate date, String libelle, String departement, BigDecimal montant) {
        if (montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("montant incorrect : " + montant);
        }
        this.date = date;
        this.libelle = libelle;
        this.departement = departement;
        this.montant = montant;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    @Override
    public String toString() {
        return date + " " + libelle + " (" + departement + ") : " + montant;
    }
}
