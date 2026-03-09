use flight_reservation;
CREATE TABLE users (
  user_id        BIGINT PRIMARY KEY AUTO_INCREMENT,
  email          VARCHAR(100) NOT NULL,
  password_hash  VARCHAR(255) NOT NULL,
  role           VARCHAR(20)  NOT NULL,   -- 'ADMIN' or 'USER'
  created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uq_users_email UNIQUE (email),
  CONSTRAINT ck_users_role CHECK (role IN ('ADMIN','USER'))
) ENGINE=InnoDB;

CREATE TABLE flight (
  flight_id        BIGINT PRIMARY KEY AUTO_INCREMENT,
  flight_number    VARCHAR(50) NOT NULL,
  source           VARCHAR(50) NOT NULL,
  destination      VARCHAR(50) NOT NULL,
  departure_time   VARCHAR(10) NOT NULL,  -- e.g., '10:30'
  arrival_time     VARCHAR(10) NOT NULL,  -- e.g., '12:45'
  capacity         INT         NOT NULL DEFAULT 20,
  price_per_seat   DECIMAL(10,2) NOT NULL,
  created_at       TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at       TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uq_flight_number UNIQUE (flight_number),
  CONSTRAINT ck_flight_capacity CHECK (capacity > 0),
  CONSTRAINT ck_flight_price CHECK (price_per_seat >= 0)
) ENGINE=InnoDB;

CREATE INDEX ix_flight_route ON flight (source, destination);

CREATE TABLE flight_instance (
  flight_instance_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  flight_id          BIGINT NOT NULL,
  journey_date       DATE   NOT NULL,
  available_seats    INT    NOT NULL,
  status             VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED', -- SCHEDULED/COMPLETED/CANCELLED
  created_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  CONSTRAINT uq_flight_day UNIQUE (flight_id, journey_date),
  CONSTRAINT fk_fi_flight FOREIGN KEY (flight_id) REFERENCES flight(flight_id),
  CONSTRAINT ck_fi_avail CHECK (available_seats >= 0),
  CONSTRAINT ck_fi_status CHECK (status IN ('SCHEDULED','COMPLETED','CANCELLED'))
) ENGINE=InnoDB;
CREATE INDEX ix_fi_date ON flight_instance (journey_date);

-- 4) BOOKING
CREATE TABLE booking (
  booking_id         BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id            BIGINT NOT NULL,
  flight_instance_id BIGINT NOT NULL,
  booking_date       DATE   NOT NULL,
  seats              INT    NOT NULL,
  total_price        DECIMAL(12,2) NOT NULL,
  status             VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED', -- CONFIRMED/CANCELLED
  created_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

  CONSTRAINT fk_booking_user FOREIGN KEY (user_id) REFERENCES users(user_id),
  CONSTRAINT fk_booking_fi FOREIGN KEY (flight_instance_id) REFERENCES flight_instance(flight_instance_id),
  CONSTRAINT ck_booking_seats CHECK (seats > 0),
  CONSTRAINT ck_booking_status CHECK (status IN ('CONFIRMED','CANCELLED'))
) ENGINE=InnoDB;

CREATE INDEX ix_booking_user ON booking (user_id);
CREATE INDEX ix_booking_fi ON booking (flight_instance_id);

-- 5) TICKET (one per passenger)
CREATE TABLE ticket (
  pnr_no         BIGINT PRIMARY KEY AUTO_INCREMENT,
  booking_id     BIGINT NOT NULL,
  passenger_name VARCHAR(100) NOT NULL,
  gender         VARCHAR(20)  NOT NULL,
  age            INT          NOT NULL,
  seat_no        VARCHAR(20)  NULL,
  status         VARCHAR(20)  NOT NULL DEFAULT 'CONFIRMED', -- CONFIRMED/CANCELLED
  created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

  CONSTRAINT fk_ticket_booking FOREIGN KEY (booking_id) REFERENCES booking(booking_id),
  CONSTRAINT ck_ticket_age CHECK (age >= 0),
  CONSTRAINT ck_ticket_status CHECK (status IN ('CONFIRMED','CANCELLED'))
) ENGINE=InnoDB;

CREATE INDEX ix_ticket_booking ON ticket (booking_id);

select * from users;
select * from flight;
select * from booking;
select * from flight_instance;

DESCRIBE booking;
DESCRIBE flight_instance;
DESCRIBE flight;