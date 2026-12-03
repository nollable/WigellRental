-- Schema för rental-databasen. Körs av MySQL-containern vid första start på en tom volym
-- (allt i /docker-entrypoint-initdb.d körs i bokstavsordning, mot databasen MYSQL_DATABASE).
--
-- Tabellerna motsvarar JPA-entiteterna User, Car och Booking. Kolumner och typer är
-- desamma som Hibernate genererar, så att spring.jpa.generate-ddl inte vill ändra något.
-- Främmande nycklar från booking till user och car saknas medvetet; de kommer i fas 3.

CREATE TABLE `user` (
  `id`           bigint       NOT NULL AUTO_INCREMENT,
  `email`        varchar(255) NOT NULL,
  `first_name`   varchar(255) NOT NULL,
  `last_name`    varchar(255) NOT NULL,
  `no_of_orders` int          NOT NULL,
  `password`     varchar(64)  NOT NULL,  -- bcrypt-hash, aldrig klartext
  `phone`        varchar(255) NOT NULL,
  `role`         varchar(255) NOT NULL,  -- ROLE_USER eller ROLE_ADMIN
  `username`     varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  -- Namnen är de Hibernate själv genererar för unique = true. Med andra namn skulle
  -- generate-ddl lägga till en dubblett av varje index vid start.
  UNIQUE KEY `UKob8kqyqqgmefl0aco34akdtpe` (`email`),
  UNIQUE KEY `UKsb8bbouer5wak8vyiiy4pf2bx` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `car` (
  `id`       bigint       NOT NULL AUTO_INCREMENT,
  `booked`   bit(1)       NOT NULL,
  `feature1` varchar(255) DEFAULT NULL,
  `feature2` varchar(255) DEFAULT NULL,
  `feature3` varchar(255) DEFAULT NULL,
  `image`    longblob,
  `model`    varchar(255) NOT NULL,
  `name`     varchar(255) NOT NULL,  -- märke
  `price`    double       NOT NULL,  -- kr per dag
  `type`     varchar(20)  NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `booking` (
  `id`        bigint NOT NULL AUTO_INCREMENT,
  `active`    bit(1) NOT NULL,
  `car_id`    bigint NOT NULL,
  `from_date` date   NOT NULL,
  `to_date`   date   NOT NULL,
  `user_id`   bigint NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
