
ALTER TABLE profile_profiles
    ADD COLUMN password_hash VARCHAR(255),

    ADD COLUMN role VARCHAR(20),

    ADD COLUMN token_version INTEGER NOT NULL DEFAULT 0;


UPDATE profile_profiles p
SET role = 'PUBLISHER'
WHERE EXISTS (
    SELECT 1
    FROM profile_publishers publisher
    WHERE publisher.profile_id = p.id
);


UPDATE profile_profiles p
SET role = 'ADVERTISER'
WHERE EXISTS (
    SELECT 1
    FROM profile_advertisers advertiser
    WHERE advertiser.profile_id = p.id
);


UPDATE profile_profiles p
SET role = 'ADMIN'
WHERE EXISTS (
    SELECT 1
    FROM profile_admins admin
    WHERE admin.profile_id = p.id
);


ALTER TABLE profile_profiles
    ALTER COLUMN role SET NOT NULL,

    ALTER COLUMN password_hash SET NOT NULL;
