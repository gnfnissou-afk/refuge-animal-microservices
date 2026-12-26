CREATE TABLE refuges (
    id BIGSERIAL PRIMARY KEY,
    nom VARCHAR(120) NOT NULL,
    ville VARCHAR(80) NOT NULL,
    adresse VARCHAR(200) NOT NULL,
    telephone VARCHAR(30) NOT NULL,
    capacite INTEGER NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

INSERT INTO refuges (nom, ville, adresse, telephone, capacite) VALUES
('Refuge El Amen', 'Sousse', 'Route de la Corniche', '73220110', 40),
('Refuge Les Oliviers', 'Sfax', 'Route de Tunis km 4', '74220880', 25);
