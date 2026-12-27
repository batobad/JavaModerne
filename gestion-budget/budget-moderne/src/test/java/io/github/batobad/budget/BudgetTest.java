package io.github.batobad.budget;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BudgetTest {

    private final Rapports rapports = new Rapports();
    private List<Depense> depenses;
    private List<DepenseConvertie> montants;

    @BeforeEach
    void preparer() throws IOException {
        try (InputStream source = getClass().getResourceAsStream("/depenses.csv")) {
            depenses = new LecteurDepenses().lire(source);
        }
        montants = new Convertisseur(new TauxSimules(Duration.ZERO)).enEuros(depenses);
    }

    @Test
    void litToutesLesDepenses() {
        assertEquals(8, depenses.size());
    }

    @Test
    void refuseUnTypeInconnu() {
        assertThrows(IllegalArgumentException.class,
                () -> new LecteurDepenses().lireLigne("DON;D1;x;2025-01-01;RH;1;y;EUR"));
    }

    @Test
    void refuseUnMontantNegatif() {
        assertThrows(IllegalArgumentException.class, () -> new Achat("D1", "x", LocalDate.of(2025, 1, 1),
                "RH", new BigDecimal("-1"), "y", "EUR"));
    }

    @Test
    void additionneParDepartementEnEuros() {
        Map<String, BigDecimal> totaux = rapports.totalParDepartement(montants);
        assertEquals(new BigDecimal("10080.00"), totaux.get("Informatique"));
        assertEquals(new BigDecimal("7601.60"), totaux.get("Commercial"));
        assertEquals(new BigDecimal("1200.00"), totaux.get("RH"));
    }

    @Test
    void signaleSeulementLesDepassements() {
        Map<String, BigDecimal> depassements = rapports.depassements(
                rapports.totalParDepartement(montants),
                Map.of("Commercial", new BigDecimal("7000")));
        assertEquals(Map.of("Commercial", new BigDecimal("601.60")), depassements);
    }

    @Test
    void calculeLesMoyennesGlissantes() {
        List<BigDecimal> valeurs = List.of(new BigDecimal("10"), new BigDecimal("20"), new BigDecimal("40"));
        assertEquals(List.of(new BigDecimal("15.00"), new BigDecimal("30.00")),
                rapports.moyennesGlissantes(valeurs, 2));
        assertEquals(List.of(), rapports.moyennesGlissantes(valeurs, 4));
    }

    @Test
    void trouveLaDerniereDepense() {
        assertEquals(depenses.get(7), rapports.derniereDepense(depenses).get());
        assertFalse(rapports.derniereDepense(List.of()).isPresent());
    }

    @Test
    void decritChaqueType() {
        assertEquals("Achat chez TechPro", rapports.decrire(depenses.get(0)));
        assertEquals("Abonnement annuel", rapports.decrire(depenses.get(1)));
        assertEquals("Déplacement de Awa Diallo (930 km)", rapports.decrire(depenses.get(2)));
    }

    @Test
    void produitDuJson() {
        assertEquals("{\n  \"departement\": \"RH\",\n  \"total\": 1200.00,\n  \"budget\": 2000\n}\n",
                rapports.enJson("RH", new BigDecimal("1200.00"), new BigDecimal("2000")));
    }

    @Test
    void nommeLeDemandeurSeulementDansSaPortee() {
        ScopedValue.where(Rapports.DEMANDEUR, "Awa").run(
                () -> assertEquals("Rapport de budget demandé par Awa", rapports.entete()));
        assertEquals("Rapport de budget demandé par un inconnu", rapports.entete());
    }

    @Test
    void raccourcitLaLigneDansLErreur() {
        var erreur = assertThrows(LigneInvalideException.class,
                () -> new LecteurDepenses().lireLigne("x".repeat(50)));
        assertEquals("Ligne invalide (8 colonnes attendues) : " + "x".repeat(40) + "…", erreur.getMessage());
    }

    @Test
    void afficheLeMemeBudgetDansPlusieursDevises() {
        BigDecimal budget = new BigDecimal("12000");
        assertEquals("12 000,00 €", afficher("EUR", budget));
        assertEquals("7 871 484 F CFA", afficher("XOF", budget));
        assertEquals("13 333,33 $US", afficher("USD", budget));
    }

    private String afficher(String code, BigDecimal euros) {
        BigDecimal taux = new TauxSimules(Duration.ZERO).tauxVersEuro(code);
        String texte = new Monnaie(Currency.getInstance(code), taux, Locale.FRANCE).formater(euros);
        // NumberFormat utilise des espaces insécables : on les remplace pour comparer.
        return texte.replace('\u202f', ' ').replace('\u00a0', ' ');
    }
}
