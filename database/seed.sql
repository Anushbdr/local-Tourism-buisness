-- =============================================================================
-- SMART LOCAL TOURISM BUSINESS PORTAL - Seed Data (Karnataka, India)
-- Note: Demo account passwords are initialized securely by Spring Boot
--       DataInitializer if missing, or can be loaded directly here.
--       Demo Credentials:
--         Admin:          admin@smarttourism.in      / Admin@123
--         Business Owner: owner@smarttourism.in      / Owner@123
--         Business Owner: coastal@smarttourism.in    / Owner@123
--         Tourist:        tourist@smarttourism.in    / Tourist@123
-- =============================================================================

USE smart_tourism_portal;

-- Business Categories (7 required categories)
INSERT INTO business_categories (name, slug, description, icon_name) VALUES
('Hotels and Resorts', 'hotels-and-resorts', 'Boutique heritage hotels, luxury nature resorts, and curated retreats across Karnataka.', 'building'),
('Homestays', 'homestays', 'Warm local hospitality inside coffee estates, coastal villas, and village homes.', 'home'),
('Restaurants', 'restaurants', 'Authentic Malnad, Udupi, Kodava, and coastal Karnataka culinary experiences.', 'utensils'),
('Local Tour Guides', 'local-tour-guides', 'Certified storytellers, heritage historians, and regional trail experts.', 'compass'),
('Travel Agencies', 'travel-agencies', 'Custom Karnataka itineraries, temple circuits, and group expedition planners.', 'map'),
('Taxi and Transport', 'taxi-and-transport', 'Reliable outstation cabs, airport transfers, and scenic hill-station drivers.', 'car'),
('Adventure Activities', 'adventure-activities', 'Trekking, river rafting, kayaking, scuba diving, and estate camping.', 'mountain')
ON DUPLICATE KEY UPDATE description = VALUES(description);

-- 10 Karnataka Destinations (with distinct high-resolution Unsplash photography)
INSERT INTO destinations (name, district, state, country, category, description, location, best_time_to_visit, attractions, image_url, featured) VALUES
('Hampi', 'Vijayanagara', 'Karnataka', 'India', 'HERITAGE',
 'A UNESCO World Heritage Site draped in surreal golden boulders and the majestic ruins of the Vijayanagara Empire along the Tungabhadra River.',
 'Hampi, Vijayanagara District, Karnataka 583239',
 'October to February',
 'Virupaksha Temple, Vittala Temple & Stone Chariot, Lotus Mahal, Elephant Stables, Matanga Hill Sunrise, Tungabhadra Coracle Ride',
 '/assets/hampi.jpg', TRUE),

('Mysuru', 'Mysuru', 'Karnataka', 'India', 'HERITAGE',
 'Karnataka''s cultural capital famed for its illuminated royal palace, silk heritage, sandalwood crafts, and serene lakeside gardens.',
 'Mysuru, Mysuru District, Karnataka 570001',
 'October to March',
 'Mysuru Palace, Chamundi Hill, Brindavan Gardens, St. Philomena''s Church, Devaraja Market, Karanji Lake',
 '/assets/mysuru.jpg', TRUE),

('Coorg', 'Kodagu', 'Karnataka', 'India', 'HILL_STATION',
 'Known as the Scotland of India, Kodagu enchants travellers with mist-covered Western Ghats peaks, arabica coffee estates, and Kodava warmth.',
 'Madikeri, Kodagu District, Karnataka 571201',
 'October to March',
 'Abbey Falls, Raja''s Seat, Dubare Elephant Camp, Talacauvery, Mandalapatti Viewpoint, Coffee Estate Walks',
 '/assets/coorg.jpg', TRUE),

('Gokarna', 'Uttara Kannada', 'Karnataka', 'India', 'BEACH',
 'A tranquil coastal town blending ancient temple traditions with crescent-shaped beaches, dramatic cliffs, and unforgettable Arabian Sea sunsets.',
 'Gokarna, Uttara Kannada District, Karnataka 581326',
 'October to March',
 'Om Beach, Kudle Beach, Half Moon Beach, Paradise Beach, Mahabaleshwar Temple, Mirjan Fort',
 '/assets/gokarna.jpg', TRUE),

('Chikmagalur', 'Chikkamagaluru', 'Karnataka', 'India', 'HILL_STATION',
 'The birthplace of Indian coffee, framed by towering Mullayanagiri peaks, emerald shola forests, and soothing monsoon streams.',
 'Chikkamagaluru, Karnataka 577101',
 'September to March',
 'Mullayanagiri Peak, Baba Budangiri, Hebbe Falls, Kudremukh National Park, Coffee Museum, Hirekolale Lake',
 '/assets/chikmagalur.jpg', TRUE),

('Badami', 'Bagalkot', 'Karnataka', 'India', 'HERITAGE',
 'Cradled inside fiery red sandstone cliffs overlooking Agastya Lake, Badami showcases breathtaking 6th-century Chalukya rock-cut cave temples.',
 'Badami, Bagalkot District, Karnataka 587201',
 'October to March',
 'Badami Cave Temples, Agastya Lake, Bhutanatha Temple Group, Pattadakal, Aihole, Badami Fort',
 '/assets/badami.jpg', FALSE),

('Jog Falls', 'Shivamogga', 'Karnataka', 'India', 'WATERFALL',
 'One of India''s highest plunge waterfalls where the Sharavathi River dramatically splits into Raja, Rani, Roarer, and Rocket cascades.',
 'Sagara Taluk, Shivamogga District, Karnataka 577435',
 'July to December',
 'Jog Falls Viewpoint, Linganamakki Dam, Honnemaradu Backwaters, Ikkeri Temple, Keladi Museum',
 '/assets/jog.jpg', TRUE),

('Udupi', 'Udupi', 'Karnataka', 'India', 'PILGRIMAGE',
 'Celebrated for its revered Sri Krishna Matha, legendary vegetarian cuisine, palm-lined beaches, and peaceful backwater islands.',
 'Udupi, Udupi District, Karnataka 576101',
 'October to March',
 'Sri Krishna Matha, Malpe Beach, St. Mary''s Island, Kaup Lighthouse, Manipal End Point, Kodi Bengre',
 '/assets/udupi.jpg', FALSE),

('Murudeshwar', 'Uttara Kannada', 'Karnataka', 'India', 'PILGRIMAGE',
 'Home to the iconic coastal Shiva statue surrounded on three sides by the sparkling Arabian Sea and gateway to Netrani Island diving.',
 'Murudeshwar, Uttara Kannada District, Karnataka 581350',
 'October to May',
 'Murudeshwar Temple & Raja Gopura, Netrani Island Scuba Diving, Murudeshwar Beach, Bhatkal Lighthouse',
 '/assets/murudeshwar.jpg', FALSE),

('Bengaluru', 'Bengaluru Urban', 'Karnataka', 'India', 'CITY',
 'India''s vibrant Garden City blending lush century-old parks, heritage palaces, craft coffee culture, art districts, and modern hospitality.',
 'Bengaluru, Karnataka 560001',
 'October to February',
 'Lalbagh Botanical Garden, Cubbon Park, Bangalore Palace, Vidhana Soudha, Nandi Hills, VV Puram Food Street',
 '/assets/bengaluru.jpg', TRUE)
ON DUPLICATE KEY UPDATE
    description = VALUES(description),
    image_url = VALUES(image_url),
    attractions = VALUES(attractions);
