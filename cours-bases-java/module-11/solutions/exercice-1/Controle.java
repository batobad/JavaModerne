import java.util.List;

public class Controle {
    private final Annonceur annonceur;

    public Controle(Annonceur annonceur) {
        this.annonceur = annonceur;
    }

    public void verifier(List<Integer> montants) {
        for (int montant : montants) {
            if (montant > 5000) {
                annonceur.annoncer("À valider : " + montant);
            }
        }
    }
}
