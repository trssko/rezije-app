CREATE TABLE korisnik (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    lozinka_hash VARCHAR(255) NOT NULL,
    ime VARCHAR(100) NOT NULL,
    prezime VARCHAR(100) NOT NULL,
    sprat VARCHAR(50),
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE kategorija (
    id BIGSERIAL PRIMARY KEY,
    naziv VARCHAR(100) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE trosak (
    id BIGSERIAL PRIMARY KEY,
    kategorija_id BIGINT NOT NULL REFERENCES kategorija(id),
    kreirao_korisnik_id BIGINT NOT NULL REFERENCES korisnik(id),
    duguje_korisnik_id BIGINT NOT NULL REFERENCES korisnik(id),
    iznos NUMERIC(10, 2) NOT NULL,
    mjesec SMALLINT NOT NULL CHECK (mjesec BETWEEN 1 AND 12),
    godina SMALLINT NOT NULL,
    placeno BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE notifikacija (
    id BIGSERIAL PRIMARY KEY,
    posiljalac_id BIGINT NOT NULL REFERENCES korisnik(id),
    primalac_id BIGINT NOT NULL REFERENCES korisnik(id),
    trosak_id BIGINT REFERENCES trosak(id),
    poruka VARCHAR(500),
    procitano BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_trosak_kategorija ON trosak(kategorija_id);
CREATE INDEX idx_trosak_kreirao ON trosak(kreirao_korisnik_id);
CREATE INDEX idx_trosak_duguje ON trosak(duguje_korisnik_id);
CREATE INDEX idx_notifikacija_posiljalac ON notifikacija(posiljalac_id);
CREATE INDEX idx_notifikacija_primalac ON notifikacija(primalac_id);
CREATE INDEX idx_notifikacija_trosak ON notifikacija(trosak_id);
