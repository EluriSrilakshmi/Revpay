-- ============================================================
-- RevPay Database Schema for Oracle 26 AI
-- Run this script in SQL*Plus or SQL Developer
-- ============================================================

-- ============================================================
-- DROP EXISTING OBJECTS (for clean install)
-- ============================================================
BEGIN
    FOR t IN (SELECT table_name FROM user_tables WHERE table_name IN (
        'LOAN_APPLICATIONS', 'INVOICES', 'BUSINESSES', 'NOTIFICATIONS',
        'MONEY_REQUESTS', 'PAYMENT_METHODS', 'TRANSACTIONS', 'WALLETS',
        'USER_SECURITY', 'USERS'
    )) LOOP
        EXECUTE IMMEDIATE 'DROP TABLE ' || t.table_name || ' CASCADE CONSTRAINTS';
    END LOOP;
END;
/

BEGIN
    FOR s IN (SELECT sequence_name FROM user_sequences WHERE sequence_name IN (
        'USERS_SEQ', 'WALLETS_SEQ', 'TRANSACTIONS_SEQ', 'PAYMENT_METHODS_SEQ',
        'MONEY_REQUESTS_SEQ', 'NOTIFICATIONS_SEQ', 'BUSINESSES_SEQ',
        'INVOICES_SEQ', 'LOAN_APPLICATIONS_SEQ'
    )) LOOP
        EXECUTE IMMEDIATE 'DROP SEQUENCE ' || s.sequence_name;
    END LOOP;
END;
/

-- ============================================================
-- SEQUENCES
-- ============================================================
CREATE SEQUENCE users_seq START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE wallets_seq START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE transactions_seq START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE payment_methods_seq START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE money_requests_seq START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE notifications_seq START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE businesses_seq START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE invoices_seq START WITH 1 INCREMENT BY 1 NOCACHE;
CREATE SEQUENCE loan_applications_seq START WITH 1 INCREMENT BY 1 NOCACHE;

-- ============================================================
-- USERS TABLE
-- Core user profile data (no sensitive fields)
-- ============================================================
CREATE TABLE users (
    user_id         NUMBER(19) PRIMARY KEY,
    full_name       VARCHAR2(100) NOT NULL,
    email           VARCHAR2(100) NOT NULL UNIQUE,
    phone           VARCHAR2(20) NOT NULL UNIQUE,
    role            VARCHAR2(20) NOT NULL,
    status          VARCHAR2(20) DEFAULT 'ACTIVE' NOT NULL,
    created_at      TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
    updated_at      TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT chk_users_role CHECK (role IN ('PERSONAL', 'BUSINESS', 'ADMIN')),
    CONSTRAINT chk_users_status CHECK (status IN ('ACTIVE', 'LOCKED', 'SUSPENDED'))
);

-- ============================================================
-- USER_SECURITY TABLE
-- Sensitive authentication data (separated for security)
-- ============================================================
CREATE TABLE user_security (
    user_id                 NUMBER(19) PRIMARY KEY,
    password_hash           VARCHAR2(255) NOT NULL,
    transaction_pin_hash    VARCHAR2(255),
    security_question       VARCHAR2(255),
    security_answer_hash    VARCHAR2(255),
    two_factor_enabled      NUMBER(1) DEFAULT 0 NOT NULL,
    failed_login_attempts   NUMBER(3) DEFAULT 0 NOT NULL,
    account_locked_until    TIMESTAMP,
    last_otp_hash           VARCHAR2(255),
    otp_expires_at          TIMESTAMP,
    created_at              TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
    updated_at              TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT fk_user_security_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT chk_two_factor CHECK (two_factor_enabled IN (0, 1))
);

-- ============================================================
-- WALLETS TABLE
-- User wallet with balance (NUMBER(18,2) for money precision)
-- ============================================================
CREATE TABLE wallets (
    wallet_id       NUMBER(19) PRIMARY KEY,
    user_id         NUMBER(19) NOT NULL UNIQUE,
    balance         NUMBER(18,2) DEFAULT 0.00 NOT NULL,
    currency        VARCHAR2(3) DEFAULT 'USD' NOT NULL,
    is_active       NUMBER(1) DEFAULT 1 NOT NULL,
    created_at      TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
    updated_at      TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT fk_wallets_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT chk_wallets_balance CHECK (balance >= 0),
    CONSTRAINT chk_wallets_active CHECK (is_active IN (0, 1))
);

-- ============================================================
-- TRANSACTIONS TABLE
-- All money movements (send, receive, add, withdraw)
-- ============================================================
CREATE TABLE transactions (
    transaction_id  NUMBER(19) PRIMARY KEY,
    from_user_id    NUMBER(19),
    to_user_id      NUMBER(19),
    amount          NUMBER(18,2) NOT NULL,
    type            VARCHAR2(20) NOT NULL,
    status          VARCHAR2(20) DEFAULT 'PENDING' NOT NULL,
    description     VARCHAR2(255),
    created_at      TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT fk_transactions_from FOREIGN KEY (from_user_id) REFERENCES users(user_id),
    CONSTRAINT fk_transactions_to FOREIGN KEY (to_user_id) REFERENCES users(user_id),
    CONSTRAINT chk_transactions_amount CHECK (amount > 0),
    CONSTRAINT chk_transactions_type CHECK (type IN ('SEND', 'RECEIVE', 'ADD_MONEY', 'WITHDRAW', 'TRANSFER')),
    CONSTRAINT chk_transactions_status CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED', 'CANCELLED'))
);

-- ============================================================
-- PAYMENT_METHODS TABLE
-- Encrypted card/bank details
-- ============================================================
CREATE TABLE payment_methods (
    payment_method_id   NUMBER(19) PRIMARY KEY,
    user_id             NUMBER(19) NOT NULL,
    payment_type        VARCHAR2(20) NOT NULL,
    encrypted_details   VARCHAR2(1000) NOT NULL,
    is_default          NUMBER(1) DEFAULT 0 NOT NULL,
    nickname            VARCHAR2(50),
    created_at          TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT fk_payment_methods_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT chk_payment_type CHECK (payment_type IN ('CARD', 'BANK')),
    CONSTRAINT chk_payment_default CHECK (is_default IN (0, 1))
);

-- ============================================================
-- MONEY_REQUESTS TABLE
-- Peer-to-peer money requests
-- ============================================================
CREATE TABLE money_requests (
    request_id      NUMBER(19) PRIMARY KEY,
    from_user_id    NUMBER(19) NOT NULL,
    to_user_id      NUMBER(19) NOT NULL,
    amount          NUMBER(18,2) NOT NULL,
    status          VARCHAR2(20) DEFAULT 'PENDING' NOT NULL,
    note            VARCHAR2(255),
    created_at      TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
    updated_at      TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT fk_money_requests_from FOREIGN KEY (from_user_id) REFERENCES users(user_id),
    CONSTRAINT fk_money_requests_to FOREIGN KEY (to_user_id) REFERENCES users(user_id),
    CONSTRAINT chk_money_requests_amount CHECK (amount > 0),
    CONSTRAINT chk_money_requests_status CHECK (status IN ('PENDING', 'ACCEPTED', 'REJECTED', 'CANCELLED'))
);

-- ============================================================
-- NOTIFICATIONS TABLE
-- User notifications
-- ============================================================
CREATE TABLE notifications (
    notification_id NUMBER(19) PRIMARY KEY,
    user_id         NUMBER(19) NOT NULL,
    type            VARCHAR2(30) NOT NULL,
    message         VARCHAR2(500) NOT NULL,
    is_read         NUMBER(1) DEFAULT 0 NOT NULL,
    created_at      TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT chk_notifications_type CHECK (type IN ('TRANSACTION', 'SECURITY', 'SYSTEM')),
    CONSTRAINT chk_notifications_read CHECK (is_read IN (0, 1))
);

-- ============================================================
-- BUSINESSES TABLE
-- Business profiles for BUSINESS role users
-- ============================================================
CREATE TABLE businesses (
    business_id     NUMBER(19) PRIMARY KEY,
    user_id         NUMBER(19) NOT NULL UNIQUE,
    business_name   VARCHAR2(100) NOT NULL,
    business_type   VARCHAR2(50) NOT NULL,
    tax_id          VARCHAR2(50),
    address         VARCHAR2(255),
    is_verified     NUMBER(1) DEFAULT 0 NOT NULL,
    created_at      TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
    updated_at      TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT fk_businesses_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT chk_businesses_verified CHECK (is_verified IN (0, 1))
);

-- ============================================================
-- INVOICES TABLE
-- Business invoices
-- ============================================================
CREATE TABLE invoices (
    invoice_id      NUMBER(19) PRIMARY KEY,
    business_id     NUMBER(19) NOT NULL,
    customer_name   VARCHAR2(100) NOT NULL,
    customer_email  VARCHAR2(100),
    amount          NUMBER(18,2) NOT NULL,
    status          VARCHAR2(20) DEFAULT 'PENDING' NOT NULL,
    due_date        DATE NOT NULL,
    description     VARCHAR2(255),
    created_at      TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
    paid_at         TIMESTAMP,
    CONSTRAINT fk_invoices_business FOREIGN KEY (business_id) REFERENCES businesses(business_id) ON DELETE CASCADE,
    CONSTRAINT chk_invoices_amount CHECK (amount > 0),
    CONSTRAINT chk_invoices_status CHECK (status IN ('PENDING', 'PAID', 'OVERDUE', 'CANCELLED'))
);

-- ============================================================
-- LOAN_APPLICATIONS TABLE
-- Business loan applications
-- ============================================================
CREATE TABLE loan_applications (
    loan_id         NUMBER(19) PRIMARY KEY,
    business_id     NUMBER(19) NOT NULL,
    amount          NUMBER(18,2) NOT NULL,
    interest_rate   NUMBER(5,2),
    purpose         VARCHAR2(255) NOT NULL,
    status          VARCHAR2(20) DEFAULT 'PENDING' NOT NULL,
    created_at      TIMESTAMP DEFAULT SYSTIMESTAMP NOT NULL,
    reviewed_at     TIMESTAMP,
    CONSTRAINT fk_loans_business FOREIGN KEY (business_id) REFERENCES businesses(business_id) ON DELETE CASCADE,
    CONSTRAINT chk_loans_amount CHECK (amount > 0),
    CONSTRAINT chk_loans_status CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'DISBURSED'))
);

-- ============================================================
-- INDEXES FOR PERFORMANCE
-- ============================================================
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_phone ON users(phone);
CREATE INDEX idx_transactions_from_user ON transactions(from_user_id);
CREATE INDEX idx_transactions_to_user ON transactions(to_user_id);
CREATE INDEX idx_transactions_created ON transactions(created_at);
CREATE INDEX idx_notifications_user ON notifications(user_id, is_read);
CREATE INDEX idx_money_requests_users ON money_requests(from_user_id, to_user_id);

-- ============================================================
-- INITIAL DATA
-- ============================================================
-- Default Admin (Password: Admin@123 - hashed)
INSERT INTO users (user_id, full_name, email, phone, role, status)
VALUES (users_seq.NEXTVAL, 'System Admin', 'admin@revpay.com', '0000000000', 'ADMIN', 'ACTIVE');

INSERT INTO user_security (user_id, password_hash)
VALUES (users_seq.CURRVAL, '$2a$10$8.UnVuG9HHgffUDAlk8qnOn526js6QLf766Lyz9R8GvWNV3WVR8/6');

-- ============================================================
-- COMMIT
-- ============================================================
COMMIT;

-- Verification query
SELECT 'Tables created: ' || COUNT(*) AS result FROM user_tables 
WHERE table_name IN ('USERS', 'USER_SECURITY', 'WALLETS', 'TRANSACTIONS', 
    'PAYMENT_METHODS', 'MONEY_REQUESTS', 'NOTIFICATIONS', 'BUSINESSES', 
    'INVOICES', 'LOAN_APPLICATIONS');

SELECT 'Sequences created: ' || COUNT(*) AS result FROM user_sequences 
WHERE sequence_name LIKE '%_SEQ';
