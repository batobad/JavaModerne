package minibudget;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import minibudget.modele.Depense;

class LecteurDepensesTest {

    @Test
    void litUneDepenseEtIgnoreLesLignesVides() throws IOException {
        List<Depense> depenses = lire("\n2026-02-20;Écrans;Informatique;1500.50\n\n");
        assertEquals(1, depenses.size());
        assertEquals("Écrans", depenses.get(0).getLibelle());
        assertEquals(new BigDecimal("1500.50"), depenses.get(0).getMontant());
    }

    @Test
    void donneLeNumeroDeLaLigneIncorrecte() throws IOException {
        verifierRefus("\n2026-02-31;Salon;Commercial;6200.00", "Ligne 2 : date incorrecte : 2026-02-31");
    }

    @Test
    void refuseUnMontantNegatif() throws IOException {
        verifierRefus("2026-02-03;Salon;Commercial;-5.00", "Ligne 1 : montant incorrect : -5.00");
    }

    @Test
    void refuseUneLigneIncomplete() throws IOException {
        verifierRefus("2026-03-18;Forum emploi;RH", "Ligne 1 : 4 valeurs attendues, 3 trouvées");
    }

    private static void verifierRefus(String texte, String messageAttendu) throws IOException {
        try {
            lire(texte);
        } catch (LigneInvalideException e) {
            assertEquals(messageAttendu, e.getMessage());
            return;
        }
        fail("La ligne aurait dû être refusée");
    }

    private static List<Depense> lire(String texte) throws IOException {
        return new LecteurDepenses().lire(new BufferedReader(new StringReader(texte)));
    }
}
