-- Shema baze (H2). hibernate.hbm2ddl.auto = none, pa shemu radimo ovdje.
CREATE TABLE IF NOT EXISTS korisnik (
    id    BIGINT       AUTO_INCREMENT PRIMARY KEY,
    ime   VARCHAR(100) NOT NULL,
    username VARCHAR(20) UNIQUE NOT NULL,
    email VARCHAR(150) NOT NULL,
    grad  VARCHAR(100)
);
