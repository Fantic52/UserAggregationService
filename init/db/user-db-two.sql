CREATE TABLE user_table
(
    ldap_login VARCHAR(100) PRIMARY KEY,
    name       VARCHAR(100),
    surname    VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO user_table (ldap_login, name, surname)
VALUES ('bwhite', 'Bob', 'White'),
       ('kgreen', 'Kate', 'Green'),
       ('jjones', 'Jack', 'Jones'),
       ('mcarter', 'Mia', 'Carter'),
       ('rlopez', 'Rick', 'Lopez'),
       ('snguyen', 'Sara', 'Nguyen'),
       ('tadams', 'Tom', 'Adams'),
       ('lcooper', 'Liam', 'Cooper'),
       ('eclark', 'Emma', 'Clark'),
       ('djohnson', 'David', 'Johnson');