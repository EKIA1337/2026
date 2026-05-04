-- =============================================
-- PC Store Migration V2: Add missing categories and products from Android App
-- =============================================

USE pc_store;

-- Add missing categories (App has 14, DB had 7)
INSERT INTO `category` (`id`, `name`, `sort_order`) VALUES
(8, 'Cooling', 8),
(9, 'Motherboard', 9),
(10, 'Keyboard', 10),
(11, 'Mouse', 11),
(12, 'Audio', 12),
(13, 'Networking', 13),
(14, 'Accessories', 14);

-- Add missing products (App has 36 total, DB had 16)
INSERT INTO `product` (`id`, `name`, `category_id`, `price`, `image`, `description`, `stock`, `sales`, `status`) VALUES
(17, 'G.Skill Trident Z5 RGB 32GB',    4, 179.99, NULL, 'DDR5-6000MHz, CL30, 2x16GB Kit, RGB Lighting', 120, 380, 1),
(18, 'Kingston Fury Beast 16GB',        4, 89.99,  NULL, 'DDR5-5200MHz, CL40, 1x16GB, Low Profile', 250, 520, 1),
(19, 'WD Black SN850X 1TB',             5, 159.99, NULL, 'PCIe 4.0 NVMe M.2 SSD, 7300MB/s Read', 180, 650, 1),
(20, 'Seagate Barracuda 4TB HDD',       5, 89.99,  NULL, '3.5-inch SATA HDD, 5400RPM, 256MB Cache', 200, 400, 1),
(21, 'EVGA SuperNOVA 850W',             7, 149.99, NULL, '850W 80+ Gold, Fully Modular, 10yr Warranty', 90, 280, 1),
(22, 'Fractal Design Define 7',         6, 189.99, NULL, 'Mid-Tower ATX Case, Sound Dampened, Modular', 70, 210, 1),
(23, 'ASUS ROG Strix X670E',            9, 449.99, NULL, 'AM5 ATX Motherboard, DDR5, PCIe 5.0, WiFi 6E', 40, 180, 1),
(24, 'MSI MPG Z790 Carbon',             9, 399.99, NULL, 'LGA1700 ATX Motherboard, DDR5, PCIe 5.0, WiFi 6E', 50, 200, 1),
(25, 'Noctua NH-D15 CPU Cooler',        8, 99.99,  NULL, 'Dual Tower CPU Cooler, 2x 140mm Fans, 250W TDP', 100, 500, 1),
(26, 'Corsair H100i RGB Elite',         8, 159.99, NULL, '240mm AIO Liquid Cooler, RGB Pump Head', 75, 350, 1),
(27, 'Corsair K70 RGB TKL',             10, 169.99, NULL, 'TKL Mechanical Keyboard, Cherry MX Red, RGB', 110, 420, 1),
(28, 'Razer BlackWidow V4 Pro',         10, 229.99, NULL, 'Full-size Mechanical Keyboard, Green Switches, RGB', 80, 300, 1),
(29, 'Logitech G Pro X Superlight',     11, 159.99, NULL, 'Wireless Gaming Mouse, 25600 DPI, 63g Ultralight', 130, 600, 1),
(30, 'Razer DeathAdder V3',             11, 99.99,  NULL, 'Ergonomic Gaming Mouse, 30000 DPI, 59g', 150, 550, 1),
(31, 'HyperX Cloud Alpha',              12, 99.99,  NULL, 'Gaming Headset, Dual Chamber Drivers, Detachable Mic', 120, 480, 1),
(32, 'SteelSeries Arctis 7P',           12, 149.99, NULL, 'Wireless Gaming Headset, 30hr Battery, ClearCast Mic', 95, 370, 1),
(33, 'TP-Link Archer AX6000',           13, 249.99, NULL, 'WiFi 6 Router, Dual Band, 8-Stream, 4804Mbps', 60, 240, 1),
(34, 'ASUS AX6000 Router',              13, 349.99, NULL, 'WiFi 6 Gaming Router, AiMesh, AiProtection Pro', 45, 180, 1),
(35, 'CableMod Custom Cables',          14, 89.99,  NULL, 'Custom Sleeved PSU Cable Kit, Multiple Colors', 200, 350, 1),
(36, 'Monitor Stand Dual',              14, 79.99,  NULL, 'Dual Monitor Desk Mount, 13-32 inch, VESA 75/100', 160, 420, 1);
