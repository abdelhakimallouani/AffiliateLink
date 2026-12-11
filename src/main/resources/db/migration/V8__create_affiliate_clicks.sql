
CREATE TABLE affiliate_clicks (
    id UUID PRIMARY KEY,

    participation_id BIGINT NOT NULL,

    ip_hash VARCHAR(64) NOT NULL,

    billable BOOLEAN NOT NULL DEFAULT FALSE,

    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,

    CONSTRAINT fk_click_participation
        FOREIGN KEY (participation_id)
        REFERENCES affiliate_participations(id)
);

CREATE INDEX idx_click_participation_ip_created
    ON affiliate_clicks (
        participation_id,
        ip_hash,
        created_at
    );

CREATE INDEX idx_click_billable_created
    ON affiliate_clicks (
        participation_id,
        ip_hash,
        created_at
    )
    WHERE billable = TRUE;
