package be.odisee.gamenighthub.service;

import be.odisee.gamenighthub.security.HmacOndertekenaar;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Maakt een link waarmee een speler zijn deelname aan een sessie bevestigt,
 * zonder aan te melden. De handtekening (sig) zorgt dat niemand de link kan
 * aanpassen, bv. het e-mailadres van iemand anders invullen.
 */
public class UitnodigingsLinkService {
    private static final String BASIS = "https://gamenighthub.example/bevestig";

    private final HmacOndertekenaar ondertekenaar;

    public UitnodigingsLinkService(HmacOndertekenaar ondertekenaar) {
        this.ondertekenaar = ondertekenaar;
    }

    public String maakLink(int sessieId, String email) {
        String gegevens = gegevens(sessieId, email);
        return BASIS + "?" + gegevens + "&sig=" + ondertekenaar.onderteken(gegevens);
    }

    /** true als de link niet gewijzigd werd sinds hij gemaakt is. */
    public boolean isGeldig(String link) {
        if (link == null || !link.startsWith(BASIS + "?")) {
            return false;
        }
        String query = link.substring(BASIS.length() + 1);
        int sig = query.lastIndexOf("&sig=");
        if (sig < 0) {
            return false;
        }
        return ondertekenaar.isGeldig(query.substring(0, sig), query.substring(sig + "&sig=".length()));
    }

    private static String gegevens(int sessieId, String email) {
        return "sessie=" + sessieId + "&email=" + URLEncoder.encode(email, StandardCharsets.UTF_8);
    }
}
