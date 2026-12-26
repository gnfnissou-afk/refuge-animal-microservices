CREATE TABLE notifications (
    id BIGSERIAL PRIMARY KEY,
    destinataire_email VARCHAR(120) NOT NULL,
    sujet VARCHAR(180) NOT NULL,
    contenu VARCHAR(1000) NOT NULL,
    type VARCHAR(40) NOT NULL,
    statut_email VARCHAR(20) NOT NULL,
    date_creation TIMESTAMP NOT NULL DEFAULT NOW()
);
