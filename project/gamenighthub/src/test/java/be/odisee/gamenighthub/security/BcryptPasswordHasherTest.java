package be.odisee.gamenighthub.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BcryptPasswordHasherTest {
    private BcryptPasswordHasher hasher;

    @BeforeEach
    void setUp() {
        hasher = new BcryptPasswordHasher(4);   // laagste cost: de tests blijven snel
    }

    @Test
    void hash_zelfdeWachtwoordTweeKeer_geeftVerschillendeHashes() {
        assertNotEquals(hasher.hash("geheim123"), hasher.hash("geheim123"));   // dankzij de salt
    }

    @Test
    void matches_juistWachtwoord_geeftTrue() {
        String hash = hasher.hash("geheim123");

        assertTrue(hasher.matches("geheim123", hash));
    }

    @Test
    void matches_foutWachtwoord_geeftFalse() {
        String hash = hasher.hash("geheim123");

        assertFalse(hasher.matches("geheim124", hash));
    }

    // ===== extra in de modeloplossing =====

    @Test
    void hash_standaardConstructor_gebruiktCost12() {
        assertTrue(new BcryptPasswordHasher().hash("geheim123").startsWith("$2b$12$"));
    }

    @Test
    void matches_ongeldigeOpgeslagenHash_geeftFalseZonderException() {
        assertFalse(hasher.matches("geheim123", "hash1"));   // zoals Sara in de startdata
    }

    @Test
    void matches_hashUitAndereLibrary_geeftTrue() {
        // gemaakt met de Python-library bcrypt: het formaat is overal hetzelfde
        String doorPython = "$2b$04$xD57x9WMnT/eJ5w00kZUg.O.kceyuRC4JAkENX/YNBIBQtO3Gufhi";

        assertTrue(hasher.matches("geheim123", doorPython));
    }

    @Test
    void hash_wachtwoordLangerDan72Bytes_gooitException() {
        assertThrows(IllegalArgumentException.class, () -> hasher.hash("x".repeat(73)));
    }
}
