package be.odisee.gamenighthub.security;

import be.odisee.gamenighthub.service.PasswordHasher;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import org.bouncycastle.crypto.generators.OpenBSDBCrypt;

/**
 * Hasht wachtwoorden met bcrypt (via Bouncy Castle).
 * De opgeslagen tekst bevat alles om later te controleren:
 *
 *   $2b$12$ + 22 tekens salt + 31 tekens hash      (samen 60 tekens)
 *    |   |
 *    |   cost: 2^12 = 4096 rondes
 *    versie van bcrypt
 */
public class BcryptPasswordHasher implements PasswordHasher {
    /** Cost 12: ± 0,25 s per hash op een gewone laptop. OWASP: minstens 10. */
    public static final int STANDAARD_COST = 12;
    private static final int SALT_BYTES = 16;     // bcrypt gebruikt altijd een salt van 16 bytes
    private static final int MAX_BYTES = 72;      // bcrypt negeert alles na 72 bytes

    private final int cost;
    private final SecureRandom random = new SecureRandom();   // NIET java.util.Random

    public BcryptPasswordHasher() {
        this(STANDAARD_COST);
    }

    /** Een lagere cost enkel in tests: zo blijven ze snel. */
    public BcryptPasswordHasher(int cost) {
        if (cost < 4 || cost > 31) {
            throw new IllegalArgumentException("cost moet tussen 4 en 31 liggen");
        }
        this.cost = cost;
    }

    @Override
    public String hash(String wachtwoord) {
        if (wachtwoord.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) {
            throw new IllegalArgumentException("wachtwoord mag hoogstens 72 bytes lang zijn");
        }
        byte[] salt = new byte[SALT_BYTES];
        random.nextBytes(salt);                                            // 1. nieuwe, willekeurige salt
        return OpenBSDBCrypt.generate("2b", wachtwoord.toCharArray(), salt, cost);  // 2. salt + cost + hash in één tekst
    }

    @Override
    public boolean matches(String wachtwoord, String opgeslagenHash) {
        if (wachtwoord == null || opgeslagenHash == null || opgeslagenHash.length() != 60) {
            return false;                                                  // geen geldige bcrypt-tekst
        }
        try {
            // leest salt en cost uit de opgeslagen tekst, hasht opnieuw en vergelijkt in constante tijd
            return OpenBSDBCrypt.checkPassword(opgeslagenHash, wachtwoord.toCharArray());
        } catch (IllegalArgumentException e) {
            return false;                                                  // bv. 'hash1' uit de startdata
        }
    }
}
