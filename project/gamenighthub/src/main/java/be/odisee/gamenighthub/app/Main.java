package be.odisee.gamenighthub.app;

import be.odisee.gamenighthub.model.Game;
import be.odisee.gamenighthub.model.Player;
import be.odisee.gamenighthub.model.Session;
import be.odisee.gamenighthub.model.User;
import be.odisee.gamenighthub.repository.GameRepository;
import be.odisee.gamenighthub.repository.SessionRepository;
import be.odisee.gamenighthub.repository.jdbc.MySQLGameRepository;
import be.odisee.gamenighthub.repository.jdbc.MySQLSessionRepository;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        GameRepository gameRepository = new MySQLGameRepository();
        SessionRepository sessionRepository = new MySQLSessionRepository();

        System.out.println("Spellencollectie (uit MySQL):");
        for (Game game : gameRepository.findAll()) {
            System.out.println("- " + game.getTitel() + " (" + game.getMinSpelers() + "-"
                    + game.getMaxSpelers() + " spelers, " + game.getGemiddeldeSpeelduur() + " min)");
        }

        // dezelfde gebruikers als in 01-schema.sql: e-mail is de sleutel
        Player sara = new Player("Sara", new User("Sara Peeters", "sara@mail.be", "hash1"));
        Player tom = new Player("Tom", new User("Tom Janssens", "tom@mail.be", "hash2"));
        Player lien = new Player("Lien", new User("Lien Maes", "lien@mail.be", "hash3"));

        Session avond = new Session(gameRepository.zoekOpTitel("Catan"), LocalDate.of(2026, 11, 20), "Bij Sara thuis");
        avond.voegSpelerToe(sara);
        avond.voegSpelerToe(tom);
        avond.voegSpelerToe(lien);
        avond.registreerUitslag(sara, 10, true);
        avond.registreerUitslag(tom, 8, false);
        avond.registreerUitslag(lien, 6, false);

        sessionRepository.save(avond);
        System.out.println("\nSessie bewaard. Aantal sessies in de databank: " + sessionRepository.findAll().size());
    }
}
