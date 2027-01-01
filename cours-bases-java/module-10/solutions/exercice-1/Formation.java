public class Formation extends Depense {
    private final int prixParPersonne;
    private final int participants;

    public Formation(String libelle, String departement, int prixParPersonne, int participants) {
        super(libelle, departement);
        this.prixParPersonne = prixParPersonne;
        this.participants = participants;
    }

    @Override
    public int montant() {
        return prixParPersonne * participants;
    }
}
