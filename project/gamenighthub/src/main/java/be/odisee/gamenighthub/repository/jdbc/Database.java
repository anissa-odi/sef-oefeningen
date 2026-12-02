package be.odisee.gamenighthub.repository.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Eén plaats waar staat hoe we met de databank verbinden.
 * Het wachtwoord komt uit een environment variable, niet uit de code:
 * wat in Git staat, is niet geheim.
 */
public final class Database {
    // geen geheimen: een vaste waarde is hier geen probleem
    private static final String URL = "jdbc:mysql://localhost:3307/gamenighthub";
    private static final String GEBRUIKER = "root";

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        String wachtwoord = System.getenv("DB_PASSWORD");   // geheim: uit de omgeving
        if (wachtwoord == null || wachtwoord.isBlank()) {
            throw new IllegalStateException("Environment variable DB_PASSWORD ontbreekt. "
                    + "Zet ze in je run-configuratie in IntelliJ (zie .env.example).");
        }
        return DriverManager.getConnection(URL, GEBRUIKER, wachtwoord);
    }
}
