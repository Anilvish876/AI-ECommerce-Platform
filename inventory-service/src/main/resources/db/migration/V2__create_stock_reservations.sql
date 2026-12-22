CREATE TABLE stock_reservations (
                                    id UUID NOT NULL,
                                    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
                                    order_id UUID NOT NULL,
                                    product_id UUID NOT NULL,
                                    quantity INTEGER NOT NULL,
                                    status VARCHAR(255) NOT NULL,
                                    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
                                    version BIGINT NOT NULL,

                                    CONSTRAINT stock_reservations_pkey PRIMARY KEY (id),

                                    CONSTRAINT uk_reservation_order_product
                                        UNIQUE (order_id, product_id),

                                    CONSTRAINT stock_reservations_status_check
                                        CHECK (status IN ('RESERVED', 'RELEASED', 'CONFIRMED'))
);

CREATE INDEX idx_reservation_order
    ON stock_reservations (order_id);

CREATE INDEX idx_reservation_product_status
    ON stock_reservations (product_id, status);