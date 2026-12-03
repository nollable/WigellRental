-- Testdata för rental-databasen. Körs efter 01-schema.sql vid första start på en tom volym.
--
-- Id:n sätts explicit så att bokningarna nedan går att läsa. Bokningsdatum är relativa
-- till CURDATE(), så att det alltid finns pågående, kommande och avslutade bokningar
-- oavsett när databasen skapas.

SET NAMES utf8mb4;

-- ---------------------------------------------------------------------------
-- Användare
-- ---------------------------------------------------------------------------
-- Lösenorden är bcrypt-hashar ($2a$, kostnad 10, samma som Spring Securitys
-- BCryptPasswordEncoder):
--   admin    / admin1234  (byt i produktion!)
--   demo123  / demo123    (demokontot på startsidan)
--   övriga   / test1234
-- no_of_orders sätts till 0 här och räknas fram från bokningarna längre ned.

INSERT INTO `user` (`id`, `first_name`, `last_name`, `username`, `phone`, `email`, `password`, `no_of_orders`, `role`) VALUES
  (1, 'Admin', 'Wigell',     'admin',          '070-000 00 00', 'admin@example.com',          '$2a$10$B.6esvWQcUFlv5yCLRFR4e/XdUpmTbYhuTgA7KNTUpCFbXQg4vsau', 0, 'ROLE_ADMIN'),
  (2, 'Demo',  'Användare',  'demo123',        '070-123 45 67', 'demo@example.com',           '$2a$10$yGs061G8o9IhnURye0mZD.zhR1G/kDBRj2t37jQK/o4BdFRpzyFSe', 0, 'ROLE_USER'),
  (3, 'Anna',  'Lindqvist',  'anna.lindqvist', '070-234 56 78', 'anna.lindqvist@example.com', '$2a$10$2t10xlWbdkaEsgTgOZrX..qmZbLzmT15rad79YyGygORvAcJHsvAO', 0, 'ROLE_USER'),
  (4, 'Erik',  'Johansson',  'erik.johansson', '073-345 67 89', 'erik.johansson@example.com', '$2a$10$VTs0G9EODXOVJ4cSQCaAU.6wlL3Cmb/Jak3vyfmihrp.DXodjchae', 0, 'ROLE_USER'),
  (5, 'Sara',  'Nilsson',    'sara.nilsson',   '076-456 78 90', 'sara.nilsson@example.com',   '$2a$10$F5hAx/CZ6cSXBWfjH5K3l.mSSwGoklq6m0Ym86EYgsW.G0xeb8p8S', 0, 'ROLE_USER'),
  (6, 'Johan', 'Berg',       'johan.berg',     '072-567 89 01', 'johan.berg@example.com',     '$2a$10$Vkv1E18aoo8uhFeMuZtHc.x3LYsnMZKdJfebhZAqzOxXmkegefEZS', 0, 'ROLE_USER');

-- ---------------------------------------------------------------------------
-- Bilar
-- ---------------------------------------------------------------------------
-- name = märke, model = modell. Bilderna ligger i db/images/cars/ och har kopierats
-- till /var/lib/mysql-files/cars av 00-copy-images.sh. Det är den enda katalog MySQL
-- får läsa filer från (secure_file_priv). LOAD_FILE ger NULL om filen saknas eller
-- inte går att läsa, så det kontrolleras längst ned.
-- booked sätts till 0 här och räknas fram från bokningarna längre ned.

INSERT INTO `car` (`id`, `name`, `model`, `type`, `price`, `feature1`, `feature2`, `feature3`, `booked`, `image`) VALUES
  (1, 'Corvette',      'Z06',            'Sport',       3999, 'AC',                 'Eluppvärmda backspeglar', 'CD växlare',            0, LOAD_FILE('/var/lib/mysql-files/cars/corvetteZ06.jpg')),
  (2, 'Peugeot',       'Traveller',      'Familjebuss', 2599, '8-sits',             'Dubbla sidoskjutdörrar',  'Adaptiv farthållare',   0, LOAD_FILE('/var/lib/mysql-files/cars/peugeotTraveller.jpg')),
  (3, 'BMW',           'M440I',          'Cab',         2999, 'Fyrhjulsdrift',      'Comfort paket',           'Head Up Display',       0, LOAD_FILE('/var/lib/mysql-files/cars/BMWM440I.jpg')),
  (4, 'Skoda',         'Superb',         'Kombi',       1999, 'Rattvärme',          'Dragkrok',                'Keyless',               0, LOAD_FILE('/var/lib/mysql-files/cars/skodaSuperb.jpg')),
  (5, 'Skoda',         'Enyaq',          'El',          2499, 'Snabbladdning (DC)', 'Vägmärkesidentifiering',  'Filhållningsassistent', 0, LOAD_FILE('/var/lib/mysql-files/cars/skodaEnyaq.jpg')),
  (6, 'Mercedes-Benz', 'Marco Polo 300', 'Husbil',      2899, 'Sovplats för 4',     'Pentry',                  'Markis',                0, LOAD_FILE('/var/lib/mysql-files/cars/MercedesBenzMarcoPolo300.jpg')),
  (7, 'Nissan',        'Juke',           'SUV',         1499, 'Apple CarPlay',      'Backkamera',              'Klimatanläggning',      0, LOAD_FILE('/var/lib/mysql-files/cars/NissanJuke.jpg')),
  (8, 'Volkswagen',    'ID. Buzz',       'El',          2799, '7-sits',             'Snabbladdning (DC)',      'Panoramatak',           0, LOAD_FILE('/var/lib/mysql-files/cars/volkswagenBuzz.jpg'));

-- ---------------------------------------------------------------------------
-- Bokningar
-- ---------------------------------------------------------------------------
-- active = 1: bokningen gäller. active = 0: returnerad eller avbokad.
-- Ingen bil har två aktiva bokningar som överlappar.

INSERT INTO `booking` (`id`, `user_id`, `car_id`, `from_date`, `to_date`, `active`) VALUES
  -- Pågående: Erik har Corvetten just nu
  (1, 4, 1, CURDATE() - INTERVAL 2 DAY,  CURDATE() + INTERVAL 3 DAY,  1),
  -- Kommande: demokontot har Superben om en vecka (så att Mina bokningar inte är tom)
  (2, 2, 4, CURDATE() + INTERVAL 7 DAY,  CURDATE() + INTERVAL 10 DAY, 1),
  -- Kommande: Anna har Travellern om två veckor
  (3, 3, 2, CURDATE() + INTERVAL 14 DAY, CURDATE() + INTERVAL 21 DAY, 1),
  -- Avslutad och returnerad: Sara hade BMW:n för en månad sedan
  (4, 5, 3, CURDATE() - INTERVAL 30 DAY, CURDATE() - INTERVAL 26 DAY, 0),
  -- Avslutad och returnerad: Johan hade Enyaqen förra veckan
  (5, 6, 5, CURDATE() - INTERVAL 12 DAY, CURDATE() - INTERVAL 9 DAY,  0),
  -- Avbokad: Anna bokade ID. Buzz men ångrade sig
  (6, 3, 8, CURDATE() + INTERVAL 3 DAY,  CURDATE() + INTERVAL 6 DAY,  0);

-- ---------------------------------------------------------------------------
-- Härledda värden
-- ---------------------------------------------------------------------------
-- Räknas fram från bokningarna i stället för att skrivas för hand, så att de inte
-- kan glida isär från datan ovan.

-- Backenden ökar no_of_orders för varje skapad bokning, även sådana som senare
-- returneras eller avbokas. Alla bokningar räknas därför.
UPDATE `user` u
SET u.`no_of_orders` = (SELECT COUNT(*) FROM `booking` b WHERE b.`user_id` = u.`id`);

-- booked = 1 bara för bilar med en aktiv bokning som pågår idag.
UPDATE `car` c
SET c.`booked` = EXISTS (
  SELECT 1 FROM `booking` b
  WHERE b.`car_id` = c.`id`
    AND b.`active` = 1
    AND CURDATE() BETWEEN b.`from_date` AND b.`to_date`
);

-- ---------------------------------------------------------------------------
-- Kontroll: alla bilar måste ha fått sin bild
-- ---------------------------------------------------------------------------
-- LOAD_FILE ger tyst NULL (fel sökväg, filen inte monterad, fel rättigheter).
-- Insert:en nedan bryter mot CHECK-villkoret om någon bil saknar bild. Då avbryts
-- initieringen och containern startar inte, med felet
--   Check constraint 'every_car_must_have_an_image' is violated.
-- i loggen (docker compose logs db).

CREATE TEMPORARY TABLE `seed_check` (
  `cars_without_image` int NOT NULL,
  CONSTRAINT `every_car_must_have_an_image` CHECK (`cars_without_image` = 0)
);
INSERT INTO `seed_check` SELECT COUNT(*) FROM `car` WHERE `image` IS NULL;
DROP TEMPORARY TABLE `seed_check`;
