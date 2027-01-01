package minibudget;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PlafondTest {
    private Plafond plafond;

    @BeforeEach
    void preparer() {
        plafond = new Plafond(6000);
    }

    @Test
    void sousLePlafond() {
        assertEquals(0, plafond.depassement(5000));
    }

    @Test
    void auDessusDuPlafond() {
        assertEquals(980, plafond.depassement(6980));
    }

    @Test
    void exactementAuPlafond() {
        assertEquals(0, plafond.depassement(6000));
    }

    @Test
    void plafondNegatifRefuse() {
        try {
            new Plafond(-1);
        } catch (IllegalArgumentException e) {
            assertEquals("Plafond négatif : -1", e.getMessage());
            return;
        }
        fail("Un plafond négatif doit être refusé");
    }
}
