CREATE TABLE animals (
    id BIGSERIAL PRIMARY KEY,
    nom VARCHAR(80) NOT NULL,
    espece VARCHAR(40) NOT NULL,
    race VARCHAR(80),
    age INTEGER NOT NULL,
    sexe VARCHAR(10) NOT NULL,
    statut VARCHAR(30) NOT NULL,
    refuge_id BIGINT NOT NULL,
    description VARCHAR(400),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

INSERT INTO animals (nom, espece, race, age, sexe, statut, refuge_id, description) VALUES
('Nour', 'CHIEN', 'Berger croisé', 3, 'FEMELLE', 'DISPONIBLE', 1, 'Sociable, habituée aux enfants.'),
('Pixel', 'CHAT', 'Européen', 2, 'MALE', 'DISPONIBLE', 1, 'Calme, vit en appartement.'),
('Sultan', 'CHIEN', 'Berger allemand', 5, 'MALE', 'DISPONIBLE', 2, 'Nécessite un jardin.');
