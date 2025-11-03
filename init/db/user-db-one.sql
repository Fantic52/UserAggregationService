CREATE TABLE users
(
    user_id    SERIAL PRIMARY KEY,
    login      VARCHAR(100) NOT NULL UNIQUE,
    first_name VARCHAR(100),
    last_name  VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO users (login, first_name, last_name)
VALUES ('jsmith', 'John', 'Smith'),
       ('adoe', 'Alice', 'Doe'),
       ('bwayne', 'Bruce', 'Wayne'),
       ('ckent', 'Clark', 'Kent'),
       ('dprince', 'Diana', 'Prince'),
       ('pparker', 'Peter', 'Parker'),
       ('tstark', 'Tony', 'Stark'),
       ('srogers', 'Steve', 'Rogers'),
       ('nromanoff', 'Natasha', 'Romanoff'),
       ('bwilson', 'Bucky', 'Wilson'),
       ('hpotter', 'Harry', 'Potter'),
       ('rgranger', 'Hermione', 'Granger');