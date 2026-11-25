-- GameNight Hub: schema en startdata
-- Wordt automatisch uitgevoerd bij de EERSTE start van de container (lege datadir).

CREATE TABLE gebruiker (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    naam            VARCHAR(100) NOT NULL,
    email           VARCHAR(150) NOT NULL UNIQUE,
    wachtwoord_hash VARCHAR(255) NOT NULL
);

CREATE TABLE speler (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    bijnaam      VARCHAR(50) NOT NULL,
    gebruiker_id INT NOT NULL UNIQUE,
    FOREIGN KEY (gebruiker_id) REFERENCES gebruiker(id)
);

CREATE TABLE spel (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    titel        VARCHAR(100) NOT NULL UNIQUE,
    min_spelers  INT NOT NULL,
    max_spelers  INT NOT NULL,
    speelduur    INT NOT NULL,                 -- gemiddelde speelduur in minuten
    CHECK (min_spelers >= 1),
    CHECK (max_spelers >= min_spelers),
    CHECK (speelduur > 0)
);

CREATE TABLE sessie (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    spel_id  INT NOT NULL,
    datum    DATE NOT NULL,
    locatie  VARCHAR(100) NOT NULL,
    FOREIGN KEY (spel_id) REFERENCES spel(id)
);

-- welke speler neemt deel aan welke sessie (veel-op-veel)
CREATE TABLE deelname (
    sessie_id INT NOT NULL,
    speler_id INT NOT NULL,
    PRIMARY KEY (sessie_id, speler_id),
    FOREIGN KEY (sessie_id) REFERENCES sessie(id),
    FOREIGN KEY (speler_id) REFERENCES speler(id)
);

-- de uitslag: enkel voor wie deelneemt
CREATE TABLE score (
    sessie_id INT NOT NULL,
    speler_id INT NOT NULL,
    punten    INT NOT NULL,
    gewonnen  BOOLEAN NOT NULL,
    PRIMARY KEY (sessie_id, speler_id),
    FOREIGN KEY (sessie_id, speler_id) REFERENCES deelname(sessie_id, speler_id),
    CHECK (punten >= 0)
);

-- startdata --------------------------------------------------------------

INSERT INTO gebruiker (naam, email, wachtwoord_hash) VALUES
    ('Sara Peeters', 'sara@mail.be', 'hash1'),
    ('Tom Janssens', 'tom@mail.be',  'hash2'),
    ('Lien Maes',    'lien@mail.be', 'hash3');

INSERT INTO speler (bijnaam, gebruiker_id) VALUES
    ('Sara', 1), ('Tom', 2), ('Lien', 3);

INSERT INTO spel (titel, min_spelers, max_spelers, speelduur) VALUES
    ('Catan',             3, 4,  90),
    ('Uno',               2, 10, 20),
    ('Dobble',            2, 8,  15),
    ('Codenames',         4, 8,  15),
    ('Ticket to Ride',    2, 5,  60),
    ('Azul',              2, 4,  40),
    ('Carcassonne',       2, 5,  45),
    ('7 Wonders',         3, 7,  30),
    ('Pandemic',          2, 4,  45),
    ('Exploding Kittens', 2, 5,  15),
    ('Wingspan',          1, 5,  70),
    ('Dixit',             3, 8,  30);
