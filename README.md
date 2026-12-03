# WigellRental

En biluthyrningsapp som körs självhostad på en Raspberry Pi 5 hemma, publikt på rental.kson.nu. Appen är en skoluppgift från utbildningen och innehåller bara testdata. Poängen med projektet är infrastrukturen runt den: containrar, nätverksisolering, publik åtkomst utan öppna portar och en CI/CD-kedja som deployar automatiskt.

## Teknik

| | |
|---|---|
| Frontend | React 19 + Vite, serveras av nginx (unprivileged-imagen) |
| Backend | Spring Boot 3.4, Java 21, Maven, JPA |
| Databas | MySQL 8 |
| Containrar | Docker Compose, multi-stage Dockerfiles |
| CI/CD | GitHub Actions, GitHub Container Registry (ghcr.io), Watchtower |
| Exponering | Cloudflare Tunnel, cloudflared som systemd-tjänst på Pi:n |
| Värd | Raspberry Pi 5, Ubuntu 24.04 LTS, bootar från USB-SSD |

## Hur det hänger ihop

```mermaid
flowchart LR
    browser[Webbläsare] -->|HTTPS| cf[Cloudflare]
    cf -->|tunnel| cfd
    subgraph pi [Raspberry Pi 5]
        cfd[cloudflared] -->|localhost:8090| fe[frontend<br/>nginx]
        fe -->|/api/ via internal_app| be[backend<br/>Spring Boot]
        be -->|internal_app| db[(MySQL 8)]
    end
```

Cloudflare terminerar TLS. cloudflared på Pi:n håller en utgående anslutning till Cloudflare och trafiken kommer tillbaka den vägen, så routern behöver inga öppna portar. nginx serverar React-appen och proxar `/api/` till backenden. Webbläsaren pratar alltså bara med en origin.

Containrarna ligger på tre Docker-nät:

| Nät | Containrar | Internet/hemnät |
|---|---|---|
| `public` | frontend | Ja |
| `internal_app` | frontend, backend, db | Nej (`internal: true`) |
| `updates` | watchtower | Ja, för att nå ghcr.io |

Frontenden är den enda som sitter på både `public` och `internal_app`. Backend och databas finns bara på `internal_app`, har inga publicerade portar och kan inte nå något utanför nätet. Watchtower ligger för sig själv. Den styr containrarna via Docker-socketen och behöver inte dela nät med appen.

Varför: det som går att nå från internet ska ha så lite som möjligt runt sig. Blir något publikt komprometterat ska det inte kunna ta sig vidare till resten av hemnätet. Backend och databas är avskurna, men frontenden kan fortfarande nå hemnätet via `public`. Att stänga det är nästa steg, antingen genom att köra cloudflared som container på ett internt nät eller med brandväggsregler i `DOCKER-USER`.

## Så kommer ny kod ut (CI/CD)

```mermaid
flowchart LR
    push[Push till main] --> test[Tester<br/>backend + frontend]
    test -->|gröna| gha[Bygge]
    gha -->|ARM64-images| ghcr[ghcr.io]
    wt[Watchtower på Pi:n] -->|kollar var 5:e minut| ghcr
    wt -->|byter container| app[frontend + backend]
```

1. Jag pushar till `main`.
2. GitHub Actions kör först två testjobb parallellt: `mvn verify` för backenden och `npm run lint` + `npm run build` för frontenden. Går något av dem inte igenom byggs inga images, och inget når produktion. Samma testjobb körs på varje pull request mot `main`, men där byggs aldrig några images.
3. GitHub Actions bygger en image för frontenden och en för backenden. De byggs för Pi:ns ARM64-processor (via QEMU och Buildx, eftersom GitHubs byggservrar är x86).
4. Imagesen läggs på ghcr.io med två taggar: `latest` och `sha-<kort commit-sha>`, plus OCI-labels som pekar på källkoden och commiten.
5. Watchtower på Pi:n kollar ghcr.io var 5:e minut. Finns en ny image hämtar den den och startar om containern med den. Bara frontend och backend är märkta för Watchtower, databasen rörs aldrig.
6. Inget manuellt steg på Pi:n. Gamla images städas bort automatiskt.

Watchtower följer bara `latest`. sha-taggarna finns för att kunna rulla tillbaka: sätt `image: ghcr.io/nollable/wigell-backend:sha-abc1234` i `docker-compose.yml` på Pi:n och kör `docker compose up -d backend`. Så länge taggen inte är `latest` rör Watchtower inte containern. Byt tillbaka till `latest` när felet är rättat.

Det är pull och inte push eftersom Pi:n ligger bakom CGNAT och inte kan nås utifrån. GitHub kan inte skicka något till den, så Pi:n hämtar själv.

## Kom igång lokalt

### Krav

- Docker Desktop
- Node.js 22
- JDK 21 och IntelliJ IDEA
- PowerShell (för `dev.ps1`)

### Starta

1. Starta databasen och frontenden:

   ```powershell
   .\dev.ps1
   ```

   Skriptet kör `docker compose -f docker-compose.dev.yml up -d` (MySQL på port 3307), installerar npm-paket om de saknas och startar Vite.

2. Starta backenden i IntelliJ med run-konfigurationen **Backend (lokal dev)**. Den ligger i `koncernensBackend/carRentalBackend/.run/` och sätter:

   | Variabel | Värde |
   |---|---|
   | `DB_USER` | `wigell` |
   | `DB_PASSWORD` | `dev` |
   | `SPRING_DATASOURCE_URL` | `jdbc:mysql://localhost:3307/rental?...` |
   | `SPRING_PROFILES_ACTIVE` | `dev` |

   Profilen `dev` slår på CORS för `http://localhost:5173`. I produktion finns ingen CORS-konfiguration.

3. Öppna http://localhost:5173. Vite proxar `/api` till backenden på port 8080, på samma sätt som nginx gör i produktion.

Backendens tester kör mot H2 i minnet och behöver ingen MySQL:

```
cd koncernensBackend/carRentalBackend
mvn verify
```

### Börja om från början

```powershell
docker compose -f docker-compose.dev.yml down -v
docker compose -f docker-compose.dev.yml up -d
```

`-v` raderar databasvolymen. Vid nästa start läser MySQL in allt i `db/init/` på nytt, i bokstavsordning, och skapar användaren `wigell`:

| Fil | Vad den gör |
|---|---|
| `00-copy-images.sh` | Kopierar bilbilderna från `db/images/cars/` till MySQL:s `secure_file_priv`-katalog, så att seeden får läsa dem |
| `01-schema.sql` | Skapar tabellerna `user`, `car` och `booking` |
| `02-seed.sql` | Handskriven testdata: användare, bilar med bilder och bokningar |

Bokningarnas datum är relativa till dagens datum, så det finns alltid en pågående bokning, två kommande, två avslutade och en avbokad. `no_of_orders` och bilarnas `booked` räknas fram från bokningarna. Bilderna läses in med `LOAD_FILE()`, som ger tyst NULL om något är fel. Seeden kontrollerar därför till sist att alla bilar har en bild och avbryter annars initieringen. Containern startar då inte, och felet syns i `docker compose -f docker-compose.dev.yml logs db`.

### Seedkonton

| Användarnamn | Lösenord | Roll | |
|---|---|---|---|
| `admin` | `admin1234` | Admin | **Byt lösenordet i produktion** |
| `demo123` | `demo123` | Användare | Demokontot på startsidan, har en kommande bokning |
| `anna.lindqvist`, `erik.johansson`, `sara.nilsson`, `johan.berg` | `test1234` | Användare | |

Lösenorden är bcrypt-hashar i seeden. Lösenorden i tabellen är publika, så i produktion ska åtminstone admin-lösenordet bytas direkt efter att databasen skapats (logga in som admin, gå till Admin – Användare och redigera `admin`; minst 8 tecken).

## API

Alla routes ligger under `/api/v1`. Autentiseringen är HTTP Basic idag: frontenden kontrollerar inloggningen mot `/auth/login`, sparar Basic-uppgifterna i localStorage och skickar dem med varje anrop.

### Fel

Alla fel returneras som [ProblemDetail](https://www.rfc-editor.org/rfc/rfc9457) (`application/problem+json`) med `status`, `title` och `detail`. `detail` är skrivet för att kunna visas för användaren.

```json
{ "type": "about:blank", "title": "Conflict", "status": 409,
  "detail": "Användarnamnet är upptaget.", "instance": "/api/v1/users" }
```

| Status | När |
|---|---|
| 400 | Valideringsfel, felaktig JSON, ogiltiga eller saknade parametrar. Valideringsfel har också `errors: [{ "field", "message" }]` |
| 401 | Ingen eller felaktig inloggning |
| 403 | Inloggad men saknar behörighet |
| 404 | Resursen (id:t) finns inte |
| 409 | Användarnamnet eller e-postadressen används redan |
| 500 | Oväntat fel. Svaret innehåller inga interna detaljer; stacktracen finns i backendens logg |

### Cars

| Metod | Route | Behörighet | Beskrivning |
|---|---|---|---|
| GET | `/cars` | Öppen | Alla bilar |
| GET | `/cars/{id}` | Inloggad | En bil |
| GET | `/cars/available?from=&to=` | Inloggad | Bilar utan aktiv bokning som överlappar perioden. Datum som `ÅÅÅÅ-MM-DD`; 400 om from är efter to |
| POST | `/cars` | Admin | Ny bil. Multipart med valfri bild |
| PUT | `/cars/{id}` | Admin | Uppdatera bilens uppgifter. Multipart, utan bild |
| DELETE | `/cars/{id}` | Admin | Ta bort en bil |

### Bookings

| Metod | Route | Behörighet | Beskrivning |
|---|---|---|---|
| GET | `/bookings` | Admin | Alla bokningar |
| GET | `/bookings/active` | Admin | Aktiva bokningar |
| GET | `/bookings/me` | Inloggad | Mina bokningar. Tom lista om det inte finns några |
| GET | `/bookings/user/{userId}` | Admin | En användares bokningar. Tom lista om det inte finns några, 404 om användaren inte finns |
| GET | `/bookings/{id}` | Ägaren eller admin | En bokning. 404 om den inte finns, 403 om den tillhör någon annan |
| POST | `/bookings` | Bara `ROLE_USER` | Boka en bil. userId tas från inloggningen. En admin kan inte boka. `fromDate` får inte ligga i det förflutna och inte efter `toDate` |
| PUT | `/bookings/{id}` | Admin | Ändra datum, användare, bil och aktiv-flagga |
| PUT | `/bookings/return/{id}` | Admin | Markera som returnerad: bokningen blir inaktiv och bilen ledig |
| DELETE | `/bookings/{id}` | Admin | Ta bort en bokning |

### Users

| Metod | Route | Behörighet | Beskrivning |
|---|---|---|---|
| GET | `/users` | Admin | Alla användare |
| GET | `/users/{id}` | Användaren själv eller admin | En användare |
| POST | `/users` | Öppen | Registrering. 201 med `Location`. Anonyma får alltid `ROLE_USER`. En inloggad admin kan välja `ROLE_USER` eller `ROLE_ADMIN`. Alla fält utom roll krävs, lösenord 8–72 tecken. 409 om användarnamnet eller e-postadressen redan används |
| PUT | `/users/{id}` | Användaren själv eller admin | Uppdatera. Tomt lösenord betyder oförändrat, annars 8–72 tecken. Bara admin kan ändra roll. 409 vid upptaget användarnamn eller e-post |
| DELETE | `/users/{id}` | Admin | Ta bort en användare |

Lösenord, även hashar, finns aldrig med i något svar.

### Auth

| Metod | Route | Behörighet | Beskrivning |
|---|---|---|---|
| POST | `/auth/login` | Öppen | Tar `username` och `password`. Svarar med `id`, `username` och `isAdmin`, 401 vid fel uppgifter eller 400 om ett fält saknas |

## Projektstruktur

```
WigellRental/
├── .github/workflows/ci.yml            tester, sedan ARM64-images till ghcr.io
├── db/
│   ├── init/                           schema och seeddata, läses in vid första start
│   └── images/cars/                    bilbilderna som seeden läser in
├── infra/cloudflared/config.yml        tunnelns ingress-regler, utan credentials
├── koncernensBackend/carRentalBackend/
│   ├── .run/                           IntelliJ-run-konfiguration för lokal dev
│   ├── Dockerfile                      multi-stage: Maven-bygge, sedan bara JRE
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/wigell/
│       │   ├── config/                 SecurityConfig och CORS för dev-profilen
│       │   ├── controllers/            REST-endpoints
│       │   ├── dao/                    Spring Data JPA-repositories
│       │   ├── dto/                    request- och response-records
│       │   ├── entities/               JPA-entiteter: User, Car, Booking
│       │   └── services/               affärslogik
│       └── test/                       integrationstester mot H2
├── wigellfrontend/
│   ├── Dockerfile                      Vite-bygge, sedan nginx-unprivileged
│   ├── nginx.conf                      SPA-fallback och proxy av /api/ till backenden
│   ├── vite.config.js                  dev-proxy av /api till localhost:8080
│   └── src/
│       ├── components/                 tabeller, modaler, bilkort, navigering
│       ├── layouts/                    MainLayout
│       ├── pages/                      sidor, med admin/ och user/ i egna mappar
│       └── styles/                     CSS per komponent
├── dev.ps1                             startar dev-databasen och Vite
├── docker-compose.yml                  produktion på Pi:n
└── docker-compose.dev.yml              lokal dev: bara MySQL på port 3307
```

## Säkerhet

- **Isolerade Docker-nät.** Backend och databas finns bara på `internal_app`, som är `internal: true`: inga publicerade portar och ingen väg ut till internet eller hemnätet. Frontenden är enda vägen in. Watchtower ligger på ett eget nät.
- **Härdade containrar.** db, backend och frontend kör med `no-new-privileges`. Backend och frontend släpper dessutom alla Linux-capabilities (`cap_drop: ALL`).
- **nginx utan root.** Frontenden bygger på `nginxinc/nginx-unprivileged` och lyssnar på port 8080.
- **Uppstart styrd av healthcheck.** Databasen har en healthcheck och backenden startar först när den svarar (`condition: service_healthy`).
- **Hemligheter i .env.** Lösenorden ligger i en `.env` på Pi:n som git ignorerar, precis som tunnelns credentials.
- **Egen databasanvändare.** Backenden loggar in med `DB_USER`/`DB_PASSWORD`, inte root.
- **Inga öppna portar i routern.** cloudflared öppnar en utgående tunnel, så inget behöver portforwardas. Frontendens port 8090 publiceras bara på `127.0.0.1`, så cloudflared på Pi:n når den men inte resten av hemnätet.
- **Kvar att göra.** Frontenden kan fortfarande nå hemnätet via `public`. Nästa steg är cloudflared som container eller `DOCKER-USER`-regler.

## Status och vad som är på gång

Backenden kommer från utbildningen och hade en del brister. Jag rättar upp den i faser:

- **Fas 1: säkerhetshål och DTO:er.** Klar. Registrering kan inte ge admin, inga lösenord i svar, DTO:er i stället för entiteter, CORS bara i dev och egen databasanvändare.
- **Fas 2: felhantering och validering.** Klar. Global felhantering med `ProblemDetail` och validering av indata.
- **Fas 3: bokningslogik.** Dubbelbokning, `booked`-flaggan på bilen och returflödet.
- **Därefter:** byte från Basic auth, Flyway för databasmigreringar, Actuator och fler tester.

När backenden är klar är nästa steg att flytta stacken till k3s.

README skriven med hjälp av AI utifrån projektets kod, granskad av mig.
