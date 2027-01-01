public class Application {

    public static void main(String[] args) {
        Rapport essai = new Rapport(new TauxFixes());
        System.out.println("Avec TauxFixes : " + essai.enMonnaieLocale(200, "EUR"));

        TauxEnTable table = new TauxEnTable();
        table.definir("EUR", 11);
        Rapport reel = new Rapport(table);
        System.out.println("Avec TauxEnTable : " + reel.enMonnaieLocale(200, "EUR"));
    }
}
