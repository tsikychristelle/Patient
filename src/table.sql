CREATE TABLE sexe(
    id SERIAL PRIMARY KEY,
    libelle VARCHAR(50) NOT NULL
);
CREATE TABLE patient(
    id SERIAL PRIMARY KEY ,
    nom VARCHAR(50) NOT NULL,
    prenom VARCHAR(50) NOT NULL,
    dateNaissance DATE NOT NULL,
    idSexe INT  NOT NULL,
    telephone VARCHAR(50) NOT NULL,
    email VARCHAR(50) NOT NULL,
    adresse VARCHAR(500) NOT NULL,
    FOREIGN KEY (idSexe) REFERENCES sexe(id)

);