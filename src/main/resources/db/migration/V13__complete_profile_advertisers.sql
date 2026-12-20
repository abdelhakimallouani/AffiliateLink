-- Colonnes de l'entité Advertiser, ajoutées d'abord nullable pour ne pas casser les lignes existantes
ALTER TABLE profile_advertisers ADD COLUMN IF NOT EXISTS company_name VARCHAR(255);
ALTER TABLE profile_advertisers ADD COLUMN IF NOT EXISTS sector       VARCHAR(255);
ALTER TABLE profile_advertisers ADD COLUMN IF NOT EXISTS website      VARCHAR(255);

-- Valeurs de repli pour d'éventuelles lignes existantes
UPDATE profile_advertisers SET company_name = 'N/A' WHERE company_name IS NULL;
UPDATE profile_advertisers SET sector       = 'N/A' WHERE sector       IS NULL;

-- Contraintes NOT NULL (comme dans l'entité : nullable = false)
ALTER TABLE profile_advertisers ALTER COLUMN company_name SET NOT NULL;
ALTER TABLE profile_advertisers ALTER COLUMN sector       SET NOT NULL;

ALTER TABLE profile_profiles ADD COLUMN IF NOT EXISTS password_hash VARCHAR(255);
ALTER TABLE profile_profiles ADD COLUMN IF NOT EXISTS role          VARCHAR(30);

CREATE TABLE IF NOT EXISTS event_publication (
  id                     UUID NOT NULL PRIMARY KEY,
  listener_id            TEXT NOT NULL,
  event_type             TEXT NOT NULL,
  serialized_event       TEXT NOT NULL,
  publication_date       TIMESTAMP WITH TIME ZONE NOT NULL,
  completion_date        TIMESTAMP WITH TIME ZONE,
  status                 TEXT,
  completion_attempts    INT,
  last_resubmission_date TIMESTAMP WITH TIME ZONE
);