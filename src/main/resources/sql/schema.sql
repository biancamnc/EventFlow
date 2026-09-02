-- EventFlow - Database schema (PostgreSQL)

CREATE TABLE users (
                       id            BIGSERIAL PRIMARY KEY,
                       name          VARCHAR(100)  NOT NULL,
                       email         VARCHAR(150)  NOT NULL UNIQUE,
                       password_hash VARCHAR(255)  NOT NULL,
                       phone         VARCHAR(20),
                       role          VARCHAR(20)   NOT NULL CHECK (role IN ('CLIENT', 'PROVIDER', 'ADMIN')),
                       created_at    TIMESTAMP     NOT NULL DEFAULT NOW()
);

CREATE TABLE categories (
                            id   BIGSERIAL PRIMARY KEY,
                            name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE providers (
                           id           BIGSERIAL PRIMARY KEY,
                           user_id      BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                           category_id  BIGINT NOT NULL REFERENCES categories(id),
                           photo_url    VARCHAR(500),
                           contact_info VARCHAR(255),
                           description  TEXT,
                           CONSTRAINT uq_provider_user UNIQUE (user_id)
);

CREATE TABLE availability (
                              id          BIGSERIAL PRIMARY KEY,
                              provider_id BIGINT NOT NULL REFERENCES providers(id) ON DELETE CASCADE,
                              date        DATE   NOT NULL,
                              status      VARCHAR(20) NOT NULL CHECK (status IN ('AVAILABLE', 'PARTIALLY_AVAILABLE', 'BOOKED')),
                              updated_at  TIMESTAMP NOT NULL DEFAULT NOW(),
                              CONSTRAINT uq_availability_provider_date UNIQUE (provider_id, date)
);

CREATE TABLE reservations (
                              id           BIGSERIAL PRIMARY KEY,
                              client_id    BIGINT NOT NULL REFERENCES users(id),
                              provider_id  BIGINT NOT NULL REFERENCES providers(id),
                              event_date   DATE   NOT NULL,
                              status       VARCHAR(20) NOT NULL DEFAULT 'PENDING'
                                  CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'CANCELLED')),
                              created_at   TIMESTAMP NOT NULL DEFAULT NOW(),
                              updated_at   TIMESTAMP NOT NULL DEFAULT NOW(),
                              CONSTRAINT uq_reservation_provider_date UNIQUE (provider_id, event_date)
);

CREATE TABLE reservation_history (
                                     id             BIGSERIAL PRIMARY KEY,
                                     reservation_id BIGINT NOT NULL REFERENCES reservations(id) ON DELETE CASCADE,
                                     action         VARCHAR(20) NOT NULL CHECK (action IN ('CREATED', 'APPROVED', 'REJECTED', 'CANCELLED')),
                                     performed_by   BIGINT REFERENCES users(id),
                                     action_time    TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE notifications (
                               id           BIGSERIAL PRIMARY KEY,
                               user_id      BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                               type         VARCHAR(30) NOT NULL CHECK (type IN ('FICTIVE_INVOICE', 'RESERVATION_APPROVED', 'RESERVATION_REJECTED', 'RESERVATION_CONFLICT')),
                               message      TEXT NOT NULL,
                               is_read      BOOLEAN NOT NULL DEFAULT FALSE,
                               created_at   TIMESTAMP NOT NULL DEFAULT NOW()
);


CREATE INDEX idx_availability_provider ON availability(provider_id);
CREATE INDEX idx_reservations_client ON reservations(client_id);
CREATE INDEX idx_reservations_provider ON reservations(provider_id);
CREATE INDEX idx_notifications_user ON notifications(user_id, is_read);