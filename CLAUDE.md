# WigellRental

Biluthyrningsapp (skoluppgift) som självhostas på en Raspberry Pi 5. Fokus är infra/DevOps,
men backenden håller på att rättas upp så att den följer hur en riktig Spring Boot-backend ska se ut.

Svara och skriv kommentarer på svenska. Kod, identifierare och commit-ämnen får vara på engelska.

## Struktur

- `koncernensBackend/carRentalBackend/` Spring Boot 3, Java 21, Maven, MySQL 8 (JPA)
- `wigellfrontend/` React 19 + Vite, serveras av nginx som också proxar `/api/` till backenden
- `docker-compose.yml` produktion på Pi:n (db, backend, frontend, watchtower)
- `docker-compose.dev.yml` lokal dev: bara MySQL på port 3307 (lösen `dev`)
- `.github/workflows/ci.yml` kör backend- och frontendtester vid push och PR mot `main`; vid push till `main` byggs sedan ARM64-images (`latest` + `sha-<kort sha>`) och pushas till ghcr.io

## VIKTIGT: main = produktion

Push till `main` bygger nya images och Watchtower på Pi:n deployar dem automatiskt inom 5 minuter.
- Jobba alltid på en feature-branch, aldrig direkt på `main`.
- Pusha aldrig. Andreas granskar och mergar själv.
- Committa gärna i små steg på branchen.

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

Ett steg är klart först när `mvn verify` och `npm run build` går igenom.

## Rör inte / läs inte

- `database.sql` är en dump med bilder som base64 (flera hundra tusen tecken). Läs den aldrig.
  Behövs schemat, utgå från entiteterna eller använd `grep -n "CREATE TABLE" -A 15 database.sql`.
- `target/`, `dist/`, `node_modules/`, `Styleguide/`
- `.env`, `*.pem`, cloudflared-credentials
- `infra/`, `docker-compose.yml` och CI-workflowen ändras bara om uppgiften uttryckligen säger det

## Arkitekturbeslut (gäller framåt)

- Entiteter exponeras aldrig direkt i API:t. Request- och response-DTO:er (Java records) per användningsfall.
- Lösenord (även hashar) returneras aldrig i något svar.
- HTTP-logik (`ResponseEntity`, statuskoder) hör hemma i controllern, inte i servicelagret.
- Fel hanteras via egna exceptions och en global `@RestControllerAdvice` som returnerar `ProblemDetail`
  (införs i fas 2; tills dess, följ befintligt mönster i den kod du inte rör).
- Frontenden och backenden ligger på samma origin bakom nginx. CORS behövs inte i produktion.
- Ändra bara det uppgiften gäller. Ingen omformatering eller städning av orelaterad kod.

## Arbetssätt

- Börja med en plan och vänta på godkännande innan du skriver kod.
- Om en ändring i backenden kräver ändring i frontenden, gör båda och nämn det.
- Avsluta med en kort sammanfattning: vad som ändrats, vad som testats, och manuella steg Andreas behöver göra (t.ex. på Pi:n).
