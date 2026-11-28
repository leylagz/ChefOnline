ALTER TABLE withdrawals
    ADD COLUMN card_holder VARCHAR(100),
    ADD COLUMN card_account VARCHAR(30);

ALTER TABLE withdrawals
    ADD CONSTRAINT withdrawal_card_details_check
        CHECK (
            (card_holder IS NULL AND card_account IS NULL)
                OR
            (
                card_holder IS NOT NULL
                    AND card_account IS NOT NULL
                    AND LENGTH(TRIM(card_holder)) > 0
                    AND card_account ~ '^DEMO-[0-9]{8}$'
                )
            );