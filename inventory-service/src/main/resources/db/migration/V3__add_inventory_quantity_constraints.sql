ALTER TABLE inventories
    ADD CONSTRAINT ck_inventory_quantities
        CHECK (
            total_quantity >= 0
                AND reserved_quantity >= 0
                AND reserved_quantity <= total_quantity
            );

ALTER TABLE stock_reservations
    ADD CONSTRAINT ck_reservation_quantity
        CHECK (quantity > 0);