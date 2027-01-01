/** Des taux qui ne changent jamais, pour essayer le programme. */
public class TauxFixes implements ServiceTaux {

    @Override
    public int taux(String devise) {
        return devise.equals("EUR") ? 10 : 1;
    }
}
