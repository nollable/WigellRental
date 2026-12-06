<a id="readme-top"></a>

<div align="center">

# WigellRental

**En biluthyrningsapp som körs självhostad på en Raspberry Pi 5 hemma**

[![CI](https://github.com/nollable/WigellRental/actions/workflows/ci.yml/badge.svg)](https://github.com/nollable/WigellRental/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4-6DB33F?logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=black)
![Vite](https://img.shields.io/badge/Vite-7-646CFF?logo=vite&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white)
![Docker Compose](https://img.shields.io/badge/Docker_Compose-2496ED?logo=docker&logoColor=white)
![Cloudflare Tunnel](https://img.shields.io/badge/Cloudflare_Tunnel-F38020?logo=cloudflare&logoColor=white)
![Raspberry Pi](https://img.shields.io/badge/Raspberry_Pi-5-A22846?logo=raspberrypi&logoColor=white)

[Hur det hänger ihop](#hur-det-hänger-ihop) · [CI/CD](#så-kommer-ny-kod-ut-cicd) · [Kom igång](#kom-igång-lokalt) · [Datamodell](#datamodell) · [API](#api) · [Arkitektur](#backendens-arkitektur) · [Säkerhet](#säkerhet)

</div>

Appen körs publikt på [rental.kson.nu](https://rental.kson.nu). Den är en skoluppgift från utbildningen och innehåller bara testdata. Poängen med projektet är infrastrukturen runt den: containrar, nätverksisolering, publik åtkomst utan öppna portar och en CI/CD-kedja som deployar helt av sig själv. Projektet byggs vidare löpande och blir så småningom en del av min portfolio.

<details>
<summary><b>Innehåll</b></summary>

- [Teknik](#teknik)
- [Hur det hänger ihop](#hur-det-hänger-ihop)
- [Så kommer ny kod ut (CI/CD)](#så-kommer-ny-kod-ut-cicd)
- [Kom igång lokalt](#kom-igång-lokalt)
  - [Krav](#krav)
  - [Starta](#starta)
  - [Börja om från början](#börja-om-från-början)
  - [Seedkonton](#seedkonton)
- [Datamodell](#datamodell)
- [API](#api)
  - [Fel](#fel)
  - [Cars](#cars)
  - [Bookings](#bookings)
  - [Users](#users)
  - [Auth](#auth)
- [Backendens arkitektur](#backendens-arkitektur)
  - [Lagren](#lagren)
  - [Ett anrop från början till slut](#ett-anrop-från-början-till-slut)
- [Projektstruktur](#projektstruktur)
- [Säkerhet](#säkerhet)
- [Status och vad som är på gång](#status-och-vad-som-är-på-gång)

</details>

## Teknik

| | |
|---|---|
| Frontend | React 19.2, Vite 7.2, React Router 7.9. Serveras av nginx (unprivileged-imagen) |
| Backend | Spring Boot 3.4.4, Java 21, Maven, Spring Data JPA, Spring Security |
| Databas | MySQL 8 (mysql-connector-j 9.2.0) |
| Tester | JUnit 5 och MockMvc mot H2 i minnet, ESLint 9 för frontenden |
| Containrar | Docker Compose, multi-stage Dockerfiles |
| CI/CD | GitHub Actions, GitHub Container Registry (ghcr.io), Watchtower |
| Exponering | Cloudflare Tunnel, cloudflared som systemd-tjänst på Pi:n |
| Värd | Raspberry Pi 5, Ubuntu 24.04 LTS, bootar från USB-SSD |

<p align="right"><a href="#readme-top">Till toppen ↑</a></p>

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

    classDef user fill:#57606a,stroke:#424a53,color:#fff
    classDef cloud fill:#F38020,stroke:#c46410,color:#1b1f24
    classDef front fill:#009639,stroke:#00752c,color:#fff
    classDef back fill:#6DB33F,stroke:#4e8a2a,color:#1b1f24
    classDef data fill:#4479A1,stroke:#2f5a7a,color:#fff
    class browser user
    class cf,cfd cloud
    class fe front
    class be back
    class db data
    style pi fill:transparent,stroke:#A22846,stroke-width:2px,stroke-dasharray:6 4
```

Cloudflare terminerar TLS. cloudflared på Pi:n håller en utgående anslutning till Cloudflare och trafiken kommer tillbaka samma väg, så routern behöver inga öppna portar. nginx serverar React-appen och proxar `/api/` till backenden. Webbläsaren pratar alltså bara med en origin.

Containrarna ligger på tre Docker-nät:

| Nät | Containrar | Internet/hemnät |
|---|---|---|
| `public` | frontend | Ja |
| `internal_app` | frontend, backend, db | Nej (`internal: true`) |
| `updates` | watchtower | Ja, för att nå ghcr.io |

Frontenden är den enda som sitter på både `public` och `internal_app`. Backend och databas finns bara på `internal_app`, har inga publicerade portar och kan inte nå något utanför nätet. Watchtower ligger för sig själv. Den styr containrarna via Docker-socketen och behöver inte dela nät med appen.

**Varför?** Det som går att nå från internet ska ha så lite som möjligt runt sig. Blir något publikt komprometterat ska det inte kunna ta sig vidare till resten av hemnätet. Backend och databas är avskurna, men frontenden kan fortfarande nå hemnätet via `public`. Att stänga det är nästa steg, antingen genom att köra cloudflared som container på ett internt nät eller med brandväggsregler i `DOCKER-USER`.

<p align="right"><a href="#readme-top">Till toppen ↑</a></p>

## Så kommer ny kod ut (CI/CD)

```mermaid
flowchart LR
    feat[feature-branch] -->|squash merge| dev[develop]
    dev -->|PR| main[main]
    main --> test[Tester<br/>backend + frontend]
    test -->|gröna| build[Bygge]
    build -->|ARM64-images| ghcr[ghcr.io]
    wt[Watchtower på Pi:n] -->|kollar var 5:e minut| ghcr
    wt -->|byter container| app[frontend + backend]

    classDef branch fill:#8250df,stroke:#6639ba,color:#fff
    classDef prod fill:#cf222e,stroke:#a40e26,color:#fff
    classDef check fill:#bf8700,stroke:#9a6700,color:#1b1f24
    classDef gh fill:#24292f,stroke:#57606a,color:#fff
    classDef docker fill:#0db7ed,stroke:#0995c2,color:#1b1f24
    classDef live fill:#009639,stroke:#00752c,color:#fff
    class feat,dev branch
    class main prod
    class test check
    class build,ghcr gh
    class wt docker
    class app live
```

1. Jag jobbar på en feature-branch och squash-mergar den in i `develop` via en pull request.
2. Vid varje push och pull request mot `develop` eller `main` kör GitHub Actions två testjobb parallellt: `mvn verify` för backenden och `npm run lint` + `npm run build` för frontenden. På `develop` och i pull requests stannar det där. Inga images byggs.
3. När jag vill släppa gör jag en pull request från `develop` till `main`.
4. Vid push till `main` körs testerna igen. Bara om båda är gröna bygger GitHub Actions en image för frontenden och en för backenden. De byggs för Pi:ns ARM64-processor (via QEMU och Buildx, eftersom GitHubs byggservrar är x86).
5. Imagesen läggs på ghcr.io med två taggar, `latest` och `sha-<kort commit-sha>`, plus OCI-labels som pekar på källkoden och commiten.
6. Watchtower på Pi:n kollar ghcr.io var 5:e minut. Finns en ny image hämtar den den och startar om containern med den. Bara frontend och backend är märkta för Watchtower. Databasen rörs aldrig.
7. Inget manuellt steg på Pi:n. Gamla images städas bort automatiskt.

> [!WARNING]
> `main` är produktion. Allt som når `main` ligger ute på rental.kson.nu inom ungefär 5 minuter, därför går allt arbete via `develop` först.

Watchtower följer bara `latest`. sha-taggarna finns för att kunna rulla tillbaka: sätt `image: ghcr.io/nollable/wigell-backend:sha-abc1234` i `docker-compose.yml` på Pi:n och kör `docker compose up -d backend`. Så länge taggen inte är `latest` rör Watchtower inte containern. Byt tillbaka till `latest` när felet är rättat.

Det är pull och inte push eftersom Pi:n ligger bakom CGNAT och inte kan nås utifrån. GitHub kan inte skicka något till den, så Pi:n hämtar själv.

<p align="right"><a href="#readme-top">Till toppen ↑</a></p>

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

> [!CAUTION]
> `-v` raderar databasvolymen. Allt du lagt till lokalt försvinner och ersätts med seeddatan.

```powershell
docker compose -f docker-compose.dev.yml down -v
docker compose -f docker-compose.dev.yml up -d
```

Vid nästa start läser MySQL in allt i `db/init/` på nytt, i bokstavsordning, och skapar användaren `wigell`:

| Fil | Vad den gör |
|---|---|
| `00-copy-images.sh` | Kopierar bilbilderna från `db/images/cars/` till MySQL:s `secure_file_priv`-katalog, så att seeden får läsa dem |
| `01-schema.sql` | Skapar tabellerna `user`, `car` och `booking` |
| `02-seed.sql` | Handskriven testdata: användare, bilar med bilder och bokningar |

Bokningarnas datum är relativa till dagens datum, så det finns alltid en pågående bokning, två kommande, två avslutade och en avbokad. `no_of_orders` och bilarnas `booked` räknas fram från bokningarna.

Bilderna läses in med `LOAD_FILE()`, som tyst ger NULL om något är fel. Seeden kontrollerar därför till sist att alla bilar har en bild och avbryter annars initieringen. Containern startar då inte, och felet syns i `docker compose -f docker-compose.dev.yml logs db`.

### Seedkonton

| Användarnamn | Lösenord | Roll | |
|---|---|---|---|
| `admin` | `admin1234` | Admin | **Byt lösenordet i produktion** |
| `demo123` | `demo123` | Användare | Demokontot på startsidan, har en kommande bokning |
| `anna.lindqvist`, `erik.johansson`, `sara.nilsson`, `johan.berg` | `test1234` | Användare | |

I seeden ligger lösenorden som bcrypt-hashar.

> [!IMPORTANT]
> Lösenorden i tabellen är publika. Byt åtminstone admin-lösenordet direkt efter att produktionsdatabasen skapats: logga in som admin, gå till Admin > Användare och redigera `admin` (minst 8 tecken).

<p align="right"><a href="#readme-top">Till toppen ↑</a></p>

## Datamodell

Tre tabeller: `user`, `car` och `booking`. En bokning kopplar ihop en användare med en bil under en period.

```mermaid
erDiagram
    USER ||--o{ BOOKING : "bokar"
    CAR ||--o{ BOOKING : "bokas i"
```

| Relation | Typ | Kopplas via |
|---|---|---|
| `USER` → `BOOKING` | En användare har noll eller flera bokningar | `booking.user_id` |
| `CAR` → `BOOKING` | En bil har noll eller flera bokningar | `booking.car_id` |

<details>
<summary><b>Alla fält</b></summary>

```mermaid
erDiagram
    USER ||--o{ BOOKING : "bokar"
    CAR ||--o{ BOOKING : "bokas i"

    USER {
        bigint id PK
        varchar first_name
        varchar last_name
        varchar username UK
        varchar phone
        varchar email UK
        varchar password "bcrypt-hash"
        int no_of_orders
        varchar role "ROLE_USER eller ROLE_ADMIN"
    }
    CAR {
        bigint id PK
        varchar name "märke"
        varchar model
        varchar feature1
        varchar feature2
        varchar feature3
        varchar type
        double price "kr per dag"
        bit booked
        longblob image
    }
    BOOKING {
        bigint id PK
        date from_date
        date to_date
        bigint user_id "pekar på user.id"
        bigint car_id "pekar på car.id"
        bit active
    }
```

</details>

> [!NOTE]
> Relationerna finns i koden men inte som främmande nycklar i databasen än. De kommer i fas 3. Tills dess blir bokningarna kvar om en användare eller bil tas bort.

<p align="right"><a href="#readme-top">Till toppen ↑</a></p>

## API

Alla routes ligger under `/api/v1`. Autentiseringen är HTTP Basic idag: frontenden kontrollerar inloggningen mot `/auth/login`, sparar Basic-uppgifterna i localStorage och skickar med dem i varje anrop.

### Fel

Fel från controllers och services returneras som [ProblemDetail](https://www.rfc-editor.org/rfc/rfc9457) (`application/problem+json`) med `status`, `title` och `detail`. Det sköts av `GlobalExceptionHandler`. `detail` är skrivet för att kunna visas för användaren.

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
| 500 | Oväntat fel. Svaret innehåller inga interna detaljer, stacktracen finns i backendens logg |

> [!NOTE]
> 401 och 403 som kommer från Spring Security (saknad inloggning eller fel roll) går inte via `GlobalExceptionHandler`, så de har inte nödvändigtvis ProblemDetail-format. Undantaget är fel användarnamn eller lösenord mot `/auth/login`, som svarar med ProblemDetail.

### Cars

| Metod | Route | Behörighet | Beskrivning |
|---|---|---|---|
| GET | `/cars` | Öppen | Alla bilar |
| GET | `/cars/{id}` | Inloggad | En bil |
| GET | `/cars/available?from=&to=` | Inloggad | Bilar utan aktiv bokning som överlappar perioden. Datum som `ÅÅÅÅ-MM-DD`. 400 om `from` är efter `to` |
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
| POST | `/bookings` | Bara `ROLE_USER` | Boka en bil. `userId` tas från inloggningen och en admin kan inte boka. `fromDate` får inte ligga i det förflutna och inte efter `toDate` |
| PUT | `/bookings/{id}` | Admin | Ändra datum, användare, bil och aktiv-flagga |
| PUT | `/bookings/return/{id}` | Admin | Markera som returnerad: bokningen blir inaktiv och bilen ledig |
| DELETE | `/bookings/{id}` | Admin | Ta bort en bokning |

### Users

| Metod | Route | Behörighet | Beskrivning |
|---|---|---|---|
| GET | `/users` | Admin | Alla användare |
| GET | `/users/{id}` | Användaren själv eller admin | En användare |
| POST | `/users` | Öppen | Registrering. 201 med `Location`. Anonyma får alltid `ROLE_USER`, en inloggad admin kan välja `ROLE_USER` eller `ROLE_ADMIN`. Alla fält utom roll krävs, lösenord 8–72 tecken. 409 om användarnamnet eller e-postadressen redan används |
| PUT | `/users/{id}` | Användaren själv eller admin | Uppdatera. Tomt lösenord betyder oförändrat, annars 8–72 tecken. Bara admin kan ändra roll. 409 vid upptaget användarnamn eller e-post |
| DELETE | `/users/{id}` | Admin | Ta bort en användare |

Lösenord, även hashar, finns aldrig med i något svar.

### Auth

| Metod | Route | Behörighet | Beskrivning |
|---|---|---|---|
| POST | `/auth/login` | Öppen | Tar `username` och `password`. Svarar med `id`, `username` och `isAdmin`. 401 vid fel uppgifter, 400 om ett fält saknas |

<p align="right"><a href="#readme-top">Till toppen ↑</a></p>

## Backendens arkitektur

### Lagren

Backenden är ett Spring Boot-projekt uppdelat i lager. Varje lager har ett eget ansvar och pratar bara med lagret under sig.

```mermaid
flowchart TD
    client[Klient<br/>React via nginx] -->|HTTP Basic| sec[SecurityFilterChain<br/>inloggning och roller]
    sec --> ctrl[controllers<br/>BookingController, CarController,<br/>UserController, LoginController]
    ctrl --> svc[services<br/>BookingService, CarService, UserService]
    svc --> repo[dao<br/>BookingRepo, CarRepo, UserRepo]
    repo --> db[(MySQL 8)]
    dto[dto<br/>request- och response-records] -.- ctrl
    svc -.->|exceptions| geh[GlobalExceptionHandler<br/>ProblemDetail]

    classDef user fill:#57606a,stroke:#424a53,color:#fff
    classDef security fill:#8250df,stroke:#6639ba,color:#fff
    classDef web fill:#1f6feb,stroke:#1158c7,color:#fff
    classDef logic fill:#6DB33F,stroke:#4e8a2a,color:#1b1f24
    classDef dao fill:#bf8700,stroke:#9a6700,color:#1b1f24
    classDef data fill:#4479A1,stroke:#2f5a7a,color:#fff
    classDef side fill:transparent,stroke:#8c959f,stroke-dasharray:5 4
    class client user
    class sec security
    class ctrl web
    class svc logic
    class repo dao
    class db data
    class dto,geh side
```

| Lager | Ansvar |
|---|---|
| `config` | `SecurityConfig` bestämmer vem som når vilken endpoint. `DevCorsConfig` slår på CORS i dev |
| `controllers` | Tar emot anropet, validerar indata med `@Valid` och väljer statuskod |
| `dto` | Det API:t tar emot och skickar tillbaka, så att entiteterna och lösenorden aldrig syns utåt |
| `services` | Affärslogiken. Kastar `NotFoundException`, `ConflictException` och `BadRequestException` |
| `dao` | Spring Data JPA-repositories mot databasen |
| `exceptions` | `GlobalExceptionHandler` gör om exceptions till ProblemDetail-svar |

### Ett anrop från början till slut

Så här går `GET /api/v1/bookings/{id}` genom lagren. Samma anrop kan sluta på fyra olika sätt beroende på vad som finns i databasen.

```mermaid
sequenceDiagram
    autonumber
    participant K as Klient
    box rgba(130, 80, 223, 0.15) Spring Security
    participant S as SecurityFilterChain
    end
    box rgba(31, 111, 235, 0.12) Backend
    participant G as GlobalExceptionHandler
    participant C as BookingController
    participant Sv as BookingService
    participant R as BookingRepo
    end
    box rgba(68, 121, 161, 0.18) Databas
    participant DB as MySQL
    end

    K->>S: GET /api/v1/bookings/7 (Basic auth)
    Note over S: Inloggningen kontrolleras.<br/>Saknas den eller är fel blir det 401 här.
    S->>C: getBookingById(7, currentUser, authentication)
    C->>Sv: getBookingForCaller(7, callerId, isAdmin)
    Sv->>R: findById(7)
    R->>DB: SELECT ... FROM booking

    alt Bokningen finns och är din (eller du är admin)
        rect rgba(46, 160, 67, 0.2)
        DB-->>R: rad
        R-->>Sv: Optional med Booking
        Sv-->>C: Booking
        C-->>S: 200 OK + BookingResponse
        S-->>K: 200 OK (JSON)
        end
    else Bokningen finns inte
        rect rgba(219, 109, 40, 0.2)
        DB-->>R: ingen rad
        R-->>Sv: Optional.empty()
        Sv--)G: throw NotFoundException
        Note over G: handleNotFound fångar
        G-->>S: 404 Not Found (ProblemDetail)
        S-->>K: 404 Not Found
        end
    else Bokningen tillhör någon annan
        rect rgba(219, 109, 40, 0.2)
        DB-->>R: rad
        R-->>Sv: Optional med Booking
        Sv--)G: throw AccessDeniedException
        Note over G: rethrowSecurityException kastar vidare
        G--)S: AccessDeniedException
        Note over S: Spring Security fångar
        S-->>K: 403 Forbidden
        end
    else Databasen svarar inte
        rect rgba(218, 54, 51, 0.2)
        DB--)G: databasfel bubblar upp
        Note over G: handleUnexpected fångar och loggar
        G-->>S: 500 (ProblemDetail, utan interna detaljer)
        S-->>K: 500 Internal Server Error
        end
    end
```

| Symbol | Betyder |
|---|---|
| Heldragen pil | Anrop nedåt i lagren |
| Streckad pil | Svar tillbaka uppåt |
| Streckad pil med öppen spets | En exception som kastas och flyger förbi lagren tills någon fångar den |
| Grön ruta | Lyckat anrop, 2xx |
| Orange ruta | Klientfel, 4xx. Bokningen finns inte eller är inte din |
| Röd ruta | Serverfel, 5xx. Något gick sönder på riktigt |
| Ruta märkt `alt` | Alternativ, som `if / else if / else`. Bara en av rutorna händer per anrop |

> [!NOTE]
> 404 kontrolleras före 403. Frågar du efter en bokning som inte finns får du alltid 404, och frågar du efter någon annans får du 403 utan att något av innehållet lämnas ut.

<p align="right"><a href="#readme-top">Till toppen ↑</a></p>

## Projektstruktur

<details>
<summary><b>Visa mappträdet</b></summary>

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
│       │   ├── exceptions/             egna exceptions och GlobalExceptionHandler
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

</details>

<p align="right"><a href="#readme-top">Till toppen ↑</a></p>

## Säkerhet

- **Isolerade Docker-nät.** Backend och databas finns bara på `internal_app`, som är `internal: true`: inga publicerade portar och ingen väg ut till internet eller hemnätet. Frontenden är enda vägen in. Watchtower ligger på ett eget nät.
- **Härdade containrar.** db, backend och frontend kör med `no-new-privileges`. Backend och frontend släpper dessutom alla Linux-capabilities (`cap_drop: ALL`).
- **nginx utan root.** Frontenden bygger på `nginxinc/nginx-unprivileged` och lyssnar på port 8080.
- **Uppstart styrd av healthcheck.** Databasen har en healthcheck och backenden startar först när den svarar (`condition: service_healthy`).
- **Hemligheter i .env.** Lösenorden ligger i en `.env` på Pi:n som git ignorerar, precis som tunnelns credentials.
- **Egen databasanvändare.** Backenden loggar in med `DB_USER`/`DB_PASSWORD`, inte root.
- **Inga öppna portar i routern.** cloudflared öppnar en utgående tunnel, så inget behöver portforwardas. Frontendens port 8090 publiceras bara på `127.0.0.1`, så cloudflared på Pi:n når den men inte resten av hemnätet.
- **Kvar att göra.** Frontenden kan fortfarande nå hemnätet via `public`. Nästa steg är cloudflared som container eller `DOCKER-USER`-regler.

<p align="right"><a href="#readme-top">Till toppen ↑</a></p>

## Status och vad som är på gång

Backenden kommer från utbildningen och hade en del brister. Jag rättar upp den i faser:

- **Fas 1: säkerhetshål och DTO:er.** Klar. Registrering kan inte ge admin, inga lösenord i svar, DTO:er i stället för entiteter, CORS bara i dev och egen databasanvändare.
- **Fas 2: felhantering och validering.** Klar. Global felhantering med `ProblemDetail` och validering av indata.
- **Fas 3: bokningslogik.** Dubbelbokning, `booked`-flaggan på bilen och returflödet.
- **Därefter:** byte från Basic auth till JWT, Flyway för databasmigreringar, Actuator och fler tester.

När backenden är klar är nästa steg att flytta stacken till k3s.

<p align="right"><a href="#readme-top">Till toppen ↑</a></p>

---

README skriven med hjälp av AI utifrån projektets kod, granskad av mig.
