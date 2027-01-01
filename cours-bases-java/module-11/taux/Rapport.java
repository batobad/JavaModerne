public class Rapport {
    private final ServiceTaux service;

    public Rapport(ServiceTaux service) {
        this.service = service;
    }

    public int enMonnaieLocale(int montant, String devise) {
        return montant * service.taux(devise);
    }
}
