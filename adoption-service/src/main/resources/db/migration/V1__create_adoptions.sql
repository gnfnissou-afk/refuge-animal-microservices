CREATE TABLE adoptions (
    id BIGSERIAL PRIMARY KEY,
    animal_id BIGINT NOT NULL,
    refuge_id BIGINT NOT NULL,
    demandeur_username VARCHAR(60) NOT NULL,
    demandeur_email VARCHAR(120) NOT NULL,
    telephone VARCHAR(30) NOT NULL,
    motivation VARCHAR(500) NOT NULL,
    statut VARCHAR(20) NOT NULL,
    date_demande TIMESTAMP NOT NULL DEFAULT NOW(),
    date_decision TIMESTAMP
);
