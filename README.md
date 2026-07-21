# RezijeApp

Web/PWA aplikacija za praćenje kućnih troškova (režija) i komunikaciju između
ukućana koji dijele istu kuću/domaćinstvo.

Model: svako domaćinstvo ima više ravnopravnih članova (npr. po jedan po
spratu), a svaki član je zadužen za praćenje jedne ili više kategorija
troška (npr. struja, voda, kablovska i internet, smeće). Kad stigne račun,
zadužena osoba ga unosi, i po potrebi šalje podsjetnik ostalim ukućanima da
su dužni platiti svoj dio.

## Funkcionalnosti (MVP)

- Autentifikacija korisnika (bez razlike u ulogama — svi članovi su ravnopravni)
- Kategorije troška sa dodijeljenom odgovornom osobom po kategoriji
- Unos i pregled mjesečnih troškova po kategoriji
- Notifikacije vezane za konkretan trošak (podsjetnik ostalim ukućanima da plate)
- Dashboard sa historijom troškova (grafikon/pregled kroz vrijeme)

## Tech stack

| Sloj        | Tehnologija                                                    |
| ----------- | -------------------------------------------------------------- |
| Frontend    | React 19 + Vite + TypeScript, Tailwind CSS v4, PWA (instalabilna na mobitel) |
| Backend     | Spring Boot 4.1 (Java 21), REST API                            |
| Baza        | PostgreSQL (H2 in-memory samo za testove)                      |
| Kontejneri  | Docker + Docker Compose *(kasnija faza)*                       |
| CI/CD       | GitLab CI *(kasnija faza)*                                     |
| Deploy      | VPS + Caddy (reverse proxy, HTTPS) *(kasnija faza)*            |

## Struktura repozitorija

```
rezije-app/
├── frontend/     # React + Vite + TS + Tailwind + PWA
├── backend/      # Spring Boot REST API (Maven)
├── .gitignore
└── README.md
```

## Preduslovi

- **Node.js 20+** (razvijano na v24) i npm
- **JDK 21** za backend
  > Napomena: projekat cilja Javu 21 (`backend/pom.xml`). Ako imaš stariji JDK,
  > instaliraj npr. [Temurin 21](https://adoptium.net/) i postavi `JAVA_HOME`.
- **PostgreSQL 17** pokrenut lokalno na portu 5432 (vidi sekciju ispod)

## PostgreSQL (lokalno, bez Dockera)

Za lokalni razvoj koristi se portable PostgreSQL 17 (ZIP distribucija, bez
instalacije/admin prava) — isto tako ga možeš zamijeniti bilo kojim drugim
lokalnim PostgreSQL-om ili Dockerom kasnije, bitno je samo da baza `rezije`
postoji na `localhost:5432`.

Preuzimanje i inicijalizacija (jednokratno):

```powershell
Invoke-WebRequest -Uri 'https://get.enterprisedb.com/postgresql/postgresql-17.10-2-windows-x64-binaries.zip' -OutFile pg.zip
Expand-Archive pg.zip -DestinationPath .
.\pgsql\bin\initdb.exe -D .\pgsql-data -U postgres -E UTF8 --locale=C -A trust
```

Pokretanje / gašenje servera:

```powershell
.\pgsql\bin\pg_ctl.exe -D .\pgsql-data -l .\pgsql-data\server.log -o "-p 5432" start
.\pgsql\bin\pg_ctl.exe -D .\pgsql-data stop
```

Kreiranje baze i korisnika (jednokratno, poklapa se sa defaultima u
`application.properties`):

```powershell
.\pgsql\bin\psql.exe -U postgres -h localhost -p 5432 -d postgres -c "CREATE USER rezije WITH PASSWORD 'rezije';"
.\pgsql\bin\psql.exe -U postgres -h localhost -p 5432 -d postgres -c "CREATE DATABASE rezije OWNER rezije;"
```

Shema se ne kreira ručno — Flyway je primjenjuje automatski pri pokretanju
backenda (vidi ispod).

## Pokretanje lokalno (ručno)

### Frontend

```bash
cd frontend
npm install
npm run dev          # dev server na http://localhost:5173
npm run build        # produkcijski build (+ generisanje PWA service workera)
npm run preview      # pregled produkcijskog builda
```

### Backend

```bash
cd backend
./mvnw spring-boot:run    # na Windows-u: mvnw.cmd spring-boot:run
# API na http://localhost:8080
```

Health-check (provjera da backend radi):

```bash
curl http://localhost:8080/api/health
# {"status":"UP","service":"RezijeApp backend","timestamp":"..."}
```

Pokretanje testova (koriste H2, ne treba pokrenut PostgreSQL):

```bash
cd backend
./mvnw test
```

### Shema baze i seed podaci

Shema se drži u Flyway migracijama (`backend/src/main/resources/db/migration`)
i primjenjuje se automatski pri pokretanju backenda:

- `V1__init.sql` — tabele `korisnik`, `kategorija`, `trosak`, `notifikacija`
- `V2__seed.sql` — demo podaci za razvoj (3 ukućana, 4 kategorije troška, par
  zaduženja, notifikacije)

Kategorije nisu trajno vezane za osobu — bilo koji ukućanin bira kategoriju,
iznos i osobu kojoj šalje zaduženje (npr. kroz wizard u aplikaciji), pa se
odgovornost može mijenjati iz mjeseca u mjesec.

Demo nalozi (svi imaju istu lozinku, samo za lokalni razvoj/testiranje):

| Email             | Sprat     | Lozinka       |
| ----------------- | --------- | ------------- |
| `elvir@rezije.ba` | Prizemlje | `lozinka123`  |
| `emir@rezije.ba`  | 1. sprat  | `lozinka123`  |
| `edin@rezije.ba`  | 2. sprat  | `lozinka123`  |

Novi korisnici se registruju preko `POST /api/auth/register`.

### Konfiguracija baze (backend)

`backend/src/main/resources/application.properties` čita vrijednosti iz env
varijabli sa razumnim defaultima za lokalni razvoj:

| Env varijabla | Default                                      |
| ------------- | -------------------------------------------- |
| `DB_URL`      | `jdbc:postgresql://localhost:5432/rezije`    |
| `DB_USERNAME` | `rezije`                                     |
| `DB_PASSWORD` | `rezije`                                     |
| `SERVER_PORT` | `8080`                                       |

## Napomene o okruženju (bitno za build)

- **Maven ide direktno na Maven Central.** Projekat ima vlastiti
  `backend/.mvn/settings.xml` (+ `.mvn/maven.config`) da bi bio nezavisan od
  globalnog `~/.m2/settings.xml`. Tako se gradi isto na svakoj mašini i u CI-u.
- **TLS na mašini sa korporativnim proxyjem:** ako `mvnw` prijavi
  `PKIX path building failed`, mreža presreće HTTPS certifikatom kojeg Java ne
  poznaje. Na Windows-u riješi tako što kažeš Javi da koristi Windows cert store:

  ```powershell
  $env:MAVEN_OPTS = '-Djavax.net.ssl.trustStoreType=Windows-ROOT'
  ```

  (Docker/Linux build ovo ne treba.)

## Docker (kasnija faza)

`docker-compose.yml` (dev) i `docker-compose.prod.yml` (prod) sa PostgreSQL
servisom dolaze u kasnijoj fazi projekta.
