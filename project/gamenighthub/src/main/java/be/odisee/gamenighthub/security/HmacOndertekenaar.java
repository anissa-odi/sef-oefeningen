package be.odisee.gamenighthub.security;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Ondertekent berichten met HMAC-SHA256: een hash van het bericht, gemengd met een geheime sleutel.
 * Wie de sleutel niet kent, kan geen geldige handtekening maken. Zo merk je of een bericht gewijzigd werd.
 * Het bericht zelf blijft LEESBAAR: HMAC is geen encryptie.
 */
public class HmacOndertekenaar {
    private static final String ALGORITME = "HmacSHA256";
    private static final int MIN_LENGTE = 32;

    private final SecretKeySpec sleutel;

    public HmacOndertekenaar(String sleutel) {
        if (sleutel == null || sleutel.length() < MIN_LENGTE) {
            throw new IllegalArgumentException("de sleutel moet minstens " + MIN_LENGTE + " tekens lang zijn");
        }
        this.sleutel = new SecretKeySpec(sleutel.getBytes(StandardCharsets.UTF_8), ALGORITME);
    }

    /** De sleutel is een secret: hij komt uit de omgeving, niet uit de code. */
    public static HmacOndertekenaar uitOmgeving(String naam) {
        String waarde = System.getenv(naam);
        if (waarde == null || waarde.isBlank()) {
            throw new IllegalStateException("Environment variable " + naam + " ontbreekt");
        }
        return new HmacOndertekenaar(waarde);
    }

    /** De handtekening als tekst die in een link past (Base64-URL). */
    public String onderteken(String bericht) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(berekenMac(bericht));
    }

    public boolean isGeldig(String bericht, String handtekening) {
        if (bericht == null || handtekening == null) {
            return false;
        }
        byte[] verwacht = onderteken(bericht).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(verwacht, handtekening.getBytes(StandardCharsets.UTF_8));   // constante tijd
    }

    private byte[] berekenMac(String bericht) {
        try {
            Mac mac = Mac.getInstance(ALGORITME);
            mac.init(sleutel);
            return mac.doFinal(bericht.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException("HMAC-SHA256 is niet beschikbaar", e);
        }
    }
}
