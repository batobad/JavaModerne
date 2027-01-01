import java.util.Objects;

public class Depense {
    private final String libelle;
    private final int montant;

    public Depense(String libelle, int montant) {
        this.libelle = libelle;
        this.montant = montant;
    }

    @Override
    public boolean equals(Object autre) {
        if (this == autre) {
            return true;
        }
        if (autre == null || getClass() != autre.getClass()) {
            return false;
        }
        Depense depense = (Depense) autre;
        return montant == depense.montant && Objects.equals(libelle, depense.libelle);
    }

    @Override
    public int hashCode() {
        return Objects.hash(libelle, montant);
    }

    @Override
    public String toString() {
        return libelle + " : " + montant;
    }
}
