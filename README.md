# GameNight Hub

## Lokaal opstarten

1. Kopieer `.env.example` naar `.env` en vul een nieuw, sterk wachtwoord in (lang, letters en cijfers).
   `.env` staat in `.gitignore`: commit het **nooit**.
2. Start de databank en de suggestie-service: `docker compose up -d --build`.
   Wijzigde je het wachtwoord in `.env` nadat de databank al bestond? MySQL stelt het wachtwoord enkel in bij de
   eerste start: `docker compose down -v` (alle data weg) en opnieuw `up`.
3. Java in IntelliJ: Run → Edit Configurations → `Main` (en `AanmeldDemo`) → **Environment variables**:
   `DB_PASSWORD=<waarde van MYSQL_ROOT_PASSWORD uit .env>`.

## Kwaliteit en security

- `build-en-test`: alle unit tests (Maven test).
- `statische-analyse`: SpotBugs met FindSecBugs. Ernstige meldingen (`spotbugs-ernstig.xml`) laten de build falen,
  de andere security-meldingen (`spotbugs-security.xml`) verschijnen als waarschuwing.
