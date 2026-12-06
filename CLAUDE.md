# WigellRental

Biluthyrningsapp (skoluppgift) som självhostas på en Raspberry Pi 5 och nås på `rental.kson.nu`.
Fokus är infra/DevOps, men backenden håller på att rättas upp så att den följer hur en riktig
Spring Boot-backend ska se ut. Sidan fungerar också som portfolio för Andreas.

Svara och skriv kommentarer på svenska. Kod, identifierare och commit-ämnen får vara på engelska.

## Struktur

- `koncernensBackend/carRentalBackend/` Spring Boot 3, Java 21, Maven, MySQL 8 (JPA)
- `wigellfrontend/` React 19 + Vite, serveras av nginx som också proxar `/api/` till backenden
- `db/init/` schema och seeddata som MySQL-containern läser in vid första start (se Databas nedan)
- `db/images/cars/` bilbilderna som seeden läser in
- `docker-compose.yml` produktion på Pi:n (db, backend, frontend, watchtower)
- `docker-compose.dev.yml` lokal dev: bara MySQL på port 3307 (lösen `dev`)
- `.github/workflows/ci.yml` kör backend- och frontendtester vid push och PR mot `main` och `develop`; bara vid push till `main` byggs sedan ARM64-images (`latest` + `sha-<kort sha>`) och pushas till ghcr.io

## VIKTIGT: main = produktion, develop = integration

Push till `main` bygger nya images och Watchtower på Pi:n deployar dem automatiskt inom 5 minuter.
Allt arbete samlas därför i `develop`, och Andreas släpper till `main` när han vill.

```
feature/x --squash--> develop --merge commit--> main --> Pi:n
```

- Committa, pusha eller merga aldrig till `main` eller `develop`. Båda skyddas av rulesets på GitHub.
- Innan en ny branch skapas: `git fetch --prune`, `git checkout develop`, `git pull`. Den lokala
  `develop` är ofta efter, eftersom Andreas mergar på GitHub.
- Jobba på en kortlivad feature-branch från `develop` med namnet `feature/<kort-beskrivning>`.
  Committa gärna i små steg. Bygg inte en ny branch ovanpå en som inte är mergad.
- När uppgiften är klar och verifierad: pusha feature-branchen med `git push -u origin <branch>`.
- `gh` CLI finns inte. Skapa ingen PR själv. Ge Andreas länken
  `https://github.com/nollable/WigellRental/compare/develop...<branch>` och en färdig PR-beskrivning
  att klistra in. Andreas granskar och mergar själv (squash). Branchen raderas automatiskt efter merge.
- Släpp till produktion görs av Andreas med en PR `develop` → `main` (merge commit, aldrig squash).
- Hittar du lokala commits eller ocommittade ändringar som inte hör till uppgiften: fråga innan du
  tar med dem eller bygger vidare på dem.

## Bygga och verifiera

Backend (Maven finns inte nödvändigtvis installerat, och det finns ingen wrapper):

```
cd koncernensBackend/carRentalBackend
mvn -q verify
# om mvn saknas, kör via Docker:
docker run --rm -v "${PWD}:/app" -v wigell-m2:/root/.m2 -w /app maven:3.9-eclipse-temurin-21 mvn -q verify
```

Frontend:

```
cd wigellfrontend
npm run build
npm run lint
```

Lokalt körs backenden i IntelliJ med run-konfigurationen "Backend (lokal dev)" mot dev-databasen.
Starta inte backenden själv; säg till om något behöver testas manuellt.

Ett steg är klart först när det som berörs går igenom: `mvn verify` för backend, `npm run build`
och `npm run lint` för frontend.

## Databas

Schema och testdata ligger i `db/init/` och körs av mysql-imagen (`/docker-entrypoint-initdb.d`)
i bokstavsordning, men bara när databasvolymen är tom:

- `00-copy-images.sh` kopierar bilderna från `/seed-images/cars` (read-only-montering av
  `db/images/cars/`) till `secure_file_priv` (`/var/lib/mysql-files/cars`). Bilderna kan inte monteras
  direkt där, eftersom entrypointen gör chown på katalogen och då inte startar mot en read-only-montering.
- `01-schema.sql` skapar `user`, `car` och `booking`, med samma kolumner som entiteterna. Inga
  främmande nycklar än (fas 3). Ändras en entitet ska schemat ändras i samma commit.
- `02-seed.sql` är handskriven testdata: 6 användare (bcrypt-hashar), 8 bilar (bilder via `LOAD_FILE`)
  och bokningar med datum relativt `CURDATE()`. `no_of_orders` och `car.booked` räknas fram från
  bokningarna. Saknar någon bil bild efter seeden avbryts initieringen med ett CHECK-fel.

Seedkonton: `admin`/`admin1234`, `demo123`/`demo123`, övriga `test1234` (se README).

Läs in seeden på nytt lokalt: `docker compose -f docker-compose.dev.yml down -v`, sedan `up -d`.
Nya bcrypt-hashar ska genereras på riktigt (`$2a$10$`) och kontrolleras, aldrig hittas på.

## Rör inte / läs inte

- `target/`, `dist/`, `node_modules/`, `Styleguide/`
- `.env`, `*.pem`, cloudflared-credentials
- `infra/`, `docker-compose.yml` och CI-workflowen ändras bara om uppgiften uttryckligen säger det

## Arkitekturbeslut backend (gäller framåt)

- Entiteter exponeras aldrig direkt i API:t. Request- och response-DTO:er (Java records) per användningsfall.
- Lösenord (även hashar) returneras aldrig i något svar.
- HTTP-logik (`ResponseEntity`, statuskoder) hör hemma i controllern, inte i servicelagret.
- Fel hanteras via egna exceptions och en global `@RestControllerAdvice` som returnerar `ProblemDetail`
  (införs i fas 2; tills dess, följ befintligt mönster i den kod du inte rör).
- Frontenden och backenden ligger på samma origin bakom nginx. CORS behövs inte i produktion.

## Frontend

- Synlig text på sidan skrivs på svenska. Inga em-dashes (—); använd punkt, komma eller kolon.
- Följ befintliga mönster: en CSS-fil per sida i `src/styles/`, klassprefix per sida (t.ex. `uh-` för Under huven).
- Samma ikonbibliotek som menyn, inga emojis som ikoner.
- Allt ska fungera i både mörkt och ljust tema och vid brytpunkterna 1024px och 640px.
- Externa länkar: `target="_blank"` och `rel="noopener noreferrer"`. Ingen e-postadress i klartext.
- Inga nya npm-beroenden utan att nämna det i planen.

## Arbetssätt

- Börja med en plan och vänta på godkännande innan du skriver kod.
- Ändra bara det uppgiften gäller. Ingen omformatering eller städning av orelaterad kod.
- Om en ändring i backenden kräver ändring i frontenden, gör båda och nämn det.
- Avsluta med en kort sammanfattning: vad som ändrats, vad som testats, länken för att skapa PR,
  och manuella steg Andreas behöver göra (t.ex. på Pi:n).
