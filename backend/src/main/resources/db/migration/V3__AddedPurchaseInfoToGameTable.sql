ALTER TABLE dbo.games
    ADD purchased_on DATE NULL,
        purchased_from VARCHAR(100) NULL,
        purchase_price DECIMAL(10, 2) NULL;