-- Insert sample members
INSERT INTO members (first_name, last_name, email, phone_number, address, date_of_birth, member_number, member_status, join_date, created_at, updated_at) VALUES
('John', 'Doe', 'john.doe@example.com', '+1234567890', '123 Main St, City, State 12345', '1985-06-15', 'MEM00001', 'ACTIVE', CURRENT_DATE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Jane', 'Smith', 'jane.smith@example.com', '+1234567891', '456 Oak Ave, City, State 12345', '1990-03-22', 'MEM00002', 'ACTIVE', CURRENT_DATE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Bob', 'Johnson', 'bob.johnson@example.com', '+1234567892', '789 Pine Rd, City, State 12345', '1978-11-08', 'MEM00003', 'ACTIVE', CURRENT_DATE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Alice', 'Williams', 'alice.williams@example.com', '+1234567893', '321 Elm St, City, State 12345', '1992-07-14', 'MEM00004', 'INACTIVE', CURRENT_DATE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Charlie', 'Brown', 'charlie.brown@example.com', '+1234567894', '654 Maple Dr, City, State 12345', '1988-12-03', 'MEM00005', 'ACTIVE', CURRENT_DATE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert sample accounts for the members
INSERT INTO accounts (account_number, account_type, balance, interest_rate, account_status, member_id, created_at, updated_at) VALUES
('SAV001001', 'SAVINGS', 5000.00, 3.50, 'ACTIVE', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('SAV002001', 'SAVINGS', 7500.00, 3.50, 'ACTIVE', 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('SAV003001', 'SAVINGS', 3200.00, 3.50, 'ACTIVE', 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('SAV004001', 'SAVINGS', 1800.00, 3.50, 'INACTIVE', 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('SAV005001', 'SAVINGS', 9200.00, 3.50, 'ACTIVE', 5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert sample loans
INSERT INTO loans (loan_number, loan_type, principal_amount, interest_rate, loan_term_months, monthly_payment, outstanding_balance, start_date, end_date, loan_status, purpose, member_id, created_at, updated_at) VALUES
('LOAN001001', 'PERSONAL', 10000.00, 8.50, 24, 456.78, 8500.00, CURRENT_DATE, DATEADD(MONTH, 24, CURRENT_DATE), 'ACTIVE', 'Home renovation', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('LOAN002001', 'VEHICLE', 25000.00, 7.25, 60, 502.34, 22000.00, CURRENT_DATE, DATEADD(MONTH, 60, CURRENT_DATE), 'ACTIVE', 'Car purchase', 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('LOAN003001', 'EDUCATION', 15000.00, 6.50, 36, 459.81, 12500.00, CURRENT_DATE, DATEADD(MONTH, 36, CURRENT_DATE), 'ACTIVE', 'College tuition', 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);