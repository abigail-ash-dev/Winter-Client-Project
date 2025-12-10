-- 1. Initiate
DELETE
FROM panel_promos
WHERE 1 = 1;
DELETE
FROM panel_info
WHERE 1 = 1;
DELETE
FROM panel_link
WHERE 1 = 1;
DELETE
FROM panel_content
WHERE 1 = 1;
DELETE
FROM map_blocks
WHERE 1 = 1;
DELETE
FROM organisations
WHERE 1 = 1;
DELETE
FROM navigations
WHERE 1 = 1;
DELETE
FROM users
WHERE 1 = 1;
DELETE
FROM review_table
WHERE 1=1;

ALTER TABLE navigations AUTO_INCREMENT = 1;
ALTER TABLE organisations AUTO_INCREMENT = 1;
ALTER TABLE map_blocks AUTO_INCREMENT = 1;
ALTER TABLE panel_content AUTO_INCREMENT = 1;
ALTER TABLE panel_link AUTO_INCREMENT = 1;
ALTER TABLE panel_info AUTO_INCREMENT = 1;
ALTER TABLE panel_promos AUTO_INCREMENT = 1;
ALTER TABLE users AUTO_INCREMENT = 1;
ALTER TABLE review_table AUTO_INCREMENT = 1;

SET FOREIGN_KEY_CHECKS = 1;

-- 2. Create Navigations [Link Blocks]
-- Main Street
INSERT INTO navigations (navigation_id, name, description, svg_data)
VALUES (1, 'Main Street', 'Main community street', '<g id="house">
    <rect x="50" y="100" width="200" height="160" fill="#9575CD"/>
    <polygon points="40,100 150,10 260,100" fill="#673AB7"/>
    <rect x="65" y="130" width="40" height="45" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="3"/>
    <rect x="195" y="130" width="40" height="45" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="3"/>
    <rect x="120" y="180" width="60" height="80" fill="#5D4037"/>
    <circle cx="165" cy="220" r="4" fill="#F1C40F"/>

    <circle cx="150" cy="60" r="22" fill="#B39DDB" opacity="0.8"/>

    <g fill="#FFFFFF">
        <path d="M 150,74 C 150,74 141,64 141,55 A 9,9 0 1,1 159,55 C 159,64 150,74 150,74 Z"/>
        <circle cx="150" cy="55" r="4" fill="#673AB7"/>
    </g>
  </g>

  <g id="sign" transform="translate(235, 180)">
    <rect x="-5" y="0" width="10" height="80" fill="#8B5A2B" stroke="#5D4037" stroke-width="1"/>

    <rect x="-48" y="10" width="96" height="30" fill="#CDB38B" stroke="#8B5A2B" stroke-width="2" rx="3" ry="3"/>

    <text x="0" y="30" font-family="serif" font-size="16" fill="#3E2723" text-anchor="middle" font-weight="bold">Main Street</text>
  </g>'),
       (2, 'Food and Drink', 'Food and Drink Category', '<g id="house">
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
        </g>'),
       (3, 'Cafes & Bakeries', 'Cafes and Bakeries category', '<g id="house">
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
        </g>'),
       (4, 'Retail', 'Retail category', '<g id="house">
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
        </g>'),
       (5, 'Wellness', 'Wellness category', '<g id="house">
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
        </g>'),
       (6, 'Nightlife', 'Nightlife category', '<g id="house">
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
        </g>');

-- Secondary Streets
INSERT INTO navigations (navigation_id, name, description, svg_data)
VALUES (7, 'Restaurant', 'Under Food & Drink', '<g id="house">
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
        <text x="0" y="30" font-family="serif" font-size="18" fill="#3E2723" text-anchor="middle" font-weight="bold">Restaurant</text>
        </g>'),
       (8, 'Bar', 'Under Food & Drink', '<g id="house">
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
        <text x="0" y="30" font-family="serif" font-size="18" fill="#3E2723" text-anchor="middle" font-weight="bold">Bar</text>
        </g>'),
       (9, 'Cafe', 'Under Cafes & Bakeries', '<g id="house">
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
        <text x="0" y="30" font-family="serif" font-size="18" fill="#3E2723" text-anchor="middle" font-weight="bold">Cafe</text>
        </g>'),
       (10, 'Bakery', 'Under Cafes & Bakeries', '<g id="house">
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
        <text x="0" y="30" font-family="serif" font-size="18" fill="#3E2723" text-anchor="middle" font-weight="bold">Bakery</text>
        </g>'),
       (11, 'Shop', 'Under Retail', '<g id="house">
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
        <text x="0" y="30" font-family="serif" font-size="18" fill="#3E2723" text-anchor="middle" font-weight="bold">Shop</text>
        </g>'),
       (12, 'Spa', 'Under Retail', '<g id="house">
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
        <text x="0" y="30" font-family="serif" font-size="18" fill="#3E2723" text-anchor="middle" font-weight="bold">Spa</text>
        </g>'),
       (13, 'Salon', 'Under Wellness', '<g id="house">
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
        <text x="0" y="30" font-family="serif" font-size="18" fill="#3E2723" text-anchor="middle" font-weight="bold">Salon</text>
        </g>'),
       (14, 'Barber', 'Under Wellness', '<g id="house">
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
        <text x="0" y="30" font-family="serif" font-size="18" fill="#3E2723" text-anchor="middle" font-weight="bold">Barber</text>
        </g>'),
       (15, 'Club', 'Under Nightlife', '<g id="house">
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
        <text x="0" y="30" font-family="serif" font-size="18" fill="#3E2723" text-anchor="middle" font-weight="bold">Club</text>
        </g>'),
       (16, 'Bar', 'Under Nightlife', '<g id="house">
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
        <text x="0" y="30" font-family="serif" font-size="18" fill="#3E2723" text-anchor="middle" font-weight="bold">Bar</text>
        </g>');

-- 3. Main Street Blocks
-- Label Block: Main
INSERT INTO map_blocks (block_type, current_navigation_id, NS, NR, NL, position)
VALUES ('Label', 1, '00', NULL, NULL, '00');

-- Navigation Blocks on Main Street
INSERT INTO map_blocks (block_type, current_navigation_id, target_navigation_id, NS, NR, NL, position)
VALUES ('Navigation', 1, 2, '01', NULL, NULL, '01'), -- Food & Drink
       ('Navigation', 1, 3, '02', NULL, NULL, '02'), -- Cafes & Bakeries
       ('Navigation', 1, 4, '03', NULL, NULL, '03'), -- Retail
       ('Navigation', 1, 5, '04', NULL, NULL, '04'), -- Wellness
       ('Navigation', 1, 6, '05', NULL, NULL, '05'); -- Nightlife

-- 4. Food & Drink Street (navigation_id=2)
INSERT INTO map_blocks (block_type, current_navigation_id, NS, NR, NL, position)
VALUES ('Label', 2, '01', '00', NULL, '0100');

INSERT INTO map_blocks (block_type, current_navigation_id, target_navigation_id, NS, NR, NL, position)
VALUES ('Navigation', 2, 7, '01', '01', NULL, '0101'), -- Restaurant
       ('Navigation', 2, 8, '01', '02', NULL, '0102'); -- Bar

-- 5. Cafes & Bakeries Street (navigation_id=3)
INSERT INTO map_blocks (block_type, current_navigation_id, NS, NR, NL, position)
VALUES ('Label', 3, '02', '00', NULL, '0200');

INSERT INTO map_blocks (block_type, current_navigation_id, target_navigation_id, NS, NR, NL, position)
VALUES ('Navigation', 3, 9, '02', '01', NULL, '0201'), -- Cafe
       ('Navigation', 3, 10, '02', '02', NULL, '0202'); -- Bakery

-- 6. Retail Street (navigation_id=4)
INSERT INTO map_blocks (block_type, current_navigation_id, NS, NR, NL, position)
VALUES ('Label', 4, '03', '00', NULL, '0300');

INSERT INTO map_blocks (block_type, current_navigation_id, target_navigation_id, NS, NR, NL, position)
VALUES ('Navigation', 4, 11, '03', '01', NULL, '0301'); -- Shop

-- 7. Wellness Street (navigation_id=5)
INSERT INTO map_blocks (block_type, current_navigation_id, NS, NR, NL, position)
VALUES ('Label', 5, '04', '00', NULL, '0400');

INSERT INTO map_blocks (block_type, current_navigation_id, target_navigation_id, NS, NR, NL, position)
VALUES ('Navigation', 5, 12, '04', '01', NULL, '0401'), -- Spa
       ('Navigation', 5, 13, '04', '02', NULL, '0402'), -- Salon
       ('Navigation', 5, 14, '04', '03', NULL, '0403'); -- Barber

-- 8. Nightlife Street (navigation_id=6)
INSERT INTO map_blocks (block_type, current_navigation_id, NS, NR, NL, position)
VALUES ('Label', 6, '05', '00', NULL, '0500');

INSERT INTO map_blocks (block_type, current_navigation_id, target_navigation_id, NS, NR, NL, position)
VALUES ('Navigation', 6, 15, '05', '01', NULL, '0501'), -- Club
       ('Navigation', 6, 16, '05', '02', NULL, '0502'); -- Bar

-- 9. Restaurant Street (navigation_id=7) - TERTIARY
INSERT INTO map_blocks (block_type, current_navigation_id, NS, NR, NL, position)
VALUES ('Label', 7, '01', '01', '00', '010100');

-- The Botanist
INSERT INTO organisations (business_id, name, description)
VALUES ('010101-the-botanist', 'The Botanist', 'Garden-themed gastropub with hanging kebabs and botanical cocktails.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 7, @org_id, '01', '01', '01', '010101');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'The Botanist', 'Garden-themed gastropub with hanging kebabs and botanical cocktails.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, '10 Church St, CF10 1BG', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@thebotanistcardiff'),
       (@org_id, 'Facebook', 'The Botanist');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Flora Fridays": Free plant propagation cutting with every cocktail tree.', 'weekly'),
       (@org_id, '"Watering Can Wed": 2-for-1 on sharing cocktails.', 'daily');

-- The Welsh House
INSERT INTO organisations (business_id, name, description)
VALUES ('010102-the-welsh-house', 'The Welsh House', 'Dedicated to Welsh produce, sustainable ingredients, and regional gins.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 7, @org_id, '01', '01', '02', '010102');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'The Welsh House', 'Dedicated to Welsh produce, sustainable ingredients, and regional gins.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, '5A High St, CF10 1AW', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@thewelshhousecardiff'),
       (@org_id, 'Facebook', 'The Welsh House');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Dragon''s Feast": 30% off if you sing the anthem at the door.', 'weekly'),
       (@org_id, '"Rarebit Rush": Free Rarebit bites with any pint 5-6 PM.', 'daily');

-- Cardiff Townhouse
INSERT INTO organisations (business_id, name, description)
VALUES ('010103-cardiff-townhouse', 'Cardiff Townhouse', 'Multi-floor venue by Coppa Club designed for working, dining, and drinking.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 7, @org_id, '01', '01', '03', '010103');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'Cardiff Townhouse', 'Multi-floor venue by Coppa Club designed for working, dining, and drinking.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, '18 The Hayes, CF10 1AH', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@coppaclub'),
       (@org_id, 'Facebook', 'Coppa Club');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Townhouse Takeover": Kids eat free Sundays with adult roast.', 'weekly'),
       (@org_id, '"Remote Work": Free coffee refills 11am-3pm with lunch.', 'daily');

-- Pasture
INSERT INTO organisations (business_id, name, description)
VALUES ('010104-pasture', 'Pasture', 'Chic venue for fire-cooked steaks and craft cocktails.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 7, @org_id, '01', '01', '04', '010104');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'Pasture', 'Chic venue for fire-cooked steaks and craft cocktails.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, '8-10 High St, CF10 1AW', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@pasture_cardiff'),
       (@org_id, 'Facebook', 'Pasture Cardiff');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Tomahawk Team": 50% off the biggest steak if one person finishes it.', 'weekly'),
       (@org_id, '"Butcher''s Block": Free bone marrow side with any steak before 6 PM.', 'daily');

-- Casanova
INSERT INTO organisations (business_id, name, description)
VALUES ('010105-casanova', 'Casanova', 'Authentic, understated Italian dining using imported regional produce.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 7, @org_id, '01', '01', '05', '010105');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'Casanova', 'Authentic, understated Italian dining using imported regional produce.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, '13 Quay St, CF10 1EA', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@casanovacardiff'),
       (@org_id, 'Facebook', 'Casanova');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Pasta Passport": Try a dish from 4 different regions this month to win a hamper.', 'weekly'),
       (@org_id, '"Aperitivo Hour": Complimentary antipasti with any Negroni 5-6 PM.', 'daily');

-- 10. Bar Street (navigation_id=8) - TERTIARY
INSERT INTO map_blocks (block_type, current_navigation_id, NS, NR, NL, position)
VALUES ('Label', 8, '01', '02', '00', '010200');

-- Nomad
INSERT INTO organisations (business_id, name, description)
VALUES ('010201-nomad', 'Nomad', 'Modern Pan-Asian small plates venue with Instagrammable decor.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 8, @org_id, '01', '02', '01', '010201');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'Nomad', 'Modern Pan-Asian small plates venue with Instagrammable decor.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, '28 High St, CF10 1PU', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@nomadcardiff'),
       (@org_id, 'Facebook', 'Nomad Cardiff');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Nomad Passport": Collect 5 stamps for a private dining night.', 'weekly'),
       (@org_id, '"Tapas Tuesday": 3 small plates for £15 all day.', 'daily');

-- 11. Cafe Street (navigation_id=9) - TERTIARY
INSERT INTO map_blocks (block_type, current_navigation_id, NS, NR, NL, position)
VALUES ('Label', 9, '02', '01', '00', '020100');

-- Corner Coffee
INSERT INTO organisations (business_id, name, description)
VALUES ('020101-corner-coffee', 'Corner Coffee', 'Independent shop focusing on precision coffee science and guest roasts.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 9, @org_id, '02', '01', '01', '020101');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'Corner Coffee', 'Independent shop focusing on precision coffee science and guest roasts.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, '13 High St, CF10 1AX', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@cornercoffeecardiff'),
       (@org_id, 'Facebook', 'Corner Coffee');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Bean Loyalty": Double stamps on single-origin pour-overs.', 'weekly'),
       (@org_id, '"Matcha Mornings": £2.50 Matcha Lattes before 9 AM.', 'daily');

-- Hard Lines
INSERT INTO organisations (business_id, name, description)
VALUES ('020102-hard-lines', 'Hard Lines', 'Fun, colourful independent roastery serving strong coffee and merch.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 9, @org_id, '02', '01', '02', '020102');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'Hard Lines', 'Fun, colourful independent roastery serving strong coffee and merch.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, 'Cardiff Market, CF10 1AU', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@hardlinescoffee'),
       (@org_id, 'Facebook', 'Hard Lines');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Mug Monday": Bring your own ugly mug, get coffee for £1.', 'weekly'),
       (@org_id, '"Filter Friday": Unlimited batch brew refills for £4.', 'daily');

-- 12. Bakery Street (navigation_id=10) - TERTIARY
INSERT INTO map_blocks (block_type, current_navigation_id, NS, NR, NL, position)
VALUES ('Label', 10, '02', '02', '00', '020200');

-- Pettigrew Bakeries
INSERT INTO organisations (business_id, name, description)
VALUES ('020201-pettigrew-bakeries', 'Pettigrew Bakeries', 'Famous for authentic sourdough and flaky pastries at the arcade entrance.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 10, @org_id, '02', '02', '01', '020201');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'Pettigrew Bakeries', 'Famous for authentic sourdough and flaky pastries at the arcade entrance.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, '37 Castle Arcade, CF10 1BW', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@pettigrewbakeries'),
       (@org_id, 'Facebook', 'Pettigrew');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Sourdough Sunday": Buy a large loaf, get a mystery pastry for £1.', 'weekly'),
       (@org_id, '"Crumb Catchers": 50% off all pastries in the last hour.', 'daily');

-- Cardiff Bakestones
INSERT INTO organisations (business_id, name, description)
VALUES ('020202-cardiff-bakestones', 'Cardiff Bakestones', 'Legendary market stall cooking Welsh cakes on a griddle in front of you.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 10, @org_id, '02', '02', '02', '020202');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'Cardiff Bakestones', 'Legendary market stall cooking Welsh cakes on a griddle in front of you.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, 'Cardiff Market, CF10 1AU', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@cardiffbakestones'),
       (@org_id, 'Facebook', 'Cardiff Bakestones');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"The Big Flip": Guess the cake count on the griddle to win a dozen.', 'weekly'),
       (@org_id, '"Handshake": Free hot Welsh cake if you buy a box of 10.', 'daily');

-- Nata & Co
INSERT INTO organisations (business_id, name, description)
VALUES ('020203-nata-and-co', 'Nata & Co', 'Portuguese bakery famous for fresh Pastel de Nata custard tarts.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 10, @org_id, '02', '02', '03', '020203');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'Nata & Co', 'Portuguese bakery famous for fresh Pastel de Nata custard tarts.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, '3 Castle St, CF10 1BS', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@nataandco'),
       (@org_id, 'Facebook', 'Nata & Co');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Lisbon Weekender": Buy 6 Natas, get a free Galão coffee.', 'weekly'),
       (@org_id, '"Tart o''clock": BOGO on custard tarts daily at 3 PM.', 'daily');

-- 13. Shop Street (navigation_id=11) - TERTIARY
INSERT INTO map_blocks (block_type, current_navigation_id, NS, NR, NL, position)
VALUES ('Label', 11, '03', '01', '00', '030100');

-- Bear Island
INSERT INTO organisations (business_id, name, description)
VALUES ('030101-bear-island', 'Bear Island', 'A maze of thousands of second-hand books inside the market.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 11, @org_id, '03', '01', '01', '030101');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'Bear Island', 'A maze of thousands of second-hand books inside the market.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, 'Cardiff Market, CF10 2AU', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@bearislandbooks'),
       (@org_id, 'Facebook', 'Bear Island');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Blind Date Book": Mystery wrapped books for £3.', 'weekly'),
       (@org_id, '"Paperback Payback": Trade a used book for 10% off.', 'daily');

-- Flamingos Vintage
INSERT INTO organisations (business_id, name, description)
VALUES ('030102-flamingos-vintage', 'Flamingos Vintage', '80s/90s vintage store famous for its "Kilo Sale" and reworked denim.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 11, @org_id, '03', '01', '02', '030102');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'Flamingos Vintage', '80s/90s vintage store famous for its "Kilo Sale" and reworked denim.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, 'Capitol Centre, CF10 2HQ', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@flamingosvintage'),
       (@org_id, 'Facebook', 'Flamingos');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Kilo Saturday": Fill a bag for £15/kg on selected rails.', 'weekly'),
       (@org_id, '"Denim Days": 20% off vintage Levi''s on Thursdays.', 'daily');

-- Mojo King
INSERT INTO organisations (business_id, name, description)
VALUES ('030103-mojo-king', 'Mojo King', 'British subculture fashion specialist (Mod, Ska) on the market balcony.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 11, @org_id, '03', '01', '03', '030103');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'Mojo King', 'British subculture fashion specialist (Mod, Ska) on the market balcony.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, 'Cardiff Market, CF10 1AU', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@mojokingcardiff'),
       (@org_id, 'Facebook', 'Mojo King');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Suit Up": Free silk pocket square with every suit purchase.', 'weekly'),
       (@org_id, '"Fred Perry Fri": 15% off all polo shirts.', 'daily');

-- Book Space
INSERT INTO organisations (business_id, name, description)
VALUES ('030104-book-space', 'Book Space', 'Independent bookstore hosting poetry nights and reading groups.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 11, @org_id, '03', '01', '04', '030104');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'Book Space', 'Independent bookstore hosting poetry nights and reading groups.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, '26A Crwys Rd, CF24 4NL', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@bookspacecardiff'),
       (@org_id, 'Facebook', 'Book Space');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Storytime Sat": 20% off kids books if attending reading circle.', 'weekly'),
       (@org_id, '"Quiet Hour": Free bookmark with purchase 2-3 PM.', 'daily');

-- Spillers Records
INSERT INTO organisations (business_id, name, description)
VALUES ('030105-spillers-records', 'Spillers Records', 'The oldest record shop in the world (est. 1894), selling vinyl and CDs.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 11, @org_id, '03', '01', '05', '030105');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'Spillers Records', 'The oldest record shop in the world (est. 1894), selling vinyl and CDs.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, '27 Morgan Arcade, CF10 1AF', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@spillersrecords'),
       (@org_id, 'Facebook', 'Spillers Records');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Vinyl Vulture": Find the hidden ''golden ticket'' in a record sleeve to win a £50 voucher.', 'weekly'),
       (@org_id, '"B-Side Bonus": Free pin badge with any album purchase over £20.', 'daily');

-- 14. Spa Street (navigation_id=12) - TERTIARY
INSERT INTO map_blocks (block_type, current_navigation_id, NS, NR, NL, position)
VALUES ('Label', 12, '04', '01', '00', '040100');

-- Lush Spa
INSERT INTO organisations (business_id, name, description)
VALUES ('040101-lush-spa', 'Lush Spa', 'Immersive spa treatments choreographed to music and scents.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 12, @org_id, '04', '01', '01', '040101');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'Lush Spa', 'Immersive spa treatments choreographed to music and scents.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, '59-61 Queen St, CF10 2AT', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@lushcardiff'),
       (@org_id, 'Facebook', 'Lush Cardiff');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Bath Bomb Lab": Make-your-own workshop every Saturday.', 'weekly'),
       (@org_id, '"Fresh Face": Free 10-min mask trial with consultation.', 'daily');

-- Laguna Spa
INSERT INTO organisations (business_id, name, description)
VALUES ('040102-laguna-spa', 'Laguna Spa', 'High-end health club with UV-filtered pool within Park Plaza Hotel.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 12, @org_id, '04', '01', '02', '040102');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'Laguna Spa', 'High-end health club with UV-filtered pool within Park Plaza Hotel.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, 'Greyfriars Rd, CF10 3AL', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@lagunahealth'),
       (@org_id, 'Facebook', 'Laguna Health');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Dip & Dine": Spa access + 2-course lunch for £45 on Sundays.', 'weekly'),
       (@org_id, '"Twilight Tue": Late swim & sauna for £15 after 7 PM.', 'daily');

-- 15. Salon Street (navigation_id=13) - TERTIARY
INSERT INTO map_blocks (block_type, current_navigation_id, NS, NR, NL, position)
VALUES ('Label', 13, '04', '02', '00', '040200');

-- Slunks
INSERT INTO organisations (business_id, name, description)
VALUES ('040201-slunks', 'Slunks', 'Alternative hair salon specializing in creative colors and shags.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 13, @org_id, '04', '02', '01', '040201');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'Slunks', 'Alternative hair salon specializing in creative colors and shags.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, '13-15 Morgan Arcade, CF10 1AF', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@slunks'),
       (@org_id, 'Facebook', 'Slunks Salon');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Neon Nights": 20% off vivid creative coloring on Friday nights.', 'weekly'),
       (@org_id, '"Fringe Benefits": Free bang trims for existing clients on Tue.', 'daily');

-- 16. Barber Street (navigation_id=14) - TERTIARY
INSERT INTO map_blocks (block_type, current_navigation_id, NS, NR, NL, position)
VALUES ('Label', 14, '04', '03', '00', '040300');

-- KTF Self Care
INSERT INTO organisations (business_id, name, description)
VALUES ('040301-ktf-self-care', 'KTF Self Care', '"Keep The Faith" - a community-led barber studio and tattoo parlour.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 14, @org_id, '04', '03', '01', '040301');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'KTF Self Care', '"Keep The Faith" - a community-led barber studio and tattoo parlour.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, '13 Duke St, CF10 1AY', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@ktfselfcarestudio'),
       (@org_id, 'Facebook', 'KTF Cardiff');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Fade Friday": Free beard trim with every full haircut booking.', 'weekly'),
       (@org_id, '"Walk-in Wed": 10% discount for walk-ins before midday.', 'daily');

-- 17. Club Street (navigation_id=15) - TERTIARY
INSERT INTO map_blocks (block_type, current_navigation_id, NS, NR, NL, position)
VALUES ('Label', 15, '05', '01', '00', '050100');

-- Clwb Ifor Bach
INSERT INTO organisations (business_id, name, description)
VALUES ('050101-clwb-ifor-bach', 'Clwb Ifor Bach', 'Three-story venue hosting live bands and indie club nights.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 15, @org_id, '05', '01', '01', '050101');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'Clwb Ifor Bach', 'Three-story venue hosting live bands and indie club nights.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, '11 Womanby St, CF10 1BR', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@clwbiforbach'),
       (@org_id, 'Facebook', 'Clwb Ifor Bach');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Welsh Week": Free entry to bar with a Welsh band T-shirt.', 'weekly'),
       (@org_id, '"Student Sync": £2 entry with student ID on Thursdays.', 'daily');

-- 18. Bar (Nightlife) Street (navigation_id=16) - TERTIARY
INSERT INTO map_blocks (block_type, current_navigation_id, NS, NR, NL, position)
VALUES ('Label', 16, '05', '02', '00', '050200');

-- The Live Lounge
INSERT INTO organisations (business_id, name, description)
VALUES ('050201-the-live-lounge', 'The Live Lounge', 'High-energy bar with live cover bands playing all day and night.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 16, @org_id, '05', '02', '01', '050201');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'The Live Lounge', 'High-energy bar with live cover bands playing all day and night.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, '9 The Friary, CF10 3FA', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@liveloungecardiff'),
       (@org_id, 'Facebook', 'The Live Lounge');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Power Ballad Sun": Free shot if the whole bar sings your request.', 'weekly'),
       (@org_id, '"Midday Music": 2-for-1 pizzas 12 PM - 3 PM.', 'daily');

-- The Piano Works
INSERT INTO organisations (business_id, name, description)
VALUES ('050202-the-piano-works', 'The Piano Works', 'Audience-requested live music venue with non-stop piano battles.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 16, @org_id, '05', '02', '02', '050202');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'The Piano Works', 'Audience-requested live music venue with non-stop piano battles.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, 'Imperial Gate, CF10 1FA', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@pianoworkscardiff'),
       (@org_id, 'Facebook', 'The Piano Works');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Maestro Menu": Dinner + guaranteed song request for £35.', 'weekly'),
       (@org_id, '"Tipsy Keys": Happy Hour cocktails 5-7 PM daily.', 'daily');

-- The Dead Canary
INSERT INTO organisations (business_id, name, description)
VALUES ('050203-the-dead-canary', 'The Dead Canary', 'Hidden speakeasy serving award-winning eccentric cocktails.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 16, @org_id, '05', '02', '03', '050203');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'The Dead Canary', 'Hidden speakeasy serving award-winning eccentric cocktails.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, 'Barrack Ln, CF10 2FR', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@thedeadcanary'),
       (@org_id, 'Facebook', 'The Dead Canary');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Birdcage Thursday": Find the secret feather hidden in the menu for a free drink.', 'weekly'),
       (@org_id, '"Early Bird": Classic cocktails £8 between 5 PM and 7 PM.', 'daily');

-- Lab 22
INSERT INTO organisations (business_id, name, description)
VALUES ('050204-lab-22', 'Lab 22', 'World-renowned bar focusing on molecular mixology and science.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 16, @org_id, '05', '02', '04', '050204');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'Lab 22', 'World-renowned bar focusing on molecular mixology and science.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, '22 Caroline St, CF10 1FG', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@lab22cardiff'),
       (@org_id, 'Facebook', 'Lab 22');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Science Sunday": Free liquid nitrogen popcorn with every table booking.', 'weekly'),
       (@org_id, '"Test Tube Tue": Try a flight of 3 mini experimental cocktails for £15.', 'daily');

-- Pennyroyal
INSERT INTO organisations (business_id, name, description)
VALUES ('050205-pennyroyal', 'Pennyroyal', 'Dark, hip cocktail bar with a rock ''n'' roll soundtrack.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 16, @org_id, '05', '02', '05', '050205');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'Pennyroyal', 'Dark, hip cocktail bar with a rock ''n'' roll soundtrack.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, '22 High St, CF10 1PT', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@pennyroyalcardiff'),
       (@org_id, 'Facebook', 'Pennyroyal');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Penny Pinching": Trade an old copper penny for a house shot (One per person).', 'weekly'),
       (@org_id, '"Soundtrack Sat": Request a song from the vinyl collection, get 10% off your round.', 'daily');


-- TEMP ORGANISATION BLOCK in main street
INSERT INTO organisations (business_id, name, description)
VALUES ('06-cardiff-castle', 'Cardiff Castle', 'Historic Norman castle and Victorian Gothic revival mansion located in the heart of Cardiff.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 1, @org_id, '06', NULL, NULL, '06');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, '<g id="store">
      <rect x="50" y="100" width="200" height="160" fill="#f57c00"/>
      <polygon points="40,100 150,10 260,100" fill="#d84315"/>

      <rect x="55" y="105" width="190" height="30" fill="#fff9c4" stroke="#d84315" stroke-width="1"/>
      <text x="150" y="124" font-family="serif" font-size="15" fill="#5d4037" text-anchor="middle" font-weight="bold">Cardiff Castle</text>

      <rect x="65" y="145" width="40" height="40" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"/>
      <rect x="195" y="145" width="40" height="40" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"/>

      <rect x="120" y="180" width="60" height="80" fill="#5d4037"/>
      <rect x="125" y="185" width="43" height="70" fill="#B3E5FC"/>
      <circle cx="175" cy="220" r="4" fill="#F1C40F"/>

      <circle cx="150" cy="60" r="22" fill="#ff9800" opacity="0.7"/>

      <g stroke="#FFFFFF" stroke-width="2" fill="none" stroke-linecap="round" stroke-linejoin="round">
         <path d="M 138 55 H 162 L 158 50 H 142 Z" />
         <path d="M 138 55 V 58 H 162 V 55" />
         <path d="M 142 58 V 70 H 158 V 58" />
         <path d="M 147 70 V 64 A 3 3 0 0 1 153 64 V 70" />
      </g>
  </g>', 'Cardiff Castle', 'Historic Norman castle and Victorian Gothic revival mansion located in the heart of Cardiff.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, 'Castle St, Cardiff CF10 3RB', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_description)
VALUES (@org_id, 'Instagram', '@cardiffcastle'),
       (@org_id, 'Facebook', 'Cardiff Castle');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Castle Sunday": Family ticket for £30 on Sundays (2 adults + 3 children).', 'weekly'),
       (@org_id, '"Tower Tour Tuesday": Free guided tour of the Clock Tower at 2 PM.', 'daily');

-- Main Street Organisation: St David's Hall
INSERT INTO organisations (business_id, name, description)
VALUES ('07-st-davids-hall', 'St David''s Hall', 'Wales'' national concert hall hosting classical, rock, comedy and family events.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 1, @org_id, '07', NULL, NULL, '07');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'St David''s Hall', 'Wales'' national concert hall hosting classical, rock, comedy and family events.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, 'The Hayes, Cardiff CF10 1AH', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@stdavidshall'),
       (@org_id, 'Facebook', 'St David''s Hall');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Student Rush": £10 tickets released 1 hour before show with valid ID.', 'weekly'),
       (@org_id, '"Lunchtime Concerts": Free entry to midday recitals every Wednesday.', 'daily');

-- Main Street Organisation: Principality Stadium
INSERT INTO organisations (business_id, name, description)
VALUES ('08-principality-stadium', 'Principality Stadium', 'Iconic 74,500-seat stadium with retractable roof, home of Welsh rugby and major concerts.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 1, @org_id, '08', NULL, NULL, '08');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'Principality Stadium', 'Iconic 74,500-seat stadium with retractable roof, home of Welsh rugby and major concerts.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, 'Westgate St, Cardiff CF10 1NS', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@principaborostadium'),
       (@org_id, 'Facebook', 'Principality Stadium');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Stadium Tour": Behind-the-scenes tours daily, £15 adults / £10 children.', 'weekly'),
       (@org_id, '"Match Day Deal": 10% off merchandise on event days.', 'daily');

-- Main Street Organisation: National Museum Cardiff
INSERT INTO organisations (business_id, name, description)
VALUES ('09-national-museum-cardiff', 'National Museum Cardiff', 'Free museum featuring Welsh natural history, archaeology, and world-class Impressionist art.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 1, @org_id, '09', NULL, NULL, '09');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'National Museum Cardiff', 'Free museum featuring Welsh natural history, archaeology, and world-class Impressionist art.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, 'Cathays Park, Cardiff CF10 3NP', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@museumwales'),
       (@org_id, 'Facebook', 'National Museum Cardiff');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Family Sundays": Free art workshops for kids every Sunday 2-4 PM.', 'weekly'),
       (@org_id, '"Late Night Fridays": Museum open until 8 PM with live music once a month.', 'daily');

-- Main Street Organisation: Cardiff Central Library
INSERT INTO organisations (business_id, name, description)
VALUES ('10-cardiff-central-library', 'Cardiff Central Library', 'Modern public library in The Hayes offering free WiFi, events, and local history archives.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 1, @org_id, '10', NULL, NULL, '10');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'Cardiff Central Library', 'Modern public library in The Hayes offering free WiFi, events, and local history archives.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, 'The Hayes, Cardiff CF10 1FL', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@cardaborolibraries'),
       (@org_id, 'Facebook', 'Cardiff Libraries');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Story Time": Free children''s reading sessions every Saturday 11 AM.', 'weekly'),
       (@org_id, '"Digital Drop-in": Free tech help sessions weekdays 2-4 PM.', 'daily');

-- Main Street Organisation: New Theatre
INSERT INTO organisations (business_id, name, description)
VALUES ('11-new-theatre', 'New Theatre', 'Edwardian theatre presenting West End tours, pantomime, ballet, and local productions.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 1, @org_id, '11', NULL, NULL, '11');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'New Theatre', 'Edwardian theatre presenting West End tours, pantomime, ballet, and local productions.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, 'Park Pl, Cardiff CF10 3LN', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@newtheatrecdf'),
       (@org_id, 'Facebook', 'New Theatre Cardiff');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Preview Night": First night tickets at half price for selected shows.', 'weekly'),
       (@org_id, '"Matinee Mondays": Senior discount on Monday afternoon performances.', 'daily');

-- Main Street Organisation: Bute Park
INSERT INTO organisations (business_id, name, description)
VALUES ('12-bute-park', 'Bute Park', '56-hectare urban park along the River Taff with arboretum, trails, and outdoor events.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 1, @org_id, '12', NULL, NULL, '12');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, 'temp', 'Bute Park', '56-hectare urban park along the River Taff with arboretum, trails, and outdoor events.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, 'North Rd, Cardiff CF10 3DX', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_url)
VALUES (@org_id, 'Instagram', '@butepark'),
       (@org_id, 'Facebook', 'Bute Park');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Park Run": Free 5K every Saturday 9 AM at the Taff Trail entrance.', 'weekly'),
       (@org_id, '"Tree Trail": Free guided arboretum walks first Sunday of each month.', 'daily');

-- TEMP ORGANISATION BLOCK in secondary street(Food & Drinks)
INSERT INTO organisations (business_id, name, description)
VALUES ('0103-cardiff-market', 'Cardiff Market', 'Historic Victorian indoor market featuring local food vendors and Welsh specialties.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 2, @org_id, '01', '03', NULL, '0103');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, '<g id="store">
      <rect x="50" y="100" width="200" height="160" fill="#f57c00"/>
      <polygon points="40,100 150,10 260,100" fill="#d84315"/>

      <rect x="55" y="105" width="190" height="30" fill="#fff9c4" stroke="#d84315" stroke-width="1"/>
      <text x="150" y="124" font-family="serif" font-size="15" fill="#5d4037" text-anchor="middle" font-weight="bold">Cardiff Market</text>

      <rect x="65" y="145" width="40" height="40" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"/>
      <rect x="195" y="145" width="40" height="40" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"/>

      <rect x="120" y="180" width="60" height="80" fill="#5d4037"/>
      <rect x="125" y="185" width="43" height="70" fill="#B3E5FC"/>
      <circle cx="175" cy="220" r="4" fill="#F1C40F"/>

      <circle cx="150" cy="60" r="22" fill="#ff9800" opacity="0.7"/>

      <g stroke="#FFFFFF" stroke-width="2" fill="none" stroke-linecap="round" stroke-linejoin="round">
         <path d="M 138 55 H 162 L 158 50 H 142 Z" />
         <path d="M 138 55 V 58 H 162 V 55" />
         <path d="M 142 58 V 70 H 158 V 58" />
         <path d="M 147 70 V 64 A 3 3 0 0 1 153 64 V 70" />
      </g>
  </g>', 'Cardiff Market', 'Historic Victorian indoor market featuring local food vendors and Welsh specialties.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, 'St Mary St, Cardiff CF10 1AU', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_description)
VALUES (@org_id, 'Instagram', '@cardiffmarket'),
       (@org_id, 'Facebook', 'Cardiff Market');

-- TEMP ORGANISATION BLOCK in secondary street(Cafes & Bakeries)
INSERT INTO organisations (business_id, name, description)
VALUES ('0203-pettigrew-tea-rooms', 'Pettigrew Tea Rooms', 'Charming vintage tea room serving afternoon tea and homemade cakes in the historic arcade.');
SET @org_id = LAST_INSERT_ID();

INSERT INTO map_blocks (block_type, current_navigation_id, organisation_id, NS, NR, NL, position)
VALUES ('Organisation', 3, @org_id, '02', '03', NULL, '0203');

INSERT INTO panel_content (organisation_id, svg_data, main_text_title, main_text_content)
VALUES (@org_id, '<g id="store">
      <rect x="50" y="100" width="200" height="160" fill="#f57c00"/>
      <polygon points="40,100 150,10 260,100" fill="#d84315"/>

      <rect x="55" y="105" width="190" height="30" fill="#fff9c4" stroke="#d84315" stroke-width="1"/>
      <text x="150" y="124" font-family="serif" font-size="15" fill="#5d4037" text-anchor="middle" font-weight="bold">Pettigrew Tea Rooms</text>

      <rect x="65" y="145" width="40" height="40" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"/>
      <rect x="195" y="145" width="40" height="40" fill="#B3E5FC" stroke="#FFFFFF" stroke-width="2"/>

      <rect x="120" y="180" width="60" height="80" fill="#5d4037"/>
      <rect x="125" y="185" width="43" height="70" fill="#B3E5FC"/>
      <circle cx="175" cy="220" r="4" fill="#F1C40F"/>

      <circle cx="150" cy="60" r="22" fill="#ff9800" opacity="0.7"/>

      <g stroke="#FFFFFF" stroke-width="2" fill="none" stroke-linecap="round" stroke-linejoin="round">
         <path d="M 138 55 H 162 L 158 50 H 142 Z" />
         <path d="M 138 55 V 58 H 162 V 55" />
         <path d="M 142 58 V 70 H 158 V 58" />
         <path d="M 147 70 V 64 A 3 3 0 0 1 153 64 V 70" />
      </g>
  </g>', 'Pettigrew Tea Rooms', 'Charming vintage tea room serving afternoon tea and homemade cakes in the historic arcade.');

INSERT INTO panel_info (organisation_id, info_text, info_category)
VALUES (@org_id, 'Castle Arcade, Cardiff CF10 1BW', 'address');

INSERT INTO panel_link (organisation_id, link_type, link_description)
VALUES (@org_id, 'Instagram', '@pettigrewtearooms'),
       (@org_id, 'Facebook', 'Pettigrew Tea Rooms');

INSERT INTO panel_promos (organisation_id, promo_text, promo_type)
VALUES (@org_id, '"Tea Time Tuesday": Traditional afternoon tea for 2 at £25.', 'weekly'),
       (@org_id, '"Vintage Vibes": Free scone with any pot of tea 2-4 PM.', 'daily');

INSERT INTO users (username, access_code, role)
VALUES
    (null,'CaRdiff*r0ck25$', 'RESIDENT'),
    ('Org1','Org12345', 'ORGANISER'),
    ('Admin1','Admin12345', 'ADMIN');
INSERT INTO review_table (review_name, review_email, review_comment)
VALUES
    ('Alice Johnson', 'alice.j@example.com', 'I recently used the service and was thoroughly impressed by the speed and efficiency of the response team. The platform is very intuitive and easy to navigate, making the entire process seamless from start to finish. I would highly recommend this to anyone needing a reliable solution.'),
    ('Bob Smith', 'bob.smith.reviews@webmail.com', 'While the core product is excellent and functions exactly as advertised, I believe the user interface could benefit from a slight redesign to improve accessibility for colorblind users. Overall, it is a very solid piece of software that provides great value for the price point.'),
    ('Charlie Brown', 'charlie.b@company.org', 'The customer support I received after facing a small configuration issue was exceptional. The representative was patient, knowledgeable, and guided me through the troubleshooting steps until the problem was completely resolved. This level of dedication is truly commendable and appreciated by a long-time user.');