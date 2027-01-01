public class Note {
    private final int valeur;

    public Note(int valeur) {
        if (valeur < 0 || valeur > 20) {
            throw new IllegalArgumentException("Une note va de 0 à 20, et non " + valeur);
        }
        this.valeur = valeur;
    }

    public int getValeur() {
        return valeur;
    }

    public static void main(String[] args) {
        System.out.println(new Note(15).getValeur());
        try {
            System.out.println(new Note(25).getValeur());
        } catch (IllegalArgumentException e) {
            System.out.println("Refusée : " + e.getMessage());
        }
    }
}
