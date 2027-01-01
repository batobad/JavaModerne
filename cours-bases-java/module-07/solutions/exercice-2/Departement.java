public class Departement {
    String nom;
    int plafond;

    Departement(String nom, int plafond) {
        this.nom = nom;
        this.plafond = plafond;
    }

    int depassement(int total) {
        return total > plafond ? total - plafond : 0;
    }
}
