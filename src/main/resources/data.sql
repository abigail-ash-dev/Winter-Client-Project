-- 1. Initiate
DELETE FROM blocks WHERE 1=1;
DELETE FROM block_labels WHERE 1=1;

ALTER TABLE block_labels AUTO_INCREMENT = 1;
ALTER TABLE blocks AUTO_INCREMENT = 1;
ALTER TABLE svgs AUTO_INCREMENT = 1;
ALTER TABLE main_texts AUTO_INCREMENT = 1;
ALTER TABLE infos AUTO_INCREMENT = 1;
ALTER TABLE links AUTO_INCREMENT = 1;
ALTER TABLE promos AUTO_INCREMENT = 1;

INSERT INTO block_labels (NS, NR, NL, name, level)
VALUES ('00', NULL, NULL, 'Main Street', 'MAIN'),
       ('01', NULL, NULL, 'Food & Drink', 'MAIN'),
       ('02', NULL, NULL, 'Cafes & Bakeries', 'MAIN'),
       ('03', NULL, NULL, 'Retail', 'MAIN'),
       ('04', NULL, NULL, 'Wellness', 'MAIN'),
       ('05', NULL, NULL, 'Nightlife', 'MAIN');

INSERT INTO block_labels (NS, NR, NL, name, level)
VALUES ('01', '01', NULL, 'Restaurant', 'SECONDARY'),
       ('01', '02', NULL, 'Bar', 'SECONDARY'),
       ('02', '01', NULL, 'Cafe', 'SECONDARY'),
       ('02', '02', NULL, 'Bakery', 'SECONDARY'),
       ('03', '01', NULL, 'Shop', 'SECONDARY'),
       ('04', '01', NULL, 'Spa', 'SECONDARY'),
       ('04', '02', NULL, 'Salon', 'SECONDARY'),
       ('04', '03', NULL, 'Barber', 'SECONDARY'),
       ('05', '01', NULL, 'Club', 'SECONDARY'),
       ('05', '02', NULL, 'Bar', 'SECONDARY'),

       ('01', '00', NULL, 'Food & Drink Street', 'SECONDARY'),
       ('02', '00', NULL, 'Cafes & Bakeries Street', 'SECONDARY'),
       ('03', '00', NULL, 'Retail Street', 'SECONDARY'),
       ('04', '00', NULL, 'Wellness Street', 'SECONDARY'),
       ('05', '00', NULL, 'Nightlife Street', 'SECONDARY');

-- 2. Data Setting [Link Blocks]
-- First Block: 00
INSERT INTO blocks (NS, NR, NL) VALUES ('00', NULL, NULL);
SET @block_id = LAST_INSERT_ID();

-- Food & Drink: 01
INSERT INTO blocks (NS, NR, NL) VALUES ('01', NULL, NULL);
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id,
        '<g id="house">
        <rect x="50" y="100" width="200" height="160" fill="#4CAF50"/>
        <polygon points="40,100 150,10 260,100" fill="#2E7D32"/>
        <rect x="65" y="130" width="40" height="45" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="3"/>
        <rect x="195" y="130" width="40" height="45" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="3"/>
        <rect x="120" y="180" width="60" height="80" fill="#5d4037"/>
        <circle cx="165" cy="220" r="4" fill="#FFEB3B"/>
        <circle cx="150" cy="60" r="22" fill="#43A047" opacity="0.8"/>

        <g>
        <path d="M 138 75 L 162 75 L 155 45 L 145 45 Z" fill="#FFFFFF"/>
        <line x1="150" y1="75" x2="150" y2="45" stroke="#43A047" stroke-width="2" stroke-dasharray="4,3"/>
        </g>
        </g>
        <g id="sign" transform="translate(235, 180)">
        <rect x="-5" y="0" width="10" height="80" fill="#8B5A2B" stroke="#5D4037" stroke-width="1"/>
        <path d="M -50 10 L 40 10 L 50 25 L 40 40 L -50 40 Z" fill="#CDB38B" stroke="#8B5A2B" stroke-width="2"/>
        <text x="0" y="30" font-family="serif" font-size="14" fill="#3E2723" text-anchor="middle" font-weight="bold">Food &amp Drink</text>
        </g>
       ');

-- Food & Drink > First Block: 0100
INSERT INTO blocks (NS, NR, NL) VALUES ('01', '00', NULL);
SET @block_id = LAST_INSERT_ID();

-- Food & Drink > Restaurant > First Block: 010100
INSERT INTO blocks (NS, NR, NL) VALUES ('01', '01', '00');
SET @block_id = LAST_INSERT_ID();

-- Food & Drink > Bar > First Block: 010200
INSERT INTO blocks (NS, NR, NL) VALUES ('01', '02', '00');
SET @block_id = LAST_INSERT_ID();

-- Cafes & Bakeries: 02
INSERT INTO blocks (NS, NR, NL) VALUES ('02', NULL, NULL);
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id,
        '<g id="house">
        <rect x="50" y="100" width="200" height="160" fill="#4CAF50"/>
        <polygon points="40,100 150,10 260,100" fill="#2E7D32"/>
        <rect x="65" y="130" width="40" height="45" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="3"/>
        <rect x="195" y="130" width="40" height="45" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="3"/>
        <rect x="120" y="180" width="60" height="80" fill="#5d4037"/>
        <circle cx="165" cy="220" r="4" fill="#FFEB3B"/>
        <circle cx="150" cy="60" r="22" fill="#43A047" opacity="0.8"/>

        <g>
        <path d="M 138 75 L 162 75 L 155 45 L 145 45 Z" fill="#FFFFFF"/>
        <line x1="150" y1="75" x2="150" y2="45" stroke="#43A047" stroke-width="2" stroke-dasharray="4,3"/>
        </g>
        </g>
        <g id="sign" transform="translate(235, 180)">
        <rect x="-5" y="0" width="10" height="80" fill="#8B5A2B" stroke="#5D4037" stroke-width="1"/>
        <path d="M -50 10 L 40 10 L 50 25 L 40 40 L -50 40 Z" fill="#CDB38B" stroke="#8B5A2B" stroke-width="2"/>
        <text x="0" y="29" font-family="serif" font-size="12.5" fill="#3E2723" text-anchor="middle" font-weight="bold">Cafes &amp Bakeries</text>
        </g>
       ');

-- Cafes & Bakeries > First Block: 0200
INSERT INTO blocks (NS, NR, NL) VALUES ('02', '00', NULL);
SET @block_id = LAST_INSERT_ID();

-- Cafes & Bakeries > Cafe > First Block: 020100
INSERT INTO blocks (NS, NR, NL) VALUES ('02', '01', '00');
SET @block_id = LAST_INSERT_ID();

-- Cafes & Bakeries > Bakery > First Block: 020200
INSERT INTO blocks (NS, NR, NL) VALUES ('02', '02', '00');
SET @block_id = LAST_INSERT_ID();

-- Retail: 03
INSERT INTO blocks (NS, NR, NL) VALUES ('03', NULL, NULL);
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id,
        '<g id="house">
        <rect x="50" y="100" width="200" height="160" fill="#4CAF50"/>
        <polygon points="40,100 150,10 260,100" fill="#2E7D32"/>
        <rect x="65" y="130" width="40" height="45" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="3"/>
        <rect x="195" y="130" width="40" height="45" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="3"/>
        <rect x="120" y="180" width="60" height="80" fill="#5d4037"/>
        <circle cx="165" cy="220" r="4" fill="#FFEB3B"/>
        <circle cx="150" cy="60" r="22" fill="#43A047" opacity="0.8"/>

        <g>
        <path d="M 138 75 L 162 75 L 155 45 L 145 45 Z" fill="#FFFFFF"/>
        <line x1="150" y1="75" x2="150" y2="45" stroke="#43A047" stroke-width="2" stroke-dasharray="4,3"/>
        </g>
        </g>
        <g id="sign" transform="translate(235, 180)">
        <rect x="-5" y="0" width="10" height="80" fill="#8B5A2B" stroke="#5D4037" stroke-width="1"/>
        <path d="M -50 10 L 40 10 L 50 25 L 40 40 L -50 40 Z" fill="#CDB38B" stroke="#8B5A2B" stroke-width="2"/>
        <text x="0" y="30" font-family="serif" font-size="18" fill="#3E2723" text-anchor="middle" font-weight="bold">Retail</text>
        </g>
       ');

-- Retail > First Block: 0300
INSERT INTO blocks (NS, NR, NL) VALUES ('03', '00', NULL);
SET @block_id = LAST_INSERT_ID();

-- Retail > Shop > First Block: 030100
INSERT INTO blocks (NS, NR, NL) VALUES ('03', '01', '00');
SET @block_id = LAST_INSERT_ID();

-- Wellness: 04
INSERT INTO blocks (NS, NR, NL) VALUES ('04', NULL, NULL);
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id,
        '<g id="house">
        <rect x="50" y="100" width="200" height="160" fill="#4CAF50"/>
        <polygon points="40,100 150,10 260,100" fill="#2E7D32"/>
        <rect x="65" y="130" width="40" height="45" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="3"/>
        <rect x="195" y="130" width="40" height="45" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="3"/>
        <rect x="120" y="180" width="60" height="80" fill="#5d4037"/>
        <circle cx="165" cy="220" r="4" fill="#FFEB3B"/>
        <circle cx="150" cy="60" r="22" fill="#43A047" opacity="0.8"/>

        <g>
        <path d="M 138 75 L 162 75 L 155 45 L 145 45 Z" fill="#FFFFFF"/>
        <line x1="150" y1="75" x2="150" y2="45" stroke="#43A047" stroke-width="2" stroke-dasharray="4,3"/>
        </g>
        </g>
        <g id="sign" transform="translate(235, 180)">
        <rect x="-5" y="0" width="10" height="80" fill="#8B5A2B" stroke="#5D4037" stroke-width="1"/>
        <path d="M -50 10 L 40 10 L 50 25 L 40 40 L -50 40 Z" fill="#CDB38B" stroke="#8B5A2B" stroke-width="2"/>
        <text x="0" y="30" font-family="serif" font-size="18" fill="#3E2723" text-anchor="middle" font-weight="bold">Wellness</text>
        </g>
       ');

-- Wellness > First Block: 0400
INSERT INTO blocks (NS, NR, NL) VALUES ('04', '00', NULL);
SET @block_id = LAST_INSERT_ID();

-- Wellness > Spa > First Block: 0401
INSERT INTO blocks (NS, NR, NL) VALUES ('04', '01', '00');
SET @block_id = LAST_INSERT_ID();

-- Wellness > Salon > First Block: 0402
INSERT INTO blocks (NS, NR, NL) VALUES ('04', '02', '00');
SET @block_id = LAST_INSERT_ID();

-- Wellness > Barber > First Block: 0403
INSERT INTO blocks (NS, NR, NL) VALUES ('04', '03', '00');
SET @block_id = LAST_INSERT_ID();

-- Nightlife: 05
INSERT INTO blocks (NS, NR, NL) VALUES ('05', NULL, NULL);
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id,
        '<g id="house">
        <rect x="50" y="100" width="200" height="160" fill="#4CAF50"/>
        <polygon points="40,100 150,10 260,100" fill="#2E7D32"/>
        <rect x="65" y="130" width="40" height="45" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="3"/>
        <rect x="195" y="130" width="40" height="45" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="3"/>
        <rect x="120" y="180" width="60" height="80" fill="#5d4037"/>
        <circle cx="165" cy="220" r="4" fill="#FFEB3B"/>
        <circle cx="150" cy="60" r="22" fill="#43A047" opacity="0.8"/>

        <g>
        <path d="M 138 75 L 162 75 L 155 45 L 145 45 Z" fill="#FFFFFF"/>
        <line x1="150" y1="75" x2="150" y2="45" stroke="#43A047" stroke-width="2" stroke-dasharray="4,3"/>
        </g>
        </g>
        <g id="sign" transform="translate(235, 180)">
        <rect x="-5" y="0" width="10" height="80" fill="#8B5A2B" stroke="#5D4037" stroke-width="1"/>
        <path d="M -50 10 L 40 10 L 50 25 L 40 40 L -50 40 Z" fill="#CDB38B" stroke="#8B5A2B" stroke-width="2"/>
        <text x="0" y="30" font-family="serif" font-size="18" fill="#3E2723" text-anchor="middle" font-weight="bold">Nightlife</text>
        </g>
       ');

-- Nightlife > First Block: 0500
INSERT INTO blocks (NS, NR, NL) VALUES ('05', '00', NULL);
SET @block_id = LAST_INSERT_ID();

-- Nightlife > Club > First Block: 050100
INSERT INTO blocks (NS, NR, NL) VALUES ('05', '01', '00');
SET @block_id = LAST_INSERT_ID();

-- Nightlife > Bar > First Block: 050200
INSERT INTO blocks (NS, NR, NL) VALUES ('05', '02', '00');
SET @block_id = LAST_INSERT_ID();

-- 3. Data Setting [Category Blocks]
-- Food & Drink > Restaurant: 0101
INSERT INTO blocks (NS, NR, NL) VALUES ('01', '01', NULL);
SET @block_id = LAST_INSERT_ID();

-- Food & Drink > Bar: 0102
INSERT INTO blocks (NS, NR, NL) VALUES ('01', '02', NULL);
SET @block_id = LAST_INSERT_ID();

-- Cafes & Bakeries > Cafe: 0201
INSERT INTO blocks (NS, NR, NL) VALUES ('02', '01', NULL);
SET @block_id = LAST_INSERT_ID();

-- Cafes & Bakeries > Bakery: 0202
INSERT INTO blocks (NS, NR, NL) VALUES ('02', '02', NULL);
SET @block_id = LAST_INSERT_ID();

-- Retail > Shop: 0301
INSERT INTO blocks (NS, NR, NL) VALUES ('03', '01', NULL);
SET @block_id = LAST_INSERT_ID();

-- Wellness > Spa: 0401
INSERT INTO blocks (NS, NR, NL) VALUES ('04', '01', NULL);
SET @block_id = LAST_INSERT_ID();

-- Wellness > Salon: 0402
INSERT INTO blocks (NS, NR, NL) VALUES ('04', '02', NULL);
SET @block_id = LAST_INSERT_ID();

-- Wellness > Barber: 0403
INSERT INTO blocks (NS, NR, NL) VALUES ('04', '03', NULL);
SET @block_id = LAST_INSERT_ID();

-- Nightlife > Club: 0501
INSERT INTO blocks (NS, NR, NL) VALUES ('05', '01', NULL);
SET @block_id = LAST_INSERT_ID();

-- Nightlife > Bar: 0502
INSERT INTO blocks (NS, NR, NL) VALUES ('05', '02', NULL);
SET @block_id = LAST_INSERT_ID();

-- 4. Data Setting [Organisation Blocks]
-- Food & Drink > Restaurant: 010101
INSERT INTO blocks (NS, NR, NL) VALUES ('01', '01', '01');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'The Botanist', 'Garden-themed gastropub with hanging kebabs and botanical cocktails.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, '10 Church St, CF10 1BG', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@thebotanistcardiff'),
       (@block_id, 'Facebook', 'The Botanist');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"Flora Fridays": Free plant propagation cutting with every cocktail tree.', 'weekly'),
       (@block_id, '"Watering Can Wed": 2-for-1 on sharing cocktails.', 'daily');

-- Food & Drink > Restaurant: 010102
INSERT INTO blocks (NS, NR, NL) VALUES ('01', '01', '02');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'The Welsh House', 'Dedicated to Welsh produce, sustainable ingredients, and regional gins.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, '5A High St, CF10 1AW', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@thewelshhousecardiff'),
       (@block_id, 'Facebook', 'The Welsh House');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"Dragon''s Feast": 30% off if you sing the anthem at the door.', 'weekly'),
       (@block_id, '"Rarebit Rush": Free Rarebit bites with any pint 5-6 PM.', 'daily');

-- Food & Drink > Restaurant: 010103
INSERT INTO blocks (NS, NR, NL) VALUES ('01', '01', '03');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'Cardiff Townhouse', 'Multi-floor venue by Coppa Club designed for working, dining, and drinking.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, '18 The Hayes, CF10 1AH', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@coppaclub'),
       (@block_id, 'Facebook', 'Coppa Club');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"Townhouse Takeover": Kids eat free Sundays with adult roast.', 'weekly'),
       (@block_id, '"Remote Work": Free coffee refills 11am-3pm with lunch.', 'daily');

-- Food & Drink > Restaurant: 010104
INSERT INTO blocks (NS, NR, NL) VALUES ('01', '01', '04');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'Pasture', 'Chic venue for fire-cooked steaks and craft cocktails.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, '8-10 High St, CF10 1AW', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@pasture_cardiff'),
       (@block_id, 'Facebook', 'Pasture Cardiff');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"Tomahawk Team": 50% off the biggest steak if one person finishes it.', 'weekly'),
       (@block_id, '"Butcher''s Block": Free bone marrow side with any steak before 6 PM.', 'daily');

-- Food & Drink > Restaurant: 010105
INSERT INTO blocks (NS, NR, NL) VALUES ('01', '01', '05');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'Casanova', 'Authentic, understated Italian dining using imported regional produce.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, '13 Quay St, CF10 1EA', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@casanovacardiff'),
       (@block_id, 'Facebook', 'Casanova');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"Pasta Passport": Try a dish from 4 different regions this month to win a hamper.', 'weekly'),
       (@block_id, '"Aperitivo Hour": Complimentary antipasti with any Negroni 5-6 PM.', 'daily');

-- Food & Drink > Bar: 010201
INSERT INTO blocks (NS, NR, NL) VALUES ('01', '02', '01');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'Nomad', 'Modern Pan-Asian small plates venue with Instagrammable decor.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, '28 High St, CF10 1PU', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@nomadcardiff'),
       (@block_id, 'Facebook', 'Nomad Cardiff');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"Nomad Passport": Collect 5 stamps for a private dining night.', 'weekly'),
       (@block_id, '"Tapas Tuesday": 3 small plates for £15 all day.', 'daily');

-- Cafes & Bakeries > Cafe: 020101
INSERT INTO blocks (NS, NR, NL) VALUES ('02', '01', '01');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'Corner Coffee', 'Independent shop focusing on precision coffee science and guest roasts.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, '13 High St, CF10 1AX', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@cornercoffeecardiff'),
       (@block_id, 'Facebook', 'Corner Coffee');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"Bean Loyalty": Double stamps on single-origin pour-overs.', 'weekly'),
       (@block_id, '"Matcha Mornings": £2.50 Matcha Lattes before 9 AM.', 'daily');

-- Cafes & Bakeries > Bakery: 020102
INSERT INTO blocks (NS, NR, NL) VALUES ('02', '01', '02');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'Hard Lines', 'Fun, colourful independent roastery serving strong coffee and merch.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, 'Cardiff Market, CF10 1AU', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@hardlinescoffee'),
       (@block_id, 'Facebook', 'Hard Lines');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"Mug Monday": Bring your own ugly mug, get coffee for £1.', 'weekly'),
       (@block_id, '"Filter Friday": Unlimited batch brew refills for £4.', 'daily');

-- Cafes & Bakeries > Bakery: 020201
INSERT INTO blocks (NS, NR, NL) VALUES ('02', '02', '01');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'Pettigrew Bakeries', 'Famous for authentic sourdough and flaky pastries at the arcade entrance.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, '37 Castle Arcade, CF10 1BW', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@pettigrewbakeries'),
       (@block_id, 'Facebook', 'Pettigrew');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"Sourdough Sunday": Buy a large loaf, get a mystery pastry for £1.', 'weekly'),
       (@block_id, '"Crumb Catchers": 50% off all pastries in the last hour.', 'daily');

-- Cafes & Bakeries > Bakery: 020202
INSERT INTO blocks (NS, NR, NL) VALUES ('02', '02', '02');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'Cardiff Bakestones', 'Legendary market stall cooking Welsh cakes on a griddle in front of you.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, 'Cardiff Market, CF10 1AU', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@cardiffbakestones'),
       (@block_id, 'Facebook', 'Cardiff Bakestones');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"The Big Flip": Guess the cake count on the griddle to win a dozen.', 'weekly'),
       (@block_id, '"Handshake": Free hot Welsh cake if you buy a box of 10.', 'daily');

-- Cafes & Bakeries > Bakery: 020203
INSERT INTO blocks (NS, NR, NL) VALUES ('02', '02', '03');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'Nata & Co', 'Portuguese bakery famous for fresh Pastel de Nata custard tarts.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, '3 Castle St, CF10 1BS', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@nataandco'),
       (@block_id, 'Facebook', 'Nata & Co');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"Lisbon Weekender": Buy 6 Natas, get a free Galão coffee.', 'weekly'),
       (@block_id, '"Tart o''clock": BOGO on custard tarts daily at 3 PM.', 'daily');

-- Retail > Shop: 030101
INSERT INTO blocks (NS, NR, NL) VALUES ('03', '01', '01');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'Bear Island', 'A maze of thousands of second-hand books inside the market.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, 'Cardiff Market, CF10 2AU', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@bearislandbooks'),
       (@block_id, 'Facebook', 'Bear Island');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"Blind Date Book": Mystery wrapped books for £3.', 'weekly'),
       (@block_id, '"Paperback Payback": Trade a used book for 10% off.', 'daily');

-- Retail > Shop: 030102
INSERT INTO blocks (NS, NR, NL) VALUES ('03', '01', '02');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'Flamingos Vintage', '80s/90s vintage store famous for its "Kilo Sale" and reworked denim.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, 'Capitol Centre, CF10 2HQ', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@flamingosvintage'),
       (@block_id, 'Facebook', 'Flamingos');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"Kilo Saturday": Fill a bag for £15/kg on selected rails.', 'weekly'),
       (@block_id, '"Denim Days": 20% off vintage Levi''s on Thursdays.', 'daily');

-- Retail > Shop: 030103
INSERT INTO blocks (NS, NR, NL) VALUES ('03', '01', '03');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'Mojo King', 'British subculture fashion specialist (Mod, Ska) on the market balcony.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, 'Cardiff Market, CF10 1AU', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@mojokingcardiff'),
       (@block_id, 'Facebook', 'Mojo King');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"Suit Up": Free silk pocket square with every suit purchase.', 'weekly'),
       (@block_id, '"Fred Perry Fri": 15% off all polo shirts.', 'daily');

-- Retail > Shop: 030104
INSERT INTO blocks (NS, NR, NL) VALUES ('03', '01', '04');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'Book Space', 'Independent bookstore hosting poetry nights and reading groups.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, '26A Crwys Rd, CF24 4NL', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@bookspacecardiff'),
       (@block_id, 'Facebook', 'Book Space');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"Storytime Sat": 20% off kids books if attending reading circle.', 'weekly'),
       (@block_id, '"Quiet Hour": Free bookmark with purchase 2-3 PM.', 'daily');

-- Retail > Shop: 030105
INSERT INTO blocks (NS, NR, NL) VALUES ('03', '01', '05');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'Spillers Records', 'The oldest record shop in the world (est. 1894), selling vinyl and CDs.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, '27 Morgan Arcade, CF10 1AF', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@spillersrecords'),
       (@block_id, 'Facebook', 'Spillers Records');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"Vinyl Vulture": Find the hidden ''golden ticket'' in a record sleeve to win a £50 voucher.', 'weekly'),
       (@block_id, '"B-Side Bonus": Free pin badge with any album purchase over £20.', 'daily');

-- Wellness > Spa: 040101
INSERT INTO blocks (NS, NR, NL) VALUES ('04', '01', '01');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'Lush Spa', 'Immersive spa treatments choreographed to music and scents.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, '59-61 Queen St, CF10 2AT', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@lushcardiff'),
       (@block_id, 'Facebook', 'Lush Cardiff');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"Bath Bomb Lab": Make-your-own workshop every Saturday.', 'weekly'),
       (@block_id, '"Fresh Face": Free 10-min mask trial with consultation.', 'daily');

-- Wellness > Spa: 040102
INSERT INTO blocks (NS, NR, NL) VALUES ('04', '01', '02');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'Laguna Spa', 'High-end health club with UV-filtered pool within Park Plaza Hotel.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, 'Greyfriars Rd, CF10 3AL', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@lagunahealth'),
       (@block_id, 'Facebook', 'Laguna Health');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"Dip & Dine": Spa access + 2-course lunch for £45 on Sundays.', 'weekly'),
       (@block_id, '"Twilight Tue": Late swim & sauna for £15 after 7 PM.', 'daily');

-- Wellness > Salon: 040201
INSERT INTO blocks (NS, NR, NL) VALUES ('04', '02', '01');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'Slunks', 'Alternative hair salon specializing in creative colors and shags.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, '13-15 Morgan Arcade, CF10 1AF', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@slunks'),
       (@block_id, 'Facebook', 'Slunks Salon');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"Neon Nights": 20% off vivid creative coloring on Friday nights.', 'weekly'),
       (@block_id, '"Fringe Benefits": Free bang trims for existing clients on Tue.', 'daily');

-- Wellness > Barber: 040301
INSERT INTO blocks (NS, NR, NL) VALUES ('04', '03', '01');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'KTF Self Care', '"Keep The Faith" - a community-led barber studio and tattoo parlour.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, '13 Duke St, CF10 1AY', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@ktfselfcarestudio'),
       (@block_id, 'Facebook', 'KTF Cardiff');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"Fade Friday": Free beard trim with every full haircut booking.', 'weekly'),
       (@block_id, '"Walk-in Wed": 10% discount for walk-ins before midday.', 'daily');

-- Nightlife > Club: 050101
INSERT INTO blocks (NS, NR, NL) VALUES ('05', '01', '01');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'Clwb Ifor Bach', 'Three-story venue hosting live bands and indie club nights.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, '11 Womanby St, CF10 1BR', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@clwbiforbach'),
       (@block_id, 'Facebook', 'Clwb Ifor Bach');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"Welsh Week": Free entry to bar with a Welsh band T-shirt.', 'weekly'),
       (@block_id, '"Student Sync": £2 entry with student ID on Thursdays.', 'daily');

-- Nightlife > Bar: 050201
INSERT INTO blocks (NS, NR, NL) VALUES ('05', '02', '01');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'The Live Lounge', 'High-energy bar with live cover bands playing all day and night.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, '9 The Friary, CF10 3FA', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@liveloungecardiff'),
       (@block_id, 'Facebook', 'The Live Lounge');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"Power Ballad Sun": Free shot if the whole bar sings your request.', 'weekly'),
       (@block_id, '"Midday Music": 2-for-1 pizzas 12 PM - 3 PM.', 'daily');

-- Nightlife > Bar: 050202
INSERT INTO blocks (NS, NR, NL) VALUES ('05', '02', '02');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'The Piano Works', 'Audience-requested live music venue with non-stop piano battles.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, 'Imperial Gate, CF10 1FA', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@pianoworkscardiff'),
       (@block_id, 'Facebook', 'The Piano Works');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"Maestro Menu": Dinner + guaranteed song request for £35.', 'weekly'),
       (@block_id, '"Tipsy Keys": Happy Hour cocktails 5-7 PM daily.', 'daily');

-- Nightlife > Bar: 050203
INSERT INTO blocks (NS, NR, NL) VALUES ('05', '02', '03');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'The Dead Canary', 'Hidden speakeasy serving award-winning eccentric cocktails.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, 'Barrack Ln, CF10 2FR', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@thedeadcanary'),
       (@block_id, 'Facebook', 'The Dead Canary');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"Birdcage Thursday": Find the secret feather hidden in the menu for a free drink.', 'weekly'),
       (@block_id, '"Early Bird": Classic cocktails £8 between 5 PM and 7 PM.', 'daily');

-- Nightlife > Bar: 050204
INSERT INTO blocks (NS, NR, NL) VALUES ('05', '02', '04');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'Lab 22', 'World-renowned bar focusing on molecular mixology and science.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, '22 Caroline St, CF10 1FG', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@lab22cardiff'),
       (@block_id, 'Facebook', 'Lab 22');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"Science Sunday": Free liquid nitrogen popcorn with every table booking.', 'weekly'),
       (@block_id, '"Test Tube Tue": Try a flight of 3 mini experimental cocktails for £15.', 'daily');

-- Nightlife > Bar: 050205
INSERT INTO blocks (NS, NR, NL) VALUES ('05', '02', '05');
SET @block_id = LAST_INSERT_ID();

INSERT INTO svgs (block_id, data)
VALUES (@block_id, 'temp');

INSERT INTO main_texts (block_id, title, text)
VALUES (@block_id, 'Pennyroyal', 'Dark, hip cocktail bar with a rock ''n'' roll soundtrack.');

INSERT INTO infos (block_id, text, info_category)
VALUES (@block_id, '22 High St, CF10 1PT', 'address');

INSERT INTO links (block_id, link_type, description)
VALUES (@block_id, 'Instagram', '@pennyroyalcardiff'),
       (@block_id, 'Facebook', 'Pennyroyal');

INSERT INTO promos (block_id, text, promo_type)
VALUES (@block_id, '"Penny Pinching": Trade an old copper penny for a house shot (One per person).', 'weekly'),
       (@block_id, '"Soundtrack Sat": Request a song from the vinyl collection, get 10% off your round.', 'daily');