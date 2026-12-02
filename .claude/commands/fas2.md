Fas 2 av backend-upprättningen: global felhantering och validering.
Skapa först branchen `fas2-felhantering` från `main` (kör `git pull` på main innan).

Gör en plan först och vänta på mitt godkännande.

## Mål
Ett enda, konsekvent sätt att svara med fel. Controllers ska inte ha try/catch,
och servicelagret ska inte returnera `null` för "hittades inte".

## 1. Egna exceptions + global handler
- Skapa `com.wigell.exceptions` med t.ex. `NotFoundException` (404) och
  `ConflictException` (409). Använd `IllegalArgumentException` eller en egen
  `BadRequestException` för 400, välj det som blir tydligast.
- `@RestControllerAdvice` som returnerar `ProblemDetail` (RFC 7807, inbyggt i Spring 6) för:
  - egna exceptions ovan
  - `MethodArgumentNotValidException`: 400 med en lista över fält och fel
  - `HttpMessageNotReadableException`, `MethodArgumentTypeMismatchException`,
    `DateTimeParseException`, saknade request-parametrar: 400
  - `DataIntegrityViolationException` (t.ex. dubblett av användarnamn/e-post): 409.
    Kontrollera hellre dubbletter i servicen innan save och kasta ConflictException
    med ett tydligt meddelande; handlern är skyddsnät.
  - `AccessDeniedException`/`AuthenticationException` ska INTE fångas här, så att
    Spring Security fortsätter ge 401/403.
  - Övriga `Exception`: 500 med ett generiskt meddelande, logga hela stacktracen.
    Inga interna detaljer i svaret.
- Ta bort alla try/catch och `msg.contains("not found")` i controllers.

## 2. Servicelagret
- Byt `return null` och `IllegalArgumentException("... not found")` mot `NotFoundException`.
- `BookingService.returnCar`: ska ge 404, inte 500 (idag fångas ResponseStatusException
  av controllerns catch-all). Byt till NotFoundException.
- `getMyOrders` för okänt userId: 404.
- `deleteUserById`, `deleteBookingById`, `deleteCarById`: 404 om id saknas
  (idag är det tyst 204 eller 500 beroende på entitet).
- Logga id:n direkt, inte `Optional.of(id)`.

## 3. Statuskoder som är fel idag
- `GET /bookings/me` och `GET /bookings/user/{id}`: tom lista ska ge `200 []`, inte 404.
- `GET /bookings/{id}` som inte finns ska ge 404 även för vanliga användare
  (idag ger @PreAuthorize-uttrycket 403). Flytta ägarkontrollen in i servicen eller
  controllern så att 404 kommer före 403, men läck inte andras bokningar.
- `POST /users`: 201 med `Location`-header.
- `GET /cars/available` med from efter to: 400.

## 4. Validering
- Lägg till `spring-boot-starter-validation`.
- `@Valid` på alla `@RequestBody`. Constraints på DTO:erna, t.ex.:
  - CreateUserRequest: username/password/email/firstName/lastName/phone `@NotBlank`,
    `@Email` på email, rimliga `@Size` (password minst 8 tecken för nya konton).
  - UpdateUserRequest: samma men password valfritt (null/tomt = oförändrat).
  - CreateBookingRequest: carId `@NotNull`, fromDate/toDate `@NotNull`,
    fromDate `@FutureOrPresent`, och from <= to (klassnivå-validering eller kontroll i servicen).
- Bilarnas multipart-endpoints rörs inte i den här fasen (görs om i fas 3), men
  ogiltiga värden där ska ge 400 via handlern, inte 500.

## 5. Frontend som påverkas
- Visa felmeddelandet från backenden (`detail` i ProblemDetail) i stället för
  generiska alerts där det ger mest värde: Register.jsx (t.ex. "Användarnamnet är upptaget"),
  AddUserModal, EditUserModal och bokningen i CarCard.
- Bookings.jsx: hantera `200 []` (visa "Inga bokningar") i stället för att logga fel.

## 6. Konfigstädning (liten)
- `application.properties`: `spring.jpa.show-sql=false`, ta bort `MySQL8Dialect`-raden
  (dialekten väljs automatiskt) och H2-raden, sätt `spring.jpa.open-in-view=false`.
  `generate-ddl` ligger kvar tills Flyway införs.
- `.gitignore`: lägg till `.claude/settings.local.json`.

## Tester
Utöka de befintliga MockMvc-testerna: 404 för okända id:n, 409 för dubblett av
användarnamn och e-post, 400 för valideringsfel (kontrollera att svaret är ProblemDetail
med fältfel), `200 []` för tom bokningslista, 404 från returnCar, och att 401/403
fortfarande fungerar som innan.

## Utanför scope
Bokningslogiken (dubbelbokning, booked-flaggan, overlap vid uppdatering), bildhantering,
Car-DTO:er, byte från Basic auth, Flyway. Notera men fixa inte.

## Avslut
Committa i logiska steg på branchen. Uppdatera README:ns API-del om statuskoder
ändrats (t.ex. "404 om det inte finns några" på bookings/me). Klart när `mvn verify`
och `npm run build` går igenom. Sammanfattningen ska säga om något behöver göras
på Pi:n (troligen inget, eftersom compose och databas inte ändras).
