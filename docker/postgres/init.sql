-- Une base dédiée par micro-service : chaque service reste propriétaire de ses données.
CREATE DATABASE auth_db OWNER refuge;
CREATE DATABASE refuge_db OWNER refuge;
CREATE DATABASE animal_db OWNER refuge;
CREATE DATABASE adoption_db OWNER refuge;
CREATE DATABASE notification_db OWNER refuge;
