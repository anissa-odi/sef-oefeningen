package be.odisee.gamenighthub.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import be.odisee.gamenighthub.security.HmacOndertekenaar;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UitnodigingsLinkServiceTest {
    private UitnodigingsLinkService service;

    @BeforeEach
    void setUp() {
        // echte ondertekenaar met een testsleutel (de echte sleutel komt uit de omgeving)
        service = new UitnodigingsLinkService(new HmacOndertekenaar("testsleutel-van-minstens-32-tekens-lang"));
    }

    @Test
    void isGeldig_ongewijzigdeLink_geeftTrue() {
        assertTrue(service.isGeldig(service.maakLink(12, "sara@mail.be")));
    }

    @Test
    void isGeldig_anderEmailIngevuld_geeftFalse() {
        String vervalst = service.maakLink(12, "sara@mail.be").replace("sara%40mail.be", "tom%40mail.be");

        assertFalse(service.isGeldig(vervalst));
    }

    @Test
    void isGeldig_andereSessieIngevuld_geeftFalse() {
        String vervalst = service.maakLink(12, "sara@mail.be").replace("sessie=12", "sessie=13");

        assertFalse(service.isGeldig(vervalst));
    }

    @Test
    void isGeldig_zonderHandtekening_geeftFalse() {
        assertFalse(service.isGeldig("https://gamenighthub.example/bevestig?sessie=12&email=sara%40mail.be"));
    }
}
