INSERT INTO users (id, full_name, email, base_currency)
VALUES (1, 'Ba Thinh Vuong', 'bathinh1211@gmail.com', 'CAD');

INSERT INTO accounts (id, user_id, name, account_type, currency, balance) VALUES
(1, 1, 'CIBC Smart Chequing', 'CHEQUING', 'CAD', 4250.00),
(2, 1, 'Wise Multi-Currency USD', 'SAVINGS', 'USD', 1150.00);

INSERT INTO categories (id, name, type) VALUES
(1, 'Dining', 'EXPENSE'),
(2, 'Transit', 'EXPENSE'),
(3, 'Groceries', 'EXPENSE'),
(4, 'Software & Tech', 'EXPENSE'),
(5, 'Utilities', 'EXPENSE'),
(6, 'Salary', 'INCOME'),
(7, 'Uncategorized', 'EXPENSE');

INSERT INTO budgets (id, user_id, category_id, monthly_limit, currency, budget_month) VALUES
(1, 1, 1, 350.00, 'CAD', '2026-12'),
(2, 1, 2, 160.00, 'CAD', '2026-12'),
(3, 1, 3, 450.00, 'CAD', '2026-12');

INSERT INTO transactions (account_id, category_id, amount, original_currency, converted_amount, description, categorization_source, transaction_date) VALUES
(1, 1, 14.75, 'CAD', 14.75, 'TIM HORTONS #1042 TORONTO', 'GEMINI_AI', '2026-12-02'),
(1, 2, 156.00, 'CAD', 156.00, 'PRESTO MONTHLY PASS TTC', 'RULE_FALLBACK', '2026-12-03'),
(1, 3, 84.30, 'CAD', 84.30, 'NO FRILLS DUNDAS WEST', 'GEMINI_AI', '2026-12-06'),
(2, 4, 20.00, 'USD', 27.60, 'GITHUB COPILOT SUBSCRIPTION', 'GEMINI_AI', '2026-12-08');

ALTER TABLE users ALTER COLUMN id RESTART WITH 10;
ALTER TABLE accounts ALTER COLUMN id RESTART WITH 10;
ALTER TABLE categories ALTER COLUMN id RESTART WITH 10;
ALTER TABLE budgets ALTER COLUMN id RESTART WITH 10;
ALTER TABLE transactions ALTER COLUMN id RESTART WITH 10;