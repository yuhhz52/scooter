-- Optional local demo catalog, PostgreSQL, after Flyway V910. Not loaded at startup.
-- From the repository root, with the project's Docker Compose database running:
-- docker compose exec -T postgres sh -c 'psql -X -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d "$POSTGRES_DB"' < backend/scripts/seed_scooters.sql
--
-- Vepace EU catalog snapshot 2027-01-02. Source links identify each selected model.
-- Prices use a fixed demo conversion of 30,000 VND/EUR. Stock is simulated.
-- Range and speed are advertised maxima. Where both speeds are published, store
-- the restricted speed first. Imperial units converted using 1 mi = 1.609344 km
-- and 1 lb = 0.45359237 kg. Motor power is the total across all motors.
-- Photos are external links, not locally hosted assets.
BEGIN;
SET LOCAL search_path = public, pg_temp;

CREATE TEMP TABLE scooter_catalog (
    slug text PRIMARY KEY, brand text NOT NULL, model text NOT NULL,
    eur numeric NOT NULL CHECK (eur > 0), color text NOT NULL,
    watts int, peak_w int, speed_kmh int, unlocked_kmh int, range_km int,
    volts numeric, ah numeric, kg numeric, load_kg int, wheel_inches numeric, ip text,
    summary text NOT NULL, photo varchar(255) NOT NULL
) ON COMMIT DROP;

INSERT INTO scooter_catalog VALUES
    -- https://vepace.com/products/dualtron-x-ltd-electric-scooter
    ('dualtron-x-limited', 'Dualtron', 'X Limited', 5499, 'Black',
     5600, 12400, 105, NULL, 169, 84, 66, 82.6, 150, 13, 'IPX5',
     'Hai động cơ 2.800 W đi cùng bộ pin Samsung 84 V và bánh rộng 13 inch.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/x_ltd_00.jpg?v=1792263790&width=800'),
    -- https://vepace.com/products/dualtron-new-storm-electric-scooter
    ('dualtron-new-storm', 'Dualtron', 'New Storm', 3519, 'Black',
     4400, 10000, 89, NULL, 113, 72, 38.5, 49.9, 150, 11, 'IPX5',
     'Bộ pin Samsung tháo rời và cặp lốp không săm 11 inch tự vá.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/DT-New-Storm-Image-1_2048x_ddcd4410-a31d-4c04-ac8d-f672a13c880d.jpg?v=1796680994&width=800'),
    -- https://vepace.com/products/dualtron-city-electric-scooter
    ('dualtron-city-2-0', 'Dualtron', 'City 2.0', 2199, 'Gray',
     2400, 4000, 69, NULL, 80, 60, 27.5, 41.3, 120, 15, 'IPX5',
     'Bánh lớn 15 inch, hai động cơ 1.200 W và pin rời 27,5 Ah.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/MMDUALTRONNEWCITY60V20A_TROTTINETTEELECTRIQUEDUALTRONNEWCITY60V_20Ah.jpg?v=1751484560&width=800'),
    -- https://vepace.com/products/dualtron-victor-limited-electric-scooter
    ('dualtron-victor-limited', 'Dualtron', 'Victor Limited', 1599, 'Black',
     2600, 4250, 79, NULL, 105, 60, 35, 39, 120, 10, 'IPX5',
     'Lốp không săm tự vá với mặt gai hỗn hợp, kết hợp pin Samsung 35 Ah.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/victor_ltd_00.jpg?v=1792263790&width=800'),
    -- https://vepace.com/products/dualtron-spider-max-electric-scooter
    ('dualtron-spider-max', 'Dualtron', 'Spider Max', 1579, 'Gray',
     2400, 4000, 69, NULL, 105, 60, 30, 31.3, 120, 10, 'IPX5',
     'Xe hai động cơ với lốp không săm 10 inch và pin Samsung 60 V.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/SPI_0_sq.jpg?v=1796683318&width=800'),
    -- https://vepace.com/products/dualtron-compact-electric-scooter
    ('dualtron-compact', 'Dualtron', 'Compact', 1799, 'Black',
     2000, 3320, 61, NULL, 105, 60, 30, 34, 120, 8, NULL,
     'Lốp đặc bản rộng 4 inch và bộ pin LG 30 Ah.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/DT-Compact-Image-1_2048x_eb6ac691-a3e0-4c7e-b87b-e0b112ea1f5e.jpg?v=1796680995&width=800'),
    -- https://vepace.com/products/dualtron-forever-long-body-2-0-electric-scooter
    ('dualtron-forever-long-body-2-0', 'Dualtron', 'Forever Long Body 2.0', 1529, 'Black',
     1800, 3000, 64, NULL, 80, 60, 27, 24.5, 120, 10, 'IPX5',
     'Bản thân dài dùng hai động cơ 900 W, pin 27 Ah và lốp có săm.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/DT-Forever-Image-1_2048x_561916a9-5d53-48b2-80c1-ebf1f47bdd25.jpg?v=1796680995&width=800'),
    -- https://vepace.com/products/dualtron-aminia-electric-scooter
    ('dualtron-aminia', 'Dualtron', 'Aminia', 1399, 'Black',
     1800, 2900, 56, NULL, 61, 52, 21, 29.9, 100, 9, 'IPX5',
     'Bánh 9 inch với lốp tự vá và hai động cơ 900 W.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/dualtron-aminia-dual-engine-01.jpg?v=1792252120&width=800'),
    -- https://vepace.com/products/dualtron-sonic-pro-electric-scooter
    ('dualtron-sonic-nano', 'Dualtron', 'Sonic Nano', 499, 'Silver',
     700, 830, 26, NULL, 31, 36, 10.2, 14.5, 100, 8, 'IPX5',
     'Mẫu xe nhỏ gọn với hai bộ pin rời. Tầm hoạt động dưới đây tính cho pin 10,2 Ah.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/dualtron-sonicpro-00.jpg?v=1792255233&width=800'),
    -- https://vepace.com/products/dualtron-dolphin-electric-scooter
    ('dualtron-dolphin', 'Dualtron', 'Dolphin', 729, 'Black',
     450, 1000, 32, NULL, 47, 36, 15, 20.9, 100, 8.5, 'IPX5',
     'Động cơ đặt ở bánh sau, lốp trước không săm và lốp sau đặc.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/MMDUALTRONDOLPHIN36V15A_TROTTINETTEELECTRIQUEDUALTRONDOLPHIN36V15A.jpg?v=1751479037&width=800'),
    -- https://vepace.com/products/new-dualtron-forever-limited-electric-scooter-2025
    ('dualtron-forever-limited', 'Dualtron', 'Forever Limited', 1599, 'Black',
     1800, NULL, 25, 65, 80, 60, 30, 27, 120, 10, 'IPX4',
     'Phiên bản pin 30 Ah có phanh đĩa thủy lực NUTT 160 mm và màn hình EY4.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/forever_ltd_00.jpg?v=1792263790&width=800'),
    -- https://vepace.com/products/dualtron-victor-luxury-plus-electric-scooter
    ('dualtron-victor-luxury-plus', 'Dualtron', 'Victor Luxury Plus', 2490, 'Black',
     4000, 4400, 25, 85, 100, 60, 35, 37.4, 120, 10, 'IPX5',
     'Bản pin Samsung 35 Ah với hai động cơ và lốp không săm 10 inch.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/Trottinette_Electrique_Dualtron_victor_Luxury_pas_cher_1024x_0430a948-1e55-4cba-b572-5d3ed9045f3b.jpg?v=1751341405&width=800'),
    -- https://vepace.com/products/dualtron-victor-electric-scooter
    ('dualtron-victor', 'Dualtron', 'Victor', 1799, 'Black',
     2400, 4000, 25, 80, 100, 60, 30, 33.5, 120, 10, 'IPX5',
     'Màn hình EY4 hỗ trợ kết nối ứng dụng, xe dùng phanh đĩa thủy lực.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/TROTTINETTEELECTRIQUEDUALTRONVICTOR60V24AHEY4NUTT2025.jpg?v=1751294232&width=800'),
    -- https://vepace.com/products/dualtron-ultra-one-electric-scooter
    ('dualtron-ultra-one', 'Dualtron', 'Ultra One', 1799, 'Black',
     4000, NULL, 25, 90, 100, 72, 31.5, 46, 120, 11, 'IPX4',
     'Hai động cơ 2.000 W kết hợp với lốp địa hình 11 inch.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/dualtron-ultra-01.jpg?v=1794347989&width=800'),
    -- https://vepace.com/products/dualtron-togo-max-electric-scooter-new-model
    ('dualtron-togo-max', 'Dualtron', 'Togo Max', 949, 'Black',
     900, 1200, 25, 52, 60, 60, 15.9, 25, 100, 10, 'IPX5',
     'Giảm xóc lò xo ở cả hai bánh, phanh đĩa và màn hình EY4.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/dualtron-togomax-00.jpg?v=1792255232&width=800'),
    -- https://vepace.com/products/dualtron-togo-pro-electric-scooter-new-model
    ('dualtron-togo-pro', 'Dualtron', 'Togo Pro', 699, 'Black',
     760, 920, 25, 40, 50, 48, 13.5, 24.3, 100, 9, 'IPX5',
     'Bản bánh 9 inch sử dụng pin 48 V và động cơ 760 W.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/dualtron-togopro-00.jpg?v=1792255173&width=800'),
    -- https://vepace.com/products/dualtron-togo-plus-electric-scooter
    ('dualtron-togo-plus', 'Dualtron', 'Togo Plus', 799, 'Black',
     800, NULL, 25, 40, 50, 48, 15, 24.5, 100, 9, 'IPX5',
     'Phiên bản pin 15 Ah có tầm hoạt động công bố cao hơn bản 12 Ah.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/dualtron-togo-00.jpg?v=1792255172&width=800'),
    -- https://vepace.com/products/dualtron-achilleus-electric-scooter
    ('dualtron-achilleus-2026', 'Dualtron', 'Achilleus 2026', 2499, 'Black',
     2800, NULL, 25, 80, 120, 60, 37.1, 41.7, 120, 11, 'IPX5',
     'Hai động cơ 1.400 W, bánh không săm 11 inch và pin 37,1 Ah.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/dualtron-ach-black-01.jpg?v=1794347976&width=800'),
    -- https://vepace.com/products/dualtron-forever-electric-scooter
    ('dualtron-forever', 'Dualtron', 'Forever', 1149, 'Black',
     1800, NULL, 25, 65, 80, 60, 27, 25, 120, 10, 'IPX4',
     'Bản 27 Ah sử dụng phanh đĩa thủy lực 160 mm và màn hình EY3.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/MMDUALTRONFOREVER60V18A_TROTTINETTE_ELECTRIQUE_DUALTRON_FOREVER_60V_18_2A_EY3.jpg?v=1762033777&width=800'),
    -- https://vepace.com/products/dualtron-pop-electric-scooter
    ('dualtron-pop', 'Dualtron', 'Pop', 1499, 'Black',
     1800, NULL, 25, 65, 80, 52, 25, 32.5, 120, 9, 'IPX5',
     'Cấu hình hai động cơ, pin 25 Ah, phanh tang trống và màn hình EY2.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/TROTTINETTE_ELECTRIQUE_DUALTRON_POP_52V_20Ah_MONO_MOTEUR_2_76.jpg?v=1751463952&width=800'),
    -- https://vepace.com/products/dualtron-victor-electric-scooter-copy
    ('dualtron-victor-luxury', 'Dualtron', 'Victor Luxury', 2279, 'Black',
     4000, NULL, 25, 80, 100, 60, 30, 33.5, 120, 10, 'IPX5',
     'Xe hai động cơ dùng lốp không săm chống thủng 10 inch.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/TROTTINETTEELECTRIQUEDUALTRONVICTORLUXURY60V30AHEY42025_5.jpg?v=1751307466&width=800'),
    -- https://vepace.com/products/kuickwheel-s1-c-pro-electric-scooter
    ('kuickwheel-s1-c-pro', 'KuickWheel', 'S1-C Pro', 629, 'Black',
     500, NULL, 25, 35, 50, 36, 13, 22, 120, 10, 'IPX7',
     'Phanh tang trống phía trước kết hợp phanh động cơ phía sau.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/KUICKWHEELS1CPRO_TROTTINETTEKUICKWHEELS1-CPRO36V13Ah.jpg?v=1757572615&width=800'),
    -- https://vepace.com/products/kuickwheel-s9-electric-scooter
    ('kuickwheel-s9', 'KuickWheel', 'S9', 799, 'Black',
     500, NULL, 25, NULL, 65, 36, 15.6, 23, 120, 10, 'IPX5',
     'Xe bánh 10 inch, sử dụng pin 15,6 Ah. Tầm hoạt động đo ở chế độ Eco.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/KUICKWHEELS9_TROTTINETTEKUICKWHEELS936V15_6Ah.jpg?v=1751797177&width=800'),
    -- https://vepace.com/products/kuickwheel-m16-pro-electric-scooter
    ('kuickwheel-m16-pro', 'KuickWheel', 'M16 Pro', 499, 'Black',
     350, 500, 25, NULL, 40, 36, 10.4, 18, 120, 10, 'IPX5',
     'Mẫu xe 18 kg sử dụng phanh đĩa và lốp có săm 10 inch.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/KUICKWHEELM16PRO_TROTTINETTEKUICKWHEELM16PRO36V10_4Ah.jpg?v=1751723861&width=800'),
    -- https://vepace.com/products/kukirin-t3-electric-scooter-new-model
    ('kukirin-t3', 'KuKirin', 'T3', 499, 'Black',
     800, 1200, 45, NULL, 58, 48, 15.6, 25, 120, 10, 'IP54',
     'Ba chế độ tốc độ, màn hình LED và lốp địa hình không săm.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/Kukirin_T3_upscaled-sq1200.jpg?v=1794893224&width=800'),
    -- https://vepace.com/products/kukirin-m4-max-electric-scooter-new-model-2025
    ('kukirin-m4-max', 'KuKirin', 'M4 Max', 519, 'Black',
     800, NULL, 45, NULL, 64, 48, 18.2, 24, 120, 10, 'IP54',
     'Màn hình LCD, phanh đĩa kết hợp phanh điện và lốp địa hình.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/79439bd44e3b73e0f20934d9c0ccc17d_1024x1024_2x_c4b1bc83-f4e5-476d-a2b6--sq1200.jpg?v=1794892682&width=800'),
    -- https://vepace.com/products/kukirin-g3-electric-scooter-2025
    ('kukirin-g3-adventurers', 'KuKirin', 'G3 Adventurers', 575, 'Orange',
     1200, NULL, 50, NULL, 60, 52, 18, 25, 120, 10.5, 'IPX4',
     'Động cơ 1.200 W kết hợp với lốp hơi địa hình 10,5 inch.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/kukirin-g3-electric-scooter-1200w-motor-52v-18ah-battery-0ce636-1717492551959._p1__4_1024x1024_2x_737ab84b-3223-4091-839d-b7a2cdb21b01.jpg?v=1750857655&width=800'),
    -- https://vepace.com/products/kukirin-g2-max-electric-scooter
    ('kukirin-g2-max', 'KuKirin', 'G2 Max', 789, 'Black',
     1000, NULL, 55, NULL, 80, 48, 20, 31, 120, 10, 'IP54',
     'Xe pin 20 Ah có ba chế độ tốc độ và phanh đĩa kết hợp phanh điện.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/KUKIRIN-G2-MAX-Electric-Scooter-10-2-75---Off-road-Pneumatic-Tires-517363-0_1024x1024_2x_875eb735-badc-4ac4-81d4-437dedc8e680.jpg?v=1750833662&width=800'),
    -- https://vepace.com/products/kukirin-g3-pro-electric-scooter
    ('kukirin-g3-pro', 'KuKirin', 'G3 Pro', 1298, 'Black',
     2400, NULL, 65, NULL, 80, 52, 23.4, 44, 120, 10, 'IP54',
     'Hai động cơ 1.200 W và hệ thống giảm xóc trước sau.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/kukirin_g3_pro_2.png?v=1777446291&width=800'),
    -- https://vepace.com/products/kukirin-c1-pro-new-model-2025
    ('kukirin-c1-pro', 'KuKirin', 'C1 Pro', 559, 'Black',
     500, NULL, 25, 45, 100, 48, 26, 33.7, 120, 14, 'IP54',
     'Bánh hơi 14 inch với pin 26 Ah. Tầm hoạt động đo ở chế độ Eco.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/kukirin_c1_pro_2025-5-sq1200.jpg?v=1794892865&width=800'),
    -- https://vepace.com/products/kukirin-g4-ultra-electric-scooter
    ('kukirin-g4-ultra', 'KuKirin', 'G4 Ultra', 1109, 'Gray',
     2000, NULL, 70, NULL, 80, 60, 20, 37.6, 120, 11, 'IPX4',
     'Cặp động cơ 1.000 W và lốp địa hình không săm 11 inch.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/Kukirin_g4_main_image_transformed.png?v=1789809936&width=800'),
    -- https://vepace.com/products/kukirin-s1-max-electric-scooter
    ('kukirin-s1-max', 'KuKirin', 'S1 Max', 259, 'Black',
     350, NULL, 25, NULL, 39, 36, 10.4, 16, 100, 8, 'IP54',
     'Xe nặng 16 kg, trang bị lốp đặc cấu trúc tổ ong và ba mức tốc độ.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/KuKirin-S1-Max-Foldable-Electric-Scooter-350W-36V-10-4Ah-527625-0._p1_1024x1024_2x_8291b379-a43e-4326-8604-e4456fd73d06.jpg?v=1751045082&width=800'),
    -- https://vepace.com/products/kukirin-g4-max-electric-scooter
    ('kukirin-g4-max', 'KuKirin', 'G4 Max', 1599, 'Black',
     3200, NULL, 86, NULL, 95, 60, 35.2, 64, 150, 12, 'IP54',
     'Hai động cơ 1.600 W, bánh địa hình 12 inch và phanh đĩa thủy lực.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/KuKirin-G4-Max-Off-Road-Electric-Scooter-523547-0_1024x1024_2x_0255359e-8854-4d31-8d55-4fb47094f1f1.jpg?v=1773129122&width=800'),
    -- https://vepace.com/products/kukirin-c1-max-electric-scooter
    ('kukirin-c1-max', 'KuKirin', 'C1 Max', 739, 'Orange',
     800, NULL, 45, NULL, 87, 48, 20.8, 34.5, 140, 14, 'IP54',
     'Bánh không săm 14 inch, ba chế độ Eco, Sport và Race.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/kukirin-c1-max-electric-scooter-06-side-view-seat-rear-bag.jpg?v=1794825717&width=800'),
    -- https://vepace.com/products/kukirin-t4-electric-scooter
    ('kukirin-t4', 'KuKirin', 'T4', 1009, 'Black',
     1500, NULL, 65, NULL, 80, 52, 22.5, 31, 120, 11, 'IPX4',
     'Động cơ không chổi than với cảm biến Hall và bộ pin 1.170 Wh.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/Kukirin_T4_Electric_Scooter_01.jpg?v=1793702457&width=800'),
    -- https://vepace.com/products/nanrobot-h1-electric-scooter
    ('nanrobot-h1', 'NANROBOT', 'H1', 359, 'Black',
     350, 630, 32, NULL, 21, 36, 5.2, 12.5, 120, 8.5, 'IP55',
     'Mẫu xe 12,5 kg dùng lốp đặc 8,5 inch, phù hợp cho hành trình ngắn.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/g_h1-47c54164.jpg?v=1792794142&width=800'),
    -- https://vepace.com/products/nanrobot-t1-electric-scooter
    ('nanrobot-t1', 'NANROBOT', 'T1', 666, 'Black',
     800, 1000, 40, NULL, 40, 48, 10.4, 23.3, 150, 10, 'IP54',
     'Bánh địa hình có săm 10 inch và động cơ công suất đỉnh 1.000 W.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/g_t1-76b059cd.jpg?v=1792794079&width=800'),
    -- https://vepace.com/products/nanrobot-d4-max-electric-scooter
    ('nanrobot-d4-plus-max', 'NANROBOT', 'D4+ Max', 1399, 'Blue',
     2400, NULL, 68, NULL, 65, 52, 23, 32, 120, 10, 'IP54',
     'Hai phanh đĩa thủy lực NUTT kết hợp phanh điện và giảm xóc lò xo.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/g_d4-f02f7d0a.jpg?v=1792793833&width=800'),
    -- https://vepace.com/products/nanrobot-d6-max-electric-scooter
    -- https://www.nanrobot.com/collections/all-scooters/products/nanrobot-d6-max
    ('nanrobot-d6-plus-max', 'NANROBOT', 'D6+ Max', 2090, 'Green',
     3000, NULL, 72, NULL, 120, 60, 30, 40, 150, 10, 'IP54',
     'Hai động cơ không chổi than 1.500 W, lốp không săm bản rộng và pin 60 V.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/g_d6-fa94313e.jpg?v=1792793770&width=800'),
    -- https://vepace.com/products/nanrobot-n6-72v-electric-scooter
    ('nanrobot-n6-72v', 'NANROBOT', 'N6 72V', 2798, 'Black',
     3000, NULL, 25, 80, 130, 72, 30, 42, 150, 10, 'IP54',
     'Giảm xóc thủy lực KKE có thể điều chỉnh và phanh đĩa NUTT.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/g_n6eu-64f4a4eb_4066dcdc-fec7-4131-a8fd-e177e4eaf0d4.jpg?v=1792793714&width=800'),
    -- https://vepace.com/products/nanrobot-ls7-plus-72v-electric-scooter
    ('nanrobot-ls7-plus-72v', 'NANROBOT', 'LS7+ 72V', 3366, 'Red',
     6000, NULL, 25, 120, 130, 72, 35, 53, 150, 11, 'IP54',
     'Bản lốp địa hình với phanh thủy lực bốn piston và pin Samsung 35 Ah.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/g_ls7-b7b8367d.jpg?v=1792793710&width=800'),
    -- https://vepace.com/products/rovoron-r7-electric-scooter
    ('rovoron-r7-pro-v2', 'Rovoron', 'R7 Pro V2', 1699, 'Black',
     1800, 3300, 64, NULL, 90, 60, 42.4, 47.6, 100, 11, 'IPX5',
     'Bộ pin Samsung 42,4 Ah đi cùng cặp phanh đĩa thủy lực NUTT 160 mm.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/rovoron_r7_pro_electric_scooter_black.png?v=1777660132&width=800'),
    -- https://vepace.com/products/rovoron-r5-electric-scooter
    ('rovoron-r5', 'Rovoron', 'R5', 899, 'Black',
     1800, NULL, 25, 70, 75, 60, 20.8, 40.8, 120, 10, 'IPX5',
     'Bản pin 20,8 Ah có phanh đĩa cơ, màn hình EY3 và lốp không săm.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/Rovoron_R5_Electric_Scooter.jpg?v=1790113462&width=800'),
    -- https://vepace.com/products/teverun-fighter-mini-pro-electric-scooter
    ('teverun-fighter-mini-pro-2026', 'Teverun', 'Fighter Mini Pro 2026', 2149, 'Black',
     2000, NULL, 25, 70, 100, 60, 31.8, 35.5, 120, 10, 'IPX6',
     'Động cơ Bosch ở hai bánh, màn hình TFT và khóa NFC.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/TEVERUNMINIECOBOSCH2026_TROTTINETTE_ELECTRIQUE_TEVERUN_FIGHTER_MINI_ECO_CARBONE_52V_20_8AH_2026.jpg?v=1775998606&width=800'),
    -- https://vepace.com/products/teverun-fighter-mini-q-electric-scooter
    ('teverun-fighter-mini-q', 'Teverun', 'Fighter Mini Q', 799, 'Black',
     1000, NULL, 25, 50, 40, 52, 13, 25, 120, 8.5, 'IPX5',
     'Bản lốp đường phố 8,5 inch với hai động cơ 500 W.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/TEVERUNFIGHTERQ_TROTTINETTEELECTRIQUETEVERUNFIGHTERMINIQ52V13AH_Route.jpg?v=1751563437&width=800'),
    -- https://vepace.com/products/teverun-fighter-mini-electric-scooter
    ('teverun-fighter-mini-2026', 'Teverun', 'Fighter Mini 2026', 1749, 'Black',
     2000, NULL, 25, 60, 100, 52, 30, 34.4, 120, 10, 'IPX5',
     'Phiên bản pin 30 Ah có phanh đĩa thủy lực và mở khóa bằng NFC.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/teverun_fighter_mini_mini_eco_mini_pro_electric_scooter.jpg?v=1778046171&width=800'),
    -- https://vepace.com/products/teverun-blade-space-electric-scooter
    ('teverun-space', 'Teverun', 'Space', 1199, 'Black',
     1600, NULL, 25, 55, 60, 52, 18, 30, 120, 10, 'IPX5',
     'Bản hai động cơ 800 W với lốp không săm chống thủng.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/TEVERUNSPACE52V18A-TROTTINETTE-ELECTRIQUE-TEVERUN-SPACE-52V-18AH-_1.png?v=1753951157&width=800'),
    -- https://vepace.com/products/teverun-blade-mini-ultra-electric-scooter
    ('teverun-blade-mini-ultra-2026', 'Teverun', 'Blade Mini Ultra 2026', 1599, 'Black',
     2000, NULL, 25, 60, 100, 60, 27, 35, 120, 10, 'IPX5',
     'Hai động cơ 1.000 W, pin 60 V và lốp có săm bản rộng 3 inch.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/TEVERUNBLADEMINIULTRA_TROTTINETTEELECTRIQUETEVERUNBLADEMINIULTRA60V27A.jpg?v=1751687134&width=800'),
    -- https://vepace.com/products/teverun-tetra-4-motors-electric-scooter
    ('teverun-tetra', 'Teverun', 'Tetra', 4899, 'Green',
     6000, NULL, 25, 55, 200, 60, 60, 82.6, 150, 13, 'IPX6',
     'Bốn động cơ 1.500 W, phanh đĩa thủy lực bốn piston và bộ pin SK 60 Ah.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/TEVERUNTETRA_TROTTINETTE_ELECTRIQUE_TEVERUN_TETRA_4_MOTEURS.jpg?v=1751655107&width=800'),
    -- https://vepace.com/products/teverun-fighter-7260r-v4-2025
    ('teverun-fighter-eleven-supreme-7260r-v6', 'Teverun', 'Fighter Eleven Supreme 7260R V6', 4199, 'Black',
     5000, NULL, 25, 110, 200, 72, 60, 63, 150, 13, 'IPX5',
     'Cặp động cơ 2.500 W, bánh CST không săm và pin SK 72 V.',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/TROTTINETTEELECTRIQUETEVERUNFIGHTER7260REDITION2025V4.jpg?v=1751641767&width=800');

-- The original catalog already covers the other five brands.
INSERT INTO categories (name, code, description)
SELECT 'NANROBOT', 'nanrobot', 'Xe scooter điện NANROBOT'
WHERE NOT EXISTS (SELECT FROM categories WHERE code = 'nanrobot');

INSERT INTO category_type (name, code, description, category_id)
SELECT 'NANROBOT Electric Scooters', 'electric-nanrobot', 'Xe scooter điện NANROBOT', id
FROM categories WHERE code = 'nanrobot' AND deleted_at IS NULL
AND NOT EXISTS (SELECT FROM category_type WHERE code = 'electric-nanrobot');

INSERT INTO collections (slug, title, description, category_id, display_order)
SELECT 'nanrobot', 'NANROBOT Electric Scooters', 'Xe scooter điện NANROBOT', id, 15
FROM categories WHERE code = 'nanrobot' AND deleted_at IS NULL
ON CONFLICT (slug) DO NOTHING;

-- Resolve exactly one active category per brand. A missing or ambiguous match
-- fails the whole transaction instead of silently dropping a group of models.
ALTER TABLE scooter_catalog ADD COLUMN type_id uuid;
UPDATE scooter_catalog s SET type_id = (
    SELECT ct.id FROM category_type ct JOIN categories c ON c.id = ct.category_id
    WHERE c.code = lower(s.brand) AND ct.code = 'electric-' || c.code
      AND c.deleted_at IS NULL AND ct.deleted_at IS NULL
);
ALTER TABLE scooter_catalog ALTER COLUMN type_id SET NOT NULL;

-- Only create related records for products inserted by this run. A repeat
-- import preserves admin edits, variant stock and any existing product IDs.
WITH added AS (
    INSERT INTO products (name, slug, brand, short_description, description, price,
                          total_sold, featured, new_arrival, active, sku, category_type_id)
    SELECT brand || ' ' || model, slug, upper(brand), summary,
           summary || format(' Pin %s V / %s Ah. Quãng đường công bố tối đa %s km, tùy tải trọng và điều kiện vận hành.',
                             volts, replace(ah::text, '.', ','), range_km),
           eur * 30000, 0, false, true, true, 'DEMO-' || upper(slug), type_id
    FROM scooter_catalog
    ON CONFLICT (slug) DO NOTHING
    RETURNING id, slug, name
), specs AS (
    INSERT INTO scooter_specs (product_id, motor_power_w, peak_power_w, max_speed_kmh,
                               max_speed_unlocked_kmh, range_km, battery_voltage_v,
                               battery_capacity_ah, weight_kg, max_load_kg,
                               wheel_size_inch, water_resistance_rating)
    SELECT id, watts, peak_w, speed_kmh, unlocked_kmh, range_km, volts, ah, kg, load_kg, wheel_inches, ip
    FROM added JOIN scooter_catalog USING (slug)
), variants AS (
    INSERT INTO product_variants (product_id, variant_name, color, stock_quantity, additional_price)
    SELECT id, format('%s V / %s Ah', volts, replace(ah::text, '.', ',')), color, 5, 0
    FROM added JOIN scooter_catalog USING (slug)
)
INSERT INTO product_resources (product_id, name, url, is_primary, type)
SELECT id, name, photo, true, 'IMAGE'
FROM added JOIN scooter_catalog USING (slug);

-- Only replace unchanged V901 placeholders with photos from matching listings.
-- No verified match for KuickWheel Urban Pro; leave that record untouched.
UPDATE product_resources r SET url = img.photo, updated_at = now()
FROM (VALUES
    -- https://vepace.com/products/kukirin-g2-electric-scooter-2025
    ('00000004-0000-0000-0000-000000000001'::uuid, 'https://horizon.com/cdn/shop/files/kukirin-g2-electric-scooter-2026-main.jpg?v=1&width=800',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/Kukirin_G2_2026_electric_scooter_vepace.com_1_a1058502-5d87-448e-a973-77a0d4abe0af.png?v=1776447385&width=800'),
    -- https://vepace.com/products/kukirin-a1-electric-scooter-new-model-2025
    ('00000004-0000-0000-0000-000000000002'::uuid, 'https://horizon.com/cdn/shop/files/kukirin-a1-electric-scooter.jpg?v=1&width=800',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/Kqsqskirin_1024x1024_2x_80f62e3a-0aa0-4ae6-98d4-c52b3d44db80.jpg?v=1773075455&width=800'),
    -- https://vepace.com/products/kukirin-g2-pro-electric-scooter-2026
    ('00000004-0000-0000-0000-000000000003'::uuid, 'https://horizon.com/cdn/shop/files/kukirin-g2-pro.jpg?v=1&width=800',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/dfsdf_1080x_95131a3b-f70e-412e-8982-87968ecc9a7b.webp?v=1756046498&width=800'),
    -- https://vepace.com/products/kukirin-g2-master-electric-scooter-new-model-2025
    ('00000004-0000-0000-0000-000000000004'::uuid, 'https://horizon.com/cdn/shop/files/kukirin-g2-master.jpg?v=1&width=800',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/kukirin-g2-master-1000w-2-dual-motor-52v-20-8ah-electric-scooter-a28c4e-1749804330936_1024x1024_2x_398f8b96-e9a9-4db7-a38f-6f27bd6a3a37.jpg?v=1750912536&width=800'),
    -- https://vepace.com/products/kukirin-g4-electric-scooter
    ('00000004-0000-0000-0000-000000000005'::uuid, 'https://horizon.com/cdn/shop/files/kukirin-g4.jpg?v=1&width=800',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/Kukirin_G4_2026_electric_scooter_vepace.com.png?v=1775859901&width=800'),
    -- https://vepace.com/products/kukirin-g2-ultra-electric-scooter-2025
    ('00000004-0000-0000-0000-000000000006'::uuid, 'https://horizon.com/cdn/shop/files/kukirin-g2-ultra.jpg?v=1&width=800',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/KuKirin-G2-Ultra-Folding-Electric-Scooter-800W-2-48V-18Ah-10003617-2_1024x1024_2x_79853573-7c40-478b-aafa-ddf1c6ad8198.jpg?v=1759828430&width=800'),
    -- https://vepace.com/products/dualtron-thunder-3-electric-scooter
    ('00000004-0000-0000-0000-000000000007'::uuid, 'https://horizon.com/cdn/shop/files/dualtron-thunder-3.jpg?v=1&width=800',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/dualtron-thunder3-00.jpg?v=1792255233&width=800'),
    -- https://vepace.com/products/dualtron-togo-limited-electric-scooter
    ('00000004-0000-0000-0000-000000000008'::uuid, 'https://horizon.com/cdn/shop/files/dualtron-togo-limited.jpg?v=1&width=800',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/dualtron-togolim-00.jpg?v=1792255172&width=800'),
    -- https://vepace.com/products/dualtron-aminia-special-electric-scooter
    ('00000004-0000-0000-0000-000000000009'::uuid, 'https://horizon.com/cdn/shop/files/dualtron-aminia.jpg?v=1&width=800',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/dualtron-special-00.jpg?v=1792255172&width=800'),
    -- https://vepace.com/products/teverun-fighter-mini-q-pro-electric-scooter-new-model
    ('00000004-0000-0000-0000-000000000010'::uuid, 'https://horizon.com/cdn/shop/files/teverun-fighter-mini-q.jpg?v=1&width=800',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/TEVERUNFIGHTERQ_TROTTINETTEELECTRIQUETEVERUNFIGHTERMINIQ52V13AH_Route.jpg?v=1751563437&width=800'),
    -- https://vepace.com/products/teverun-fighter-eleven-plus-electric-scooter
    ('00000004-0000-0000-0000-000000000011'::uuid, 'https://horizon.com/cdn/shop/files/teverun-fighter-eleven-plus.jpg?v=1&width=800',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/TEVERUN_FIGHTER_ELEVEN_PLUS_60V_37_1_AH_2026-Picsart-AiImageEnhancer.jpg?v=1781676648&width=800'),
    -- https://vepace.com/products/teverun-fighter-mini-eco-electric-scooter
    ('00000004-0000-0000-0000-000000000012'::uuid, 'https://horizon.com/cdn/shop/files/teverun-fighter-mini-eco.jpg?v=1&width=800',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/teverun_fighter_mini_mini_eco_mini_pro_electric_scooter.jpg?v=1778046171&width=800'),
    -- https://vepace.com/products/rovoron-s7-electric-scooter
    ('00000004-0000-0000-0000-000000000013'::uuid, 'https://horizon.com/cdn/shop/files/rovoron-s7.jpg?v=1&width=800',
     'https://cdn.shopify.com/s/files/1/0959/8697/5069/files/ROVORONS784V37A_TROTTINETTEELECTRIQUEROVORONS7_84V37Ah.jpg?v=1777570455&width=800')
) AS img(id, original, photo)
WHERE r.id = img.id AND r.url = img.original AND r.is_primary AND r.deleted_at IS NULL;

COMMIT;
