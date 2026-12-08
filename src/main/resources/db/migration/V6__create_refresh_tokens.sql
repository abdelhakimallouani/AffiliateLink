
CREATE TABLE security_refresh_tokens (
    id BIGSERIAL PRIMARY KEY,

    token_hash VARCHAR(64) NOT NULL UNIQUE,

    profile_id BIGINT NOT NULL,

    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,

    revoked BOOLEAN NOT NULL DEFAULT FALSE,

    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_refresh_token_profile
        FOREIGN KEY (profile_id)
        REFERENCES profile_profiles(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_refresh_token_profile
    ON security_refresh_tokens(profile_id);
