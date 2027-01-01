public class Abonnement extends Depense {
    private final int prixParMois;
    private final int mois;

    public Abonnement(String libelle, String departement, int prixParMois, int mois) {
        super(libelle, departement);
        this.prixParMois = prixParMois;
        this.mois = mois;
    }

    public int getMois() {
        return mois;
    }

    @Override
    public int montant() {
        return prixParMois * mois;
    }
}
