package be.odisee.gamenighthub.app;

import be.odisee.gamenighthub.security.HmacOndertekenaar;
import be.odisee.gamenighthub.service.UitnodigingsLinkService;

/** Maakt een uitnodigingslink en toont wat er gebeurt als iemand hem aanpast. */
public class UitnodigingDemo {
    public static void main(String[] args) {
        UitnodigingsLinkService service =
                new UitnodigingsLinkService(HmacOndertekenaar.uitOmgeving("GNH_HMAC_SLEUTEL"));

        String link = service.maakLink(12, "sara@mail.be");
        System.out.println("Link voor Sara:  " + link);
        System.out.println("Geldig?          " + service.isGeldig(link));

        String vervalst = link.replace("sara%40mail.be", "tom%40mail.be");
        System.out.println("Tom past aan:    " + vervalst);
        System.out.println("Geldig?          " + service.isGeldig(vervalst));
    }
}
