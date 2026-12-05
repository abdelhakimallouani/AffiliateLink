-- 1. Add authentication columns
ALTER TABLE profile_profiles
    ADD COLUMN password_hash VARCHAR(255),
    ADD COLUMN role VARCHAR(20),
    ADD COLUMN token_version INTEGER NOT NULL DEFAULT 0;

-- 2. Assign roles to existing publishers
UPDATE profile_profiles p
SET role = 'PUBLISHER'
WHERE EXISTS (
    SELECT 1
    FROM profile_publishers pub
    WHERE pub.profile_id = p.id
);

-- 3. Assign roles to existing advertisers
UPDATE profile_profiles p
SET role = 'ADVERTISER'
WHERE EXISTS (
    SELECT 1
    FROM profile_advertisers adv
    WHERE adv.profile_id = p.id
);

-- 4. Enforce role constraint after backfilling
ALTER TABLE profile_profiles
    ALTER COLUMN role SET NOT NULL;