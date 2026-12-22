CREATE TABLE inventories (
                             id UUID NOT NULL,
                             created_at TIMESTAMP WITH TIME ZONE NOT NULL,
                             product_id UUID NOT NULL,
                             reserved_quantity INTEGER NOT NULL,
                             total_quantity INTEGER NOT NULL,
                             updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
                             version BIGINT NOT NULL,

                             CONSTRAINT inventories_pkey PRIMARY KEY (id),

                             CONSTRAINT uk_inventory_product
                                 UNIQUE (product_id)
);