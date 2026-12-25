-- Hibernate no crea secuencias que no sean de un @Id, por eso se declara aquí.
CREATE SEQUENCE IF NOT EXISTS account_number_seq START WITH 1 INCREMENT BY 1;

-- Un solo titular por cuenta. JPA no permite declarar índices parciales.
CREATE UNIQUE INDEX IF NOT EXISTS uk_account_holders_primary ON account_holders (account_id) WHERE holder_type = 'PRIMARY';
