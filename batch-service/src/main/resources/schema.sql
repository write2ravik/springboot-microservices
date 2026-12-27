CREATE TABLE IF NOT EXISTS imported_flights (
                                                id             bigserial PRIMARY KEY,
                                                flight_number  varchar(10) NOT NULL,
    origin         varchar(3)  NOT NULL,
    destination    varchar(3)  NOT NULL,
    departure_time timestamp   NOT NULL,
    imported_at    timestamp   NOT NULL DEFAULT now(),
    UNIQUE (flight_number, departure_time)
    );