package minibudget;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import minibudget.modele.Depense;

class RapportTest {
    private Rapport rapport;

    @BeforeEach
    void preparer() {
        rapport = new Rapport(List.of(
            depense("Salon", "Commercial", "6200.00"),
            depense("Écrans", "Informatique", "1500.50"),
            depense("Brochures", "Commercial", "780.25")
        ));
    }

    @Test
    void additionneToutesLesDepenses() {
        assertEquals(new BigDecimal("8480.75"), rapport.total());
    }

    @Test
    void regroupeParDepartement() {
        Map<String, BigDecimal> totaux = rapport.totalParDepartement();
        assertEquals(2, totaux.size());
        assertEquals(new BigDecimal("6980.25"), totaux.get("Commercial"));
    }

    @Test
    void signaleSeulementLesDepassements() {
        Map<String, BigDecimal> plafonds = new HashMap<>();
        plafonds.put("Commercial", new BigDecimal("6000.00"));
        plafonds.put("Informatique", new BigDecimal("1500.50"));

        Map<String, BigDecimal> depassements = rapport.depassements(plafonds);
        assertEquals(1, depassements.size());
        assertEquals(new BigDecimal("980.25"), depassements.get("Commercial"));
    }

    @Test
    void accepteUneListeVide() {
        Rapport vide = new Rapport(List.of());
        assertEquals(BigDecimal.ZERO, vide.total());
        assertEquals(0, vide.totalParDepartement().size());
    }

    private static Depense depense(String libelle, String departement, String montant) {
        return new Depense(LocalDate.of(2026, 1, 12), libelle, departement, new BigDecimal(montant));
    }
}
