
-- ============================================
-- V11: Recreate affiliate budgets and commissions
-- ============================================

-- 1. CAMPAIGN BUDGETS

CREATE TABLE IF NOT EXISTS affiliate_campaign_budgets (
    id BIGSERIAL PRIMARY KEY,

    campaign_id BIGINT NOT NULL,

    total_amount NUMERIC(12, 2) NOT NULL,

    committed_amount NUMERIC(12, 2) NOT NULL DEFAULT 0,

    CONSTRAINT uk_campaign_budget_campaign
        UNIQUE (campaign_id),

    CONSTRAINT chk_budget_total_positive
        CHECK (total_amount > 0),

    CONSTRAINT chk_budget_committed_non_negative
        CHECK (committed_amount >= 0),

    CONSTRAINT chk_budget_not_exceeded
        CHECK (committed_amount <= total_amount)
);

-- 2. COMMISSIONS

CREATE TABLE IF NOT EXISTS affiliate_commissions (
    id BIGSERIAL PRIMARY KEY,

    campaign_id BIGINT NOT NULL,

    conversion_id BIGINT NULL,

    click_id UUID NULL,

    amount NUMERIC(12, 2) NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'EN_ATTENTE',

    rejection_reason VARCHAR(500),

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_commission_conversion
        FOREIGN KEY (conversion_id)
        REFERENCES affiliate_conversions(id),

    CONSTRAINT fk_commission_click
        FOREIGN KEY (click_id)
        REFERENCES affiliate_clicks(id),

    CONSTRAINT chk_commission_amount_positive
        CHECK (amount > 0),

    CONSTRAINT chk_commission_status
        CHECK (status IN ('EN_ATTENTE', 'VALIDEE', 'REFUSEE')),

    CONSTRAINT chk_commission_single_source
        CHECK (
            (conversion_id IS NOT NULL AND click_id IS NULL)
            OR
            (conversion_id IS NULL AND click_id IS NOT NULL)
        )
);

-- 3. UNIQUE INDEXES

CREATE UNIQUE INDEX IF NOT EXISTS uk_commission_conversion
    ON affiliate_commissions(conversion_id)
    WHERE conversion_id IS NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uk_commission_click
    ON affiliate_commissions(click_id)
    WHERE click_id IS NOT NULL;

-- 4. PERFORMANCE INDEX

CREATE INDEX IF NOT EXISTS idx_commission_campaign
    ON affiliate_commissions(campaign_id);
