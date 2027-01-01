public class Depense {
    private final String libelle;
    private final int montant;

    public Depense(String libelle, int montant) {
        if (libelle == null || libelle.trim().isEmpty()) {
            throw new IllegalArgumentException("Le libellé est obligatoire");
        }
        if (montant <= 0) {
            throw new IllegalArgumentException("Montant incorrect pour " + libelle + " : " + montant);
        }
        this.libelle = libelle;
        this.montant = montant;
    }

    public int getMontant() {
        return montant;
    }
}
