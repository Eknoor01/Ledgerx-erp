INSERT INTO accounting_records (name, amount, transaction_type, description, customer_id, company_id, created_at, updated_at)
VALUES
  ('Software License Payment', 5000.00, 'DEBIT', 'Annual software licensing fee', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
  ('Client Payment Received', 15000.00, 'CREDIT', 'Payment from client for services', 2, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
  ('Equipment Purchase', 25000.00, 'DEBIT', 'New manufacturing equipment', 3, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
  ('Consulting Revenue', 8000.00, 'CREDIT', 'Consulting services provided', 1, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
