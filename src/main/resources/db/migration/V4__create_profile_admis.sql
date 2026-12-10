CREATE TABLE profile_admins (
    profile_id BIGINT PRIMARY KEY,
    CONSTRAINT fk_profile_admin
        FOREIGN KEY (profile_id)
        REFERENCES profile_profiles(id)
        ON DELETE CASCADE
);