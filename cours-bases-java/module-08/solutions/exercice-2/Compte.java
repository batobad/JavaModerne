public class Compte {
    private int solde;

    public int getSolde() {
        return solde;
    }

    /** Ajoute un montant. Rend false, sans rien changer, s'il n'est pas positif. */
    public boolean deposer(int montant) {
        if (montant <= 0) {
            return false;
        }
        solde += montant;
        return true;
    }

    public static void main(String[] args) {
        Compte compte = new Compte();
        System.out.println(compte.deposer(100) + ", solde " + compte.getSolde());
        System.out.println(compte.deposer(-500) + ", solde " + compte.getSolde());
    }
}
