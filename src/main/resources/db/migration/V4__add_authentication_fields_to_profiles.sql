-- V5__add_auth_columns.sql
ALTER TABLE profile_profiles
    ADD COLUMN IF NOT EXISTS password_hash VARCHAR(255),
    ADD COLUMN IF NOT EXISTS role VARCHAR(20),
    ADD COLUMN IF NOT EXISTS token_version INTEGER NOT NULL DEFAULT 0;

UPDATE profile_profiles p SET role = 'PUBLISHER'
WHERE role IS NULL
  AND EXISTS (SELECT 1 FROM profile_publishers WHERE profile_id = p.id);

UPDATE profile_profiles p SET role = 'ADVERTISER'
WHERE role IS NULL
  AND EXISTS (SELECT 1 FROM profile_advertisers WHERE profile_id = p.id);

-- Old rows without a password cannot log in: remove them in dev
DELETE FROM profile_profiles WHERE role IS NULL OR password_hash IS NULL;

ALTER TABLE profile_profiles
    ALTER COLUMN role SET NOT NULL,
    ALTER COLUMN password_hash SET NOT NULL;

CREATE TABLE IF NOT EXISTS profile_admins (
    profile_id BIGINT PRIMARY KEY,
    CONSTRAINT fk_profile_admin
        FOREIGN KEY (profile_id) REFERENCES profile_profiles(id)
        ON DELETE CASCADE
);