ALTER TABLE verifications

    ADD COLUMN reviewed_by VARCHAR(255),

    ADD COLUMN reviewed_at TIMESTAMP WITH TIME ZONE,

    ADD COLUMN review_reason VARCHAR(1000);