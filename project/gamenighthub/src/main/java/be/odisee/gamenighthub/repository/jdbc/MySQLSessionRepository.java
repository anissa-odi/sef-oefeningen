package be.odisee.gamenighthub.repository.jdbc;

import be.odisee.gamenighthub.model.Game;
import be.odisee.gamenighthub.model.Player;
import be.odisee.gamenighthub.model.Score;
import be.odisee.gamenighthub.model.Session;
import be.odisee.gamenighthub.model.User;
import be.odisee.gamenighthub.repository.SessionRepository;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MySQLSessionRepository implements SessionRepository {

    /** Bewaart de sessie, de deelnemers en de scores in EEN transactie: alles of niets. */
    @Override
    public void save(Session session) {
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int sessieId = bewaarSessie(conn, session);
                for (Player speler : session.getSpelers()) {
                    bewaarDeelname(conn, sessieId, zoekSpelerId(conn, speler));
                }
                for (Score score : session.getScores()) {
                    bewaarScore(conn, sessieId, zoekSpelerId(conn, score.getSpeler()), score);
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RepositoryException("kon sessie niet bewaren", e);
        }
    }

    private int bewaarSessie(Connection conn, Session session) throws SQLException {
        String sql = "INSERT INTO sessie (spel_id, datum, locatie) "
                + "VALUES ((SELECT id FROM spel WHERE titel = ?), ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, session.getGame().getTitel());
            stmt.setDate(2, Date.valueOf(session.getDatum()));
            stmt.setString(3, session.getLocatie());
            stmt.executeUpdate();
            try (ResultSet sleutels = stmt.getGeneratedKeys()) {
                sleutels.next();
                return sleutels.getInt(1);
            }
        }
    }

    private int zoekSpelerId(Connection conn, Player speler) throws SQLException {
        String sql = "SELECT s.id FROM speler s JOIN gebruiker g ON s.gebruiker_id = g.id WHERE g.email = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, speler.getUser().getEmail());
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("onbekende speler: " + speler.getUser().getEmail());
                }
                return rs.getInt(1);
            }
        }
    }

    private void bewaarDeelname(Connection conn, int sessieId, int spelerId) throws SQLException {
        String sql = "INSERT INTO deelname (sessie_id, speler_id) VALUES (?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sessieId);
            stmt.setInt(2, spelerId);
            stmt.executeUpdate();
        }
    }

    private void bewaarScore(Connection conn, int sessieId, int spelerId, Score score) throws SQLException {
        String sql = "INSERT INTO score (sessie_id, speler_id, punten, gewonnen) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sessieId);
            stmt.setInt(2, spelerId);
            stmt.setInt(3, score.getPunten());
            stmt.setBoolean(4, score.isGewonnen());
            stmt.executeUpdate();
        }
    }

    /** Uitdaging: bouwt elke sessie opnieuw op, met spel, deelnemers en scores. */
    @Override
    public List<Session> findAll() {
        String sessiesSql = "SELECT se.id, se.datum, se.locatie, sp.titel, sp.min_spelers, sp.max_spelers, sp.speelduur "
                + "FROM sessie se JOIN spel sp ON se.spel_id = sp.id ORDER BY se.datum, se.id";
        String deelnemersSql = "SELECT pl.id, pl.bijnaam, g.naam, g.email, g.wachtwoord_hash, sc.punten, sc.gewonnen "
                + "FROM deelname d "
                + "JOIN speler pl ON d.speler_id = pl.id "
                + "JOIN gebruiker g ON pl.gebruiker_id = g.id "
                + "LEFT JOIN score sc ON sc.sessie_id = d.sessie_id AND sc.speler_id = d.speler_id "
                + "WHERE d.sessie_id = ? ORDER BY pl.id";
        List<Session> sessies = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement sessiesStmt = conn.prepareStatement(sessiesSql);
             ResultSet rs = sessiesStmt.executeQuery();
             PreparedStatement deelnemersStmt = conn.prepareStatement(deelnemersSql)) {
            while (rs.next()) {
                Game game = new Game(rs.getString("titel"), rs.getInt("min_spelers"),
                        rs.getInt("max_spelers"), rs.getInt("speelduur"));
                Session sessie = new Session(game, rs.getDate("datum").toLocalDate(), rs.getString("locatie"));
                deelnemersStmt.setInt(1, rs.getInt("id"));
                try (ResultSet drs = deelnemersStmt.executeQuery()) {
                    while (drs.next()) {
                        User user = new User(drs.getString("naam"), drs.getString("email"), drs.getString("wachtwoord_hash"));
                        Player speler = new Player(drs.getString("bijnaam"), user);
                        sessie.voegSpelerToe(speler);
                        int punten = drs.getInt("punten");
                        if (!drs.wasNull()) {
                            sessie.registreerUitslag(speler, punten, drs.getBoolean("gewonnen"));
                        }
                    }
                }
                sessies.add(sessie);
            }
            return sessies;
        } catch (SQLException e) {
            throw new RepositoryException("kon sessies niet ophalen", e);
        }
    }
}
