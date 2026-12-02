Fas 1 av backend-upprättningen: säkerhetshål och DTO:er. Skapa först branchen `fas1-sakerhet` från `main`.

Gör en plan först och vänta på mitt godkännande.

## 0. Testgrund (gör detta först)
- Lägg till `spring-boot-starter-test` i pom.xml (scope test).
- Ta bort de hårdkodade versionerna på Spring Boot-starters och `spring-security-test` så att parent-BOM:en styr.
- Skriv `@WebMvcTest`- eller `@SpringBootTest`-tester (MockMvc + spring-security-test) som täcker punkterna nedan.
  Inga tester får kräva en riktig MySQL; använd mockade services eller H2 i test-scope.

## 1. Registrering kan inte ge admin
`POST /api/v1/users` är öppen och `UserService.addUser` sparar den roll klienten skickar.
- Anonym anropare: rollen blir alltid `ROLE_USER`, oavsett vad som skickas.
- Inloggad admin (AddUserModal skickar Basic-header till samma endpoint): får sätta `ROLE_USER` eller `ROLE_ADMIN`.
  Validera att rollen är en av dessa två.
- Test: anonym POST med `"role":"ROLE_ADMIN"` ger en användare med `ROLE_USER`.

## 2. DTO:er för User, inga lösenord ut
- `UserResponse` (id, firstName, lastName, username, phone, email, noOfOrders, role). Aldrig password.
- `CreateUserRequest` och `UpdateUserRequest`. Klienten kan inte sätta id eller noOfOrders.
- Uppdatering: tomt eller saknat lösenord = ingen ändring. Roll får bara ändras av admin
  (idag ignoreras rollen helt vid uppdatering, vilket är en bugg).
- `UserService.updateUser` ska inte returnera `ResponseEntity`; flytta HTTP-logiken till controllern.
- Test: inget svar från `/api/v1/users` eller `/api/v1/users/{id}` innehåller fältet `password`.

## 3. DTO:er för Booking
- `CreateBookingRequest` (carId, fromDate, toDate) och `BookingResponse`. userId tas alltid från principal.
- Admin-uppdatering via egen request-DTO. Behåll beteendet i övrigt; logikbuggarna tas i fas 3.

## 4. Frontend som påverkas
- `EditUserModal.jsx`: skicka inte `user.password` när lösenordsfältet är tomt (skicka inget lösenord alls).
  Idag skickas hashen och den hashas igen, så användaren kan inte logga in efteråt.
- Kontrollera att alla sidor som läser användare/bokningar fungerar med de nya svarsformaten.

## 5. Säkerhetskonfig
- Ta bort `configuration.setAllowedOriginPatterns("*")` och alla `@CrossOrigin`-annoteringar.
  CORS ska bara tillåta `http://localhost:5173`, och bara när profilen `dev` är aktiv.
- Ta bort `frameOptions().disable()`.
- Ta bort `@EnableMethodSecurity` från `UserController` (den hör hemma i SecurityConfig, där den redan finns).

## 6. Egen databasanvändare i stället för root
- `application.properties`: användarnamn och lösenord från miljövariabler (`DB_USER`, `DB_PASSWORD`).
- `docker-compose.yml`: sätt `MYSQL_USER`/`MYSQL_PASSWORD` på db och skicka `DB_USER`/`DB_PASSWORD` till backend.
  Healthchecken får fortsätta använda root.
- `docker-compose.dev.yml` och IntelliJ-run-konfigurationen ska fortsätta fungera lokalt.
- OBS: MYSQL_USER skapas bara vid första init av en tom volym. Pi:n har redan en volym.
  Skriv i sammanfattningen exakt vilka SQL-kommandon och `.env`-rader jag behöver köra på Pi:n
  innan jag mergar, så att produktionen inte går sönder.

## Utanför scope för fas 1
Global felhantering, validering, bokningslogik (dubbelbokning, booked-flaggan, returnCar), bildhantering
och byte från Basic auth. Notera saker du hittar, men fixa dem inte.

Klart när: alla tester gröna, `mvn verify` och `npm run build` går igenom, och sammanfattningen innehåller
stegen för Pi:n.
