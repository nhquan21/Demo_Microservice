-- app_user
CREATE TABLE app_user (
                          id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                          username VARCHAR(50) NOT NULL UNIQUE,
                          password VARCHAR(100) NOT NULL,
                          email VARCHAR(50) NOT NULL,
                          role VARCHAR(50) NOT NULL
);

-- customers
CREATE TABLE customers (
                           id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                           balance DECIMAL(15,2),
                           user_id BIGINT UNIQUE,
                           CONSTRAINT fk_account FOREIGN KEY (user_id) REFERENCES app_user(id)
);

-- categories
CREATE TABLE categories (
                            id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                            name VARCHAR(50) NOT NULL,
                            status BOOLEAN NOT NULL DEFAULT TRUE,
                            logo VARCHAR(255) NOT NULL,
                            public_id UUID NOT NULL
);

-- products
CREATE TABLE products (
                          id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                          name VARCHAR(200) NOT NULL,
                          price DECIMAL(15,2) NOT NULL,
                          quantity INT NOT NULL,
                          category_id BIGINT,
                          product_type VARCHAR(20),
                          image VARCHAR(255) NOT NULL,
                          warranty INT,
                          power INT,
                          size VARCHAR(10),
                          material VARCHAR(50),
                          public_id UUID NOT NULL,
                          CONSTRAINT fk_products FOREIGN KEY (category_id) REFERENCES categories(id),
                          created_date TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          last_modified_date TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
                      );

-- orders
CREATE TABLE orders (
                        id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                        transaction_date TIMESTAMP,
                        customer_id BIGINT,
                        total_amount DECIMAL(15,2),
                        public_id UUID NOT NULL,
                        CONSTRAINT fk_orders FOREIGN KEY (customer_id) REFERENCES customers(id)
);

-- order_items
CREATE TABLE order_items (
                             id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                             order_id BIGINT,
                             product_id BIGINT,
                             quantity INT NOT NULL,
                             price_at_purchase DECIMAL(15,2) NOT NULL,
                             public_id UUID NOT NULL,
                             CONSTRAINT fk_order FOREIGN KEY (order_id) REFERENCES orders(id),
                             CONSTRAINT fk_product FOREIGN KEY (product_id) REFERENCES products(id)
);
INSERT INTO public.app_user(username, role, email, password)
VALUES
    ('admin', 'ROLE_ADMIN', 'admin@gmail.com', '$2a$10$UVDgYSxKpSeYyOzqcXZdfejJ1QGh.pKJovM/bBn1wta32uj/vxPwi'),
    ('quan', 'ROLE_USER', 'quan@gmail.com', '$2a$10$xUDWJdFiU9QAepTvFon67.e1xzIW8R6CHLGYr/CKSqTgWZ8Y6T5si');

INSERT INTO public.categories(
    name, status, logo, public_id)
VALUES ('MSI',true, 'https://quan-hotel-images.s3.ap-southeast-2.amazonaws.com/8dd32b8a-f9a1-49ec-aae2-81eeb83e22a7_7a5f37c4-c53b-4676-82d9-840b17a18467_msi-logo.png', '45820b43-a879-4f82-b45c-40d84d86eabb'),
       ('Acer', true, 'https://quan-hotel-images.s3.ap-southeast-2.amazonaws.com/43eae521-c1f0-442e-88b3-57b4db0abd2e_a199bc70-f07e-40a4-aa26-dff3d7bf03d4_logo-acer.jpg', 'fa032109-88f7-4673-af7b-a655f46b10ee'),
       ('DELL', true, 'https://quan-hotel-images.s3.ap-southeast-2.amazonaws.com/1cbee25f-a4f9-4103-a034-8796038457b4_ced7ac66-e1b3-42cc-804f-5bb136466098_Logo-dell.png', '12c33f7f-b695-4c96-97e3-4e9d267f6506'),
       ('ASUS', true, 'https://quan-hotel-images.s3.ap-southeast-2.amazonaws.com/10b5d687-03bc-4d6d-b93e-972ed8728383_logo-asus.jpg', '190376f4-1023-4fcb-9831-9c7f20488ece');

INSERT INTO public.products(
    name, price, quantity, category_id, product_type, image, warranty, power, size, material, public_id)
VALUES
    ( 'Acer Nitro 6',
      1500000,
      10,
      2,
      'Laptop',
      'https://quan-hotel-images.s3.ap-southeast-2.amazonaws.com/4f1925e5-00c8-4287-a31b-1ff13009a46b_c6ad5b3f-2374-4f6a-a4fb-7c4a30e5ac6d_laptop-acer-nitro-6.jpg',
      22,
      11,
      'RAM_16GB',
      'Nhom',
      'b6a5cd88-efbf-458c-b586-b049db3b37cb'
    ),
    ( 'Dell In Spiron',
      1700000,
      14,
      3,
      'Laptop',
      'https://quan-hotel-images.s3.ap-southeast-2.amazonaws.com/b534aa08-c706-4e8e-bf64-24ee31bff2e7_9b0d6912-78c3-4fea-a445-549221d2bdd0_Dell_Inspiron.jpg',
      22,
      11,
      'RAM_8GB',
      'Nhom',
      '6bcf6e4c-7a8c-46b0-af39-c8de1d4a1c63'
    ),
    ( 'Asus vivobook pro',
      13000000,
      4,
      4,
      'Laptop',
      'https://quan-hotel-images.s3.ap-southeast-2.amazonaws.com/ea9dc157-f680-4b28-a496-6cbcf49bf31c_Asus-Vivobokk-pro.webp',
      16,
      1,
      'RAM_8GB',
      'Nhom',
      'ba2b5c6c-b1ed-4056-95e9-71ba3b6a7c28'
    ),
    ( 'MSI GF63',
      2000000,
      8,
      1,
      'Laptop',
      'https://quan-hotel-images.s3.ap-southeast-2.amazonaws.com/353a840b-f77b-49bb-909f-90e80e8be813_msi-gf63.jpg',
      15,
      1,
      'RAM_16GB',
      'Nhom',
      '6fef7e88-f5db-4c11-95f7-5a2c18d9c5a3'
    ),
    ( 'MSI Cryborg 15 AI',
      18000000,
      6,
      1,
      'Laptop',
      'https://quan-hotel-images.s3.ap-southeast-2.amazonaws.com/6c4944d2-1c5b-47cc-b475-0209bf90a7be_msi_cyborg_15_ai.jpg',
      11,
      1,
      'RAM_32GB',
      'Nhom',
      '30bac393-18a1-4e24-98b7-f7e46aac27a1'
    );