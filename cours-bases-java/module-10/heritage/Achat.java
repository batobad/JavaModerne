public class Achat extends Depense {
    private final int montant;

    public Achat(String libelle, String departement, int montant) {
        super(libelle, departement);
        this.montant = montant;
    }

    @Override
    public int montant() {
        return montant;
    }
}
