public class NoteDeFrais extends Depense {
    private static final int TARIF_KILOMETRE = 2;

    private final int kilometres;

    public NoteDeFrais(String libelle, String departement, int kilometres) {
        super(libelle, departement);
        this.kilometres = kilometres;
    }

    @Override
    public int montant() {
        return kilometres * TARIF_KILOMETRE;
    }
}
