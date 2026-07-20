INSERT INTO korisnik (email, lozinka_hash, ime, prezime, sprat) VALUES
    ('elvir@rezije.ba', '$2a$10$abcdefghijklmnopqrstuuVzS7QwF8y2Nn6xGZ9Y1s0mR3pQe6Kfa', 'Elvir', 'Hodžić', 'Prizemlje'),
    ('emir@rezije.ba', '$2a$10$abcdefghijklmnopqrstuuVzS7QwF8y2Nn6xGZ9Y1s0mR3pQe6Kfa', 'Emir', 'Kovač', '1. sprat'),
    ('edin@rezije.ba', '$2a$10$abcdefghijklmnopqrstuuVzS7QwF8y2Nn6xGZ9Y1s0mR3pQe6Kfa', 'Edin', 'Delić', '2. sprat');

INSERT INTO kategorija (naziv) VALUES
    ('Struja'),
    ('Voda'),
    ('Kablovska i internet'),
    ('Smeće');

INSERT INTO trosak (kategorija_id, kreirao_korisnik_id, duguje_korisnik_id, iznos, mjesec, godina, placeno)
SELECT
    (SELECT id FROM kategorija WHERE naziv = 'Kablovska i internet'),
    (SELECT id FROM korisnik WHERE email = 'elvir@rezije.ba'),
    (SELECT id FROM korisnik WHERE email = 'edin@rezije.ba'),
    60.00, 6, 2026, false
UNION ALL
SELECT
    (SELECT id FROM kategorija WHERE naziv = 'Struja'),
    (SELECT id FROM korisnik WHERE email = 'edin@rezije.ba'),
    (SELECT id FROM korisnik WHERE email = 'elvir@rezije.ba'),
    45.50, 7, 2026, false
UNION ALL
SELECT
    (SELECT id FROM kategorija WHERE naziv = 'Smeće'),
    (SELECT id FROM korisnik WHERE email = 'emir@rezije.ba'),
    (SELECT id FROM korisnik WHERE email = 'elvir@rezije.ba'),
    15.00, 6, 2026, true;

INSERT INTO notifikacija (posiljalac_id, primalac_id, trosak_id, poruka)
SELECT
    tr.kreirao_korisnik_id,
    tr.duguje_korisnik_id,
    tr.id,
    'Molim uplati svoj dio za ' || k.naziv || '.'
FROM trosak tr
JOIN kategorija k ON k.id = tr.kategorija_id
WHERE tr.placeno = false;
