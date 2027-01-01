public class Depense {
    String sorte;
    String libelle;
    int montant;        // seulement pour un achat
    int prixParMois;    // seulement pour un abonnement
    int mois;           // seulement pour un abonnement
    int kilometres;     // seulement pour une note de frais

    int calculer() {
        if (sorte.equals("achat")) {
            return montant;
        } else if (sorte.equals("abonnement")) {
            return prixParMois * mois;
        } else {
            return kilometres * 2;
        }
    }
}
