-- =====================================================================
-- SuperGest - schema for Module 2 (Products, Suppliers and Purchasing)
-- plus the shared tables this module needs in order to run.
-- MySQL 8.0.16 or later (CHECK constraints are enforced from that version).
--
-- Run it inside an EMPTY database that you have already selected.
-- Amounts are whole FCFA (no decimals), so they are stored as BIGINT.
-- =====================================================================

-- ---------------------------------------------------------------------
-- A. Shared core (Module 1 owns users and audit, Module 3 owns stock)
-- ---------------------------------------------------------------------

CREATE TABLE app_user (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    username      VARCHAR(50)  NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_app_user PRIMARY KEY (id),
    CONSTRAINT uq_app_user_username UNIQUE (username),
    CONSTRAINT ck_app_user_role CHECK (role IN
        ('ADMINISTRATOR', 'MANAGER', 'CASHIER', 'STOREKEEPER', 'PURCHASING_OFFICER'))
) ENGINE = InnoDB;

CREATE TABLE audit_log (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    user_id    BIGINT       NULL,               -- NULL when a login fails for an unknown user
    action     VARCHAR(50)  NOT NULL,
    details    VARCHAR(500) NOT NULL,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_audit_log PRIMARY KEY (id),
    CONSTRAINT fk_audit_log_user FOREIGN KEY (user_id) REFERENCES app_user (id),
    INDEX ix_audit_log_created (created_at)
) ENGINE = InnoDB;

CREATE TABLE location (
    id     BIGINT      NOT NULL AUTO_INCREMENT,
    name   VARCHAR(80) NOT NULL,
    type   VARCHAR(20) NOT NULL,
    active BOOLEAN     NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_location PRIMARY KEY (id),
    CONSTRAINT uq_location_name UNIQUE (name),
    CONSTRAINT ck_location_type CHECK (type IN ('WAREHOUSE', 'STOREROOM', 'SHELF', 'BRANCH'))
) ENGINE = InnoDB;

-- One counter per document type and year: PO-2026-0001, GR-2026-0001 ...
CREATE TABLE document_sequence (
    prefix      VARCHAR(5) NOT NULL,
    year        SMALLINT   NOT NULL,
    last_number INT        NOT NULL,
    CONSTRAINT pk_document_sequence PRIMARY KEY (prefix, year),
    CONSTRAINT ck_document_sequence_value CHECK (last_number > 0)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- B. Products and categories
-- ---------------------------------------------------------------------

CREATE TABLE category (
    id        BIGINT      NOT NULL AUTO_INCREMENT,
    name      VARCHAR(80) NOT NULL,
    parent_id BIGINT      NULL,                 -- NULL = main category
    active    BOOLEAN     NOT NULL DEFAULT TRUE,
    CONSTRAINT pk_category PRIMARY KEY (id),
    CONSTRAINT uq_category_name UNIQUE (name),
    CONSTRAINT fk_category_parent FOREIGN KEY (parent_id) REFERENCES category (id)
) ENGINE = InnoDB;

CREATE TABLE product (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    code           VARCHAR(30)   NOT NULL,
    barcode        VARCHAR(30)   NULL,
    name           VARCHAR(120)  NOT NULL,
    category_id    BIGINT        NOT NULL,
    unit           VARCHAR(20)   NOT NULL,
    purchase_price BIGINT        NOT NULL,      -- FCFA, excluding VAT
    selling_price  BIGINT        NOT NULL,      -- FCFA, excluding VAT
    vat_rate       DECIMAL(5, 2) NOT NULL DEFAULT 19.25,
    reorder_level  INT           NOT NULL DEFAULT 0,
    expiry_tracked BOOLEAN       NOT NULL DEFAULT FALSE,
    active         BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_product PRIMARY KEY (id),
    CONSTRAINT uq_product_code UNIQUE (code),
    CONSTRAINT uq_product_barcode UNIQUE (barcode),
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES category (id),
    CONSTRAINT ck_product_unit CHECK (unit IN ('PIECE', 'KILOGRAM', 'LITRE', 'PACK', 'CARTON')),
    CONSTRAINT ck_product_prices CHECK (purchase_price > 0 AND selling_price >= purchase_price),
    CONSTRAINT ck_product_vat CHECK (vat_rate BETWEEN 0 AND 100),
    CONSTRAINT ck_product_reorder CHECK (reorder_level >= 0),
    INDEX ix_product_name (name)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- C. Suppliers
-- ---------------------------------------------------------------------

CREATE TABLE supplier (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    name               VARCHAR(120) NOT NULL,
    contact_person     VARCHAR(100) NULL,
    phone              VARCHAR(20)  NOT NULL,
    email              VARCHAR(120) NULL,
    address            VARCHAR(200) NULL,
    payment_terms_days INT          NOT NULL DEFAULT 30,
    active             BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_supplier PRIMARY KEY (id),
    CONSTRAINT uq_supplier_name UNIQUE (name),
    CONSTRAINT ck_supplier_terms CHECK (payment_terms_days BETWEEN 0 AND 180)
) ENGINE = InnoDB;

-- Many-to-many: a supplier supplies many products, a product has many suppliers.
CREATE TABLE supplier_product (
    supplier_id  BIGINT NOT NULL,
    product_id   BIGINT NOT NULL,
    supply_price BIGINT NOT NULL,               -- price asked by THIS supplier
    CONSTRAINT pk_supplier_product PRIMARY KEY (supplier_id, product_id),
    CONSTRAINT fk_supplier_product_supplier FOREIGN KEY (supplier_id) REFERENCES supplier (id),
    CONSTRAINT fk_supplier_product_product FOREIGN KEY (product_id) REFERENCES product (id),
    CONSTRAINT ck_supplier_product_price CHECK (supply_price > 0)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- D. Purchase orders
-- ---------------------------------------------------------------------

CREATE TABLE purchase_order (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    order_number  VARCHAR(20)  NOT NULL,
    supplier_id   BIGINT       NOT NULL,
    status        VARCHAR(20)  NOT NULL DEFAULT 'DRAFT',
    order_date    DATE         NOT NULL,
    expected_date DATE         NULL,
    notes         VARCHAR(300) NULL,
    created_by    BIGINT       NOT NULL,
    approved_by   BIGINT       NULL,            -- the manager who approved and sent it
    sent_at       DATETIME     NULL,
    CONSTRAINT pk_purchase_order PRIMARY KEY (id),
    CONSTRAINT uq_purchase_order_number UNIQUE (order_number),
    CONSTRAINT fk_purchase_order_supplier FOREIGN KEY (supplier_id) REFERENCES supplier (id),
    CONSTRAINT fk_purchase_order_creator FOREIGN KEY (created_by) REFERENCES app_user (id),
    CONSTRAINT fk_purchase_order_approver FOREIGN KEY (approved_by) REFERENCES app_user (id),
    CONSTRAINT ck_purchase_order_status CHECK (status IN
        ('DRAFT', 'SENT', 'PARTIALLY_RECEIVED', 'RECEIVED', 'CANCELLED')),
    CONSTRAINT ck_purchase_order_dates CHECK (expected_date IS NULL OR expected_date >= order_date),
    INDEX ix_purchase_order_status (status),
    INDEX ix_purchase_order_date (order_date)
) ENGINE = InnoDB;

-- unit_cost and vat_rate are copied from the product on purpose: they are the
-- price agreed on that day and must not change when the product changes later.
CREATE TABLE purchase_order_line (
    id                BIGINT        NOT NULL AUTO_INCREMENT,
    purchase_order_id BIGINT        NOT NULL,
    product_id        BIGINT        NOT NULL,
    quantity_ordered  INT           NOT NULL,
    unit_cost         BIGINT        NOT NULL,
    vat_rate          DECIMAL(5, 2) NOT NULL,
    CONSTRAINT pk_purchase_order_line PRIMARY KEY (id),
    CONSTRAINT uq_purchase_order_line UNIQUE (purchase_order_id, product_id),
    CONSTRAINT fk_purchase_order_line_order FOREIGN KEY (purchase_order_id)
        REFERENCES purchase_order (id) ON DELETE CASCADE,
    CONSTRAINT fk_purchase_order_line_product FOREIGN KEY (product_id) REFERENCES product (id),
    CONSTRAINT ck_purchase_order_line_qty CHECK (quantity_ordered > 0),
    CONSTRAINT ck_purchase_order_line_cost CHECK (unit_cost > 0),
    CONSTRAINT ck_purchase_order_line_vat CHECK (vat_rate BETWEEN 0 AND 100)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- E. Goods received
-- ---------------------------------------------------------------------

CREATE TABLE goods_receipt (
    id                BIGINT      NOT NULL AUTO_INCREMENT,
    receipt_number    VARCHAR(20) NOT NULL,
    purchase_order_id BIGINT      NOT NULL,
    location_id       BIGINT      NOT NULL,
    received_by       BIGINT      NOT NULL,
    received_at       DATETIME    NOT NULL,
    CONSTRAINT pk_goods_receipt PRIMARY KEY (id),
    CONSTRAINT uq_goods_receipt_number UNIQUE (receipt_number),
    CONSTRAINT fk_goods_receipt_order FOREIGN KEY (purchase_order_id) REFERENCES purchase_order (id),
    CONSTRAINT fk_goods_receipt_location FOREIGN KEY (location_id) REFERENCES location (id),
    CONSTRAINT fk_goods_receipt_user FOREIGN KEY (received_by) REFERENCES app_user (id),
    INDEX ix_goods_receipt_date (received_at)
) ENGINE = InnoDB;

-- The product is not repeated here: it is found through the order line (3NF).
CREATE TABLE goods_receipt_line (
    id                     BIGINT NOT NULL AUTO_INCREMENT,
    goods_receipt_id       BIGINT NOT NULL,
    purchase_order_line_id BIGINT NOT NULL,
    quantity               INT    NOT NULL,
    expiry_date            DATE   NULL,
    CONSTRAINT pk_goods_receipt_line PRIMARY KEY (id),
    CONSTRAINT uq_goods_receipt_line UNIQUE (goods_receipt_id, purchase_order_line_id),
    CONSTRAINT fk_goods_receipt_line_receipt FOREIGN KEY (goods_receipt_id) REFERENCES goods_receipt (id),
    CONSTRAINT fk_goods_receipt_line_order_line FOREIGN KEY (purchase_order_line_id)
        REFERENCES purchase_order_line (id),
    CONSTRAINT ck_goods_receipt_line_qty CHECK (quantity > 0),
    INDEX ix_goods_receipt_line_expiry (expiry_date)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- F. Supplier invoices and payments
-- ---------------------------------------------------------------------

CREATE TABLE supplier_invoice (
    id                BIGINT      NOT NULL AUTO_INCREMENT,
    supplier_id       BIGINT      NOT NULL,
    invoice_number    VARCHAR(40) NOT NULL,     -- number printed by the supplier
    purchase_order_id BIGINT      NOT NULL,
    invoice_date      DATE        NOT NULL,
    due_date          DATE        NOT NULL,
    amount            BIGINT      NOT NULL,     -- FCFA, including VAT
    created_by        BIGINT      NOT NULL,
    CONSTRAINT pk_supplier_invoice PRIMARY KEY (id),
    CONSTRAINT uq_supplier_invoice_number UNIQUE (supplier_id, invoice_number),
    CONSTRAINT fk_supplier_invoice_supplier FOREIGN KEY (supplier_id) REFERENCES supplier (id),
    CONSTRAINT fk_supplier_invoice_order FOREIGN KEY (purchase_order_id) REFERENCES purchase_order (id),
    CONSTRAINT fk_supplier_invoice_user FOREIGN KEY (created_by) REFERENCES app_user (id),
    CONSTRAINT ck_supplier_invoice_amount CHECK (amount > 0),
    CONSTRAINT ck_supplier_invoice_dates CHECK (due_date >= invoice_date),
    INDEX ix_supplier_invoice_due (due_date)
) ENGINE = InnoDB;

CREATE TABLE supplier_payment (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    invoice_id   BIGINT      NOT NULL,
    method       VARCHAR(20) NOT NULL,
    amount       BIGINT      NOT NULL,
    reference    VARCHAR(60) NULL,              -- transaction number, NULL for cash
    payment_date DATE        NOT NULL,
    recorded_by  BIGINT      NOT NULL,
    CONSTRAINT pk_supplier_payment PRIMARY KEY (id),
    CONSTRAINT fk_supplier_payment_invoice FOREIGN KEY (invoice_id) REFERENCES supplier_invoice (id),
    CONSTRAINT fk_supplier_payment_user FOREIGN KEY (recorded_by) REFERENCES app_user (id),
    CONSTRAINT ck_supplier_payment_method CHECK (method IN ('CASH', 'MOBILE_MONEY', 'BANK_TRANSFER')),
    CONSTRAINT ck_supplier_payment_amount CHECK (amount > 0),
    CONSTRAINT ck_supplier_payment_reference CHECK (method = 'CASH' OR reference IS NOT NULL)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- G. Stock (minimum needed to receive goods; Module 3 extends this part)
-- ---------------------------------------------------------------------

-- quantity could be recalculated from stock_movement. It is stored as a justified
-- denormalisation: the point of sale must read it quickly and lock one single row.
CREATE TABLE stock (
    product_id  BIGINT NOT NULL,
    location_id BIGINT NOT NULL,
    quantity    INT    NOT NULL DEFAULT 0,
    CONSTRAINT pk_stock PRIMARY KEY (product_id, location_id),
    CONSTRAINT fk_stock_product FOREIGN KEY (product_id) REFERENCES product (id),
    CONSTRAINT fk_stock_location FOREIGN KEY (location_id) REFERENCES location (id),
    CONSTRAINT ck_stock_quantity CHECK (quantity >= 0)
) ENGINE = InnoDB;

CREATE TABLE stock_movement (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    product_id  BIGINT       NOT NULL,
    location_id BIGINT       NOT NULL,
    type        VARCHAR(20)  NOT NULL,
    quantity    INT          NOT NULL,          -- positive = in, negative = out
    reason      VARCHAR(200) NOT NULL,
    user_id     BIGINT       NOT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_stock_movement PRIMARY KEY (id),
    CONSTRAINT fk_stock_movement_product FOREIGN KEY (product_id) REFERENCES product (id),
    CONSTRAINT fk_stock_movement_location FOREIGN KEY (location_id) REFERENCES location (id),
    CONSTRAINT fk_stock_movement_user FOREIGN KEY (user_id) REFERENCES app_user (id),
    CONSTRAINT ck_stock_movement_type CHECK (type IN
        ('PURCHASE', 'SALE', 'RETURN', 'TRANSFER', 'ADJUSTMENT')),
    CONSTRAINT ck_stock_movement_qty CHECK (quantity <> 0),
    INDEX ix_stock_movement_created (created_at)
) ENGINE = InnoDB;
