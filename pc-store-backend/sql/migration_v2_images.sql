-- =============================================
-- Update product images to match Android App resources
-- =============================================

USE pc_store;

-- Update products that have images in the App
UPDATE `product` SET `image` = '/images/products/product_rtx_4090.jpeg' WHERE `id` = 5;
UPDATE `product` SET `image` = '/images/products/product_rx_7900_xtx.jpeg' WHERE `id` = 6;
UPDATE `product` SET `image` = '/images/products/product_rtx_4080.jpeg' WHERE `id` = 7;
UPDATE `product` SET `image` = '/images/products/product_rx_7800_xt.jpeg' WHERE `id` = 8;
UPDATE `product` SET `image` = '/images/products/product_i9_13900k.jpeg' WHERE `id` = 9;
UPDATE `product` SET `image` = '/images/products/product_ryzen_9_7950x.jpeg' WHERE `id` = 10;
UPDATE `product` SET `image` = '/images/products/product_i7_13700k.jpeg' WHERE `id` = 11;
UPDATE `product` SET `image` = '/images/products/product_ryzen_7_7800x3d.jpeg' WHERE `id` = 12;
UPDATE `product` SET `image` = '/images/products/product_asus_x670e.jpeg' WHERE `id` = 23;
UPDATE `product` SET `image` = '/images/products/product_msi_z790_carbon.jpeg' WHERE `id` = 24;
