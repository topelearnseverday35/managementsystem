DROP INDEX idx_customer_id_card;
CREATE UNIQUE INDEX "uq_Customer_id_card" ON customer (id_type, id_number);
