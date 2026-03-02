INSERT INTO accounts (id, account_number, account_type, initial_balance, current_balance, status, client_id)
VALUES (1, '478758', 'AHORRO',    2000, 1425, TRUE, 1),
       (2, '225487', 'CORRIENTE',  100,  700, TRUE, 2),
       (3, '495878', 'AHORRO',       0,  150, TRUE, 3),
       (4, '496825', 'AHORRO',     540,    0, TRUE, 2),
       (5, '585545', 'CORRIENTE', 1000, 1000, TRUE, 1);

INSERT INTO transactions (id, transaction_type, amount, balance_before, balance_after, account_id)
VALUES (1, 'RETIRO',   575.00, 2000.00, 1425.00, 1),
       (2, 'DEPOSITO', 600.00,  100.00,  700.00, 2),
       (3, 'DEPOSITO', 150.00,    0.00,  150.00, 3),
       (4, 'RETIRO',   540.00,  540.00,    0.00, 4);