-- Runs once, on the first start of the postgres container.
-- The "flights" database and the "app" user are created by docker-compose.yml.
-- Tables are not created here: Hibernate creates them when each service starts.

CREATE DATABASE crews OWNER app;           -- crew-service
CREATE DATABASE notifications OWNER app;   -- notification-service
CREATE DATABASE library_db OWNER app;      -- library-service

CREATE DATABASE flights_test OWNER app;    -- flight-service integration tests
CREATE DATABASE library_test OWNER app;    -- library-service repository tests
