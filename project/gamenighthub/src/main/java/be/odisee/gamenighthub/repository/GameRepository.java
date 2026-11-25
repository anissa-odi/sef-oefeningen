package be.odisee.gamenighthub.repository;

import be.odisee.gamenighthub.model.Game;
import java.util.List;

public interface GameRepository {
    /** @return het spel, of null als de titel onbekend is */
    Game zoekOpTitel(String titel);

    /** @return alle spellen, alfabetisch op titel, of een lege lijst */
    List<Game> findAll();
}
