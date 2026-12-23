CREATE TABLE `transaction` (
    id BIGINT NOT NULL AUTO_INCREMENT,
    step INT NOT NULL,
    type VARCHAR(20) NOT NULL,
    amount DECIMAL(20, 2) NOT NULL,
    origin_name VARCHAR(255) NOT NULL,
    origin_old_balance DECIMAL(20, 2) NOT NULL,
    origin_new_balance DECIMAL(20, 2) NOT NULL,
    recipient_name VARCHAR(255) NOT NULL,
    recipient_old_balance DECIMAL(20, 2) NOT NULL,
    recipient_new_balance DECIMAL(20, 2) NOT NULL,
    is_fraud BOOLEAN NOT NULL,
    is_flagged_fraud BOOLEAN NOT NULL,
    PRIMARY KEY (id)
);
