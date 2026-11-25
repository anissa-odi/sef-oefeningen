package be.odisee.gamenighthub.repository.jdbc;

/** Een databankfout, verpakt zodat de rest van de applicatie geen SQLException hoeft te kennen. */
public class RepositoryException extends RuntimeException {
    public RepositoryException(String boodschap, Throwable oorzaak) {
        super(boodschap, oorzaak);
    }
}
