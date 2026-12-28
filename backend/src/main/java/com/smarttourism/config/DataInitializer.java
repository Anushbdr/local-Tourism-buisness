package com.smarttourism.config;

import com.smarttourism.entity.*;
import com.smarttourism.enums.*;
import com.smarttourism.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Seeds realistic Karnataka tourism demo data with BCrypt-hashed credentials
 * when the database is empty. Disable with SEED_DEMO_DATA=false if desired.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final AppProperties appProperties;
    private final UserRepository userRepository;
    private final DestinationRepository destinationRepository;
    private final BusinessCategoryRepository categoryRepository;
    private final BusinessRepository businessRepository;
    private final BusinessImageRepository imageRepository;
    private final ServiceRepository serviceRepository;
    private final BookingRepository bookingRepository;
    private final ReviewRepository reviewRepository;
    private final FavoriteRepository favoriteRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            AppProperties appProperties,
            UserRepository userRepository,
            DestinationRepository destinationRepository,
            BusinessCategoryRepository categoryRepository,
            BusinessRepository businessRepository,
            BusinessImageRepository imageRepository,
            ServiceRepository serviceRepository,
            BookingRepository bookingRepository,
            ReviewRepository reviewRepository,
            FavoriteRepository favoriteRepository,
            NotificationRepository notificationRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.appProperties = appProperties;
        this.userRepository = userRepository;
        this.destinationRepository = destinationRepository;
        this.categoryRepository = categoryRepository;
        this.businessRepository = businessRepository;
        this.imageRepository = imageRepository;
        this.serviceRepository = serviceRepository;
        this.bookingRepository = bookingRepository;
        this.reviewRepository = reviewRepository;
        this.favoriteRepository = favoriteRepository;
        this.notificationRepository = notificationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!appProperties.isSeedDemoData()) {
            return;
        }

        // Seed demo users if missing
        User admin = ensureUser("Ananya Rao", "admin@smarttourism.in", "Admin@123", "+91 98450 11223", Role.ADMIN, "Bengaluru");
        User owner1 = ensureUser("Karthik Gowda", "owner@smarttourism.in", "Owner@123", "+91 98801 22334", Role.BUSINESS_OWNER, "Madikeri");
        User owner2 = ensureUser("Meera Shetty", "coastal@smarttourism.in", "Owner@123", "+91 97402 33445", Role.BUSINESS_OWNER, "Gokarna");
        User tourist = ensureUser("Rohan Kulkarni", "tourist@smarttourism.in", "Tourist@123", "+91 99003 44556", Role.TOURIST, "Bengaluru");

        if (categoryRepository.count() == 0) {
            seedCategories();
        }
        if (destinationRepository.count() == 0) {
            seedDestinations();
        }
        if (businessRepository.count() == 0) {
            seedBusinessesAndActivity(owner1, owner2, tourist, admin);
            log.info("Initialized Karnataka Smart Tourism Portal demo data.");
        }
    }

    private User ensureUser(String name, String email, String rawPassword, String phone, Role role, String city) {
        return userRepository.findByEmailIgnoreCase(email).orElseGet(() -> {
            User u = new User();
            u.setFullName(name);
            u.setEmail(email);
            u.setPasswordHash(passwordEncoder.encode(rawPassword));
            u.setPhone(phone);
            u.setRole(role);
            u.setCity(city);
            u.setState("Karnataka");
            u.setActive(true);
            return userRepository.save(u);
        });
    }

    private void seedCategories() {
        List<String[]> cats = List.of(
                new String[]{"Hotels and Resorts", "hotels-and-resorts", "Boutique heritage hotels, luxury nature resorts, and curated retreats across Karnataka.", "building"},
                new String[]{"Homestays", "homestays", "Warm local hospitality inside coffee estates, coastal villas, and village homes.", "home"},
                new String[]{"Restaurants", "restaurants", "Authentic Malnad, Udupi, Kodava, and coastal Karnataka culinary experiences.", "utensils"},
                new String[]{"Local Tour Guides", "local-tour-guides", "Certified storytellers, heritage historians, and regional trail experts.", "compass"},
                new String[]{"Travel Agencies", "travel-agencies", "Custom Karnataka itineraries, temple circuits, and group expedition planners.", "map"},
                new String[]{"Taxi and Transport", "taxi-and-transport", "Reliable outstation cabs, airport transfers, and scenic hill-station drivers.", "car"},
                new String[]{"Adventure Activities", "adventure-activities", "Trekking, river rafting, kayaking, scuba diving, and estate camping.", "mountain"}
        );
        for (String[] c : cats) {
            BusinessCategory cat = new BusinessCategory();
            cat.setName(c[0]);
            cat.setSlug(c[1]);
            cat.setDescription(c[2]);
            cat.setIconName(c[3]);
            categoryRepository.save(cat);
        }
    }

    private void seedDestinations() {
        saveDest("Hampi", "Vijayanagara", DestinationCategory.HERITAGE,
                "A UNESCO World Heritage Site draped in surreal golden boulders and the majestic ruins of the Vijayanagara Empire along the Tungabhadra River.",
                "Hampi, Vijayanagara District, Karnataka 583239", "October to February",
                "Virupaksha Temple, Vittala Temple & Stone Chariot, Lotus Mahal, Elephant Stables, Matanga Hill Sunrise, Tungabhadra Coracle Ride",
                "/assets/hampi.jpg", true);
        saveDest("Mysuru", "Mysuru", DestinationCategory.HERITAGE,
                "Karnataka's cultural capital famed for its illuminated royal palace, silk heritage, sandalwood crafts, and serene lakeside gardens.",
                "Mysuru, Mysuru District, Karnataka 570001", "October to March",
                "Mysuru Palace, Chamundi Hill, Brindavan Gardens, St. Philomena's Church, Devaraja Market, Karanji Lake",
                "/assets/mysuru.jpg", true);
        saveDest("Coorg", "Kodagu", DestinationCategory.HILL_STATION,
                "Known as the Scotland of India, Kodagu enchants travellers with mist-covered Western Ghats peaks, arabica coffee estates, and Kodava warmth.",
                "Madikeri, Kodagu District, Karnataka 571201", "October to March",
                "Abbey Falls, Raja's Seat, Dubare Elephant Camp, Talacauvery, Mandalapatti Viewpoint, Coffee Estate Walks",
                "/assets/coorg.jpg", true);
        saveDest("Gokarna", "Uttara Kannada", DestinationCategory.BEACH,
                "A tranquil coastal town blending ancient temple traditions with crescent-shaped beaches, dramatic cliffs, and unforgettable Arabian Sea sunsets.",
                "Gokarna, Uttara Kannada District, Karnataka 581326", "October to March",
                "Om Beach, Kudle Beach, Half Moon Beach, Paradise Beach, Mahabaleshwar Temple, Mirjan Fort",
                "/assets/gokarna.jpg", true);
        saveDest("Chikmagalur", "Chikkamagaluru", DestinationCategory.HILL_STATION,
                "The birthplace of Indian coffee, framed by towering Mullayanagiri peaks, emerald shola forests, and soothing monsoon streams.",
                "Chikkamagaluru, Karnataka 577101", "September to March",
                "Mullayanagiri Peak, Baba Budangiri, Hebbe Falls, Kudremukh National Park, Coffee Museum, Hirekolale Lake",
                "/assets/chikmagalur.jpg", true);
        saveDest("Badami", "Bagalkot", DestinationCategory.HERITAGE,
                "Cradled inside fiery red sandstone cliffs overlooking Agastya Lake, Badami showcases breathtaking 6th-century Chalukya rock-cut cave temples.",
                "Badami, Bagalkot District, Karnataka 587201", "October to March",
                "Badami Cave Temples, Agastya Lake, Bhutanatha Temple Group, Pattadakal, Aihole, Badami Fort",
                "/assets/badami.jpg", false);
        saveDest("Jog Falls", "Shivamogga", DestinationCategory.WATERFALL,
                "One of India's highest plunge waterfalls where the Sharavathi River dramatically splits into Raja, Rani, Roarer, and Rocket cascades.",
                "Sagara Taluk, Shivamogga District, Karnataka 577435", "July to December",
                "Jog Falls Viewpoint, Linganamakki Dam, Honnemaradu Backwaters, Ikkeri Temple, Keladi Museum",
                "/assets/jog.jpg", true);
        saveDest("Udupi", "Udupi", DestinationCategory.PILGRIMAGE,
                "Celebrated for its revered Sri Krishna Matha, legendary vegetarian cuisine, palm-lined beaches, and peaceful backwater islands.",
                "Udupi, Udupi District, Karnataka 576101", "October to March",
                "Sri Krishna Matha, Malpe Beach, St. Mary's Island, Kaup Lighthouse, Manipal End Point, Kodi Bengre",
                "/assets/udupi.jpg", false);
        saveDest("Murudeshwar", "Uttara Kannada", DestinationCategory.PILGRIMAGE,
                "Home to the iconic coastal Shiva statue surrounded on three sides by the sparkling Arabian Sea and gateway to Netrani Island diving.",
                "Murudeshwar, Uttara Kannada District, Karnataka 581350", "October to May",
                "Murudeshwar Temple & Raja Gopura, Netrani Island Scuba Diving, Murudeshwar Beach, Bhatkal Lighthouse",
                "/assets/murudeshwar.jpg", false);
        saveDest("Bengaluru", "Bengaluru Urban", DestinationCategory.CITY,
                "India's vibrant Garden City blending lush century-old parks, heritage palaces, craft coffee culture, art districts, and modern hospitality.",
                "Bengaluru, Karnataka 560001", "October to February",
                "Lalbagh Botanical Garden, Cubbon Park, Bangalore Palace, Vidhana Soudha, Nandi Hills, VV Puram Food Street",
                "/assets/bengaluru.jpg", true);
    }

    private void saveDest(String name, String district, DestinationCategory cat, String desc,
                          String location, String bestTime, String attractions, String img, boolean featured) {
        Destination d = new Destination();
        d.setName(name);
        d.setDistrict(district);
        d.setState("Karnataka");
        d.setCountry("India");
        d.setCategory(cat);
        d.setDescription(desc);
        d.setLocation(location);
        d.setBestTimeToVisit(bestTime);
        d.setAttractions(attractions);
        d.setImageUrl(img);
        d.setFeatured(featured);
        destinationRepository.save(d);
    }

    private void seedBusinessesAndActivity(User owner1, User owner2, User tourist, User admin) {
        BusinessCategory resorts = categoryRepository.findBySlug("hotels-and-resorts").orElseThrow();
        BusinessCategory homestays = categoryRepository.findBySlug("homestays").orElseThrow();
        BusinessCategory restaurants = categoryRepository.findBySlug("restaurants").orElseThrow();
        BusinessCategory guides = categoryRepository.findBySlug("local-tour-guides").orElseThrow();
        BusinessCategory taxi = categoryRepository.findBySlug("taxi-and-transport").orElseThrow();
        BusinessCategory adventure = categoryRepository.findBySlug("adventure-activities").orElseThrow();

        Destination hampi = findDest("Hampi");
        Destination mysuru = findDest("Mysuru");
        Destination coorg = findDest("Coorg");
        Destination gokarna = findDest("Gokarna");
        Destination chikmagalur = findDest("Chikmagalur");
        Destination udupi = findDest("Udupi");
        Destination murudeshwar = findDest("Murudeshwar");

        Business b1 = saveBusiness("Kaveri Estate Sanctuary", owner1, homestays, coorg,
                "A serene 18-acre organic coffee plantation homestay nestled in the misty hills of Madikeri. Enjoy authentic Kodava home-cooked meals, guided plantation walks, and fireside evenings under the stars.",
                "Makkandur Road, Near Abbey Falls, Madikeri, Kodagu", "+91 82722 44510", "stay@kaveriestate.in",
                new BigDecimal("4200.00"), "per night", ApprovalStatus.APPROVED, true,
                "/assets/estate.jpg");
        ServiceItem s1a = saveService(b1, "Estate Heritage Suite", "King suite overlooking arabica slopes with breakfast & Kodava dinner.", new BigDecimal("4200.00"), "per night", "1 Night", 4);
        saveService(b1, "Coffee Bean-to-Cup Trail", "Guided morning plantation walk with live roasting and tasting.", new BigDecimal("850.00"), "per person", "2.5 Hours", 12);

        Business b2 = saveBusiness("Tungabhadra Boulder Retreat", owner1, resorts, hampi,
                "Eco-luxury sandstone cottages minutes from the historic ruins of Hampi. Features a palm-shaded courtyard pool, Ayurvedic wellness pavilion, and rooftop dining facing Matanga Hill.",
                "Kamalapur Lake Road, Hampi, Vijayanagara", "+91 83942 41120", "desk@tungabhadrahampi.in",
                new BigDecimal("6800.00"), "per night", ApprovalStatus.APPROVED, true,
                "/assets/retreat.jpg");
        saveService(b2, "Courtyard Stone Villa", "Handcrafted granite villa with private veranda and breakfast.", new BigDecimal("6800.00"), "per night", "1 Night", 3);
        saveService(b2, "Sunset Coracle & Ruins Tour", "Guided ride across the Tungabhadra with historical storytelling.", new BigDecimal("1400.00"), "per person", "3 Hours", 6);

        Business b3 = saveBusiness("Om Cliff Coastal Retreat", owner2, resorts, gokarna,
                "Barefoot coastal luxury perched above Gokarna's crescent shoreline. Wake to ocean breezes, practice sunrise yoga on teak decks, and savour freshly caught Karwar coastal delicacies.",
                "Om Beach Cliff Trail, Gokarna, Uttara Kannada", "+91 83862 56789", "hello@omcliffretreat.in",
                new BigDecimal("5200.00"), "per night", ApprovalStatus.APPROVED, true,
                "/assets/coastal.jpg");
        ServiceItem s3a = saveService(b3, "Sea-View Timber Cottage", "Private deck overlooking the Arabian Sea with daily breakfast.", new BigDecimal("5200.00"), "per night", "1 Night", 2);
        saveService(b3, "Guided Five-Beach Coastal Trek", "Scenic morning cliff trek from Kudle to Paradise Beach.", new BigDecimal("1100.00"), "per person", "4 Hours", 10);

        Business b4 = saveBusiness("Vijayanagara Heritage Walks", owner1, guides, hampi,
                "Led by licensed historians and conservation enthusiasts, we bring the stone chariots, royal enclosures, and musical pillars of 14th-century Hampi vividly to life.",
                "Virupaksha Bazaar Street, Hampi", "+91 98451 77889", "walks@vijayanagarahistory.in",
                new BigDecimal("1200.00"), "per person", ApprovalStatus.APPROVED, true,
                "/assets/chariot.jpg");
        saveService(b4, "Sacred Centre Sunrise Walk", "Small-group architectural tour of Virupaksha & Hemakuta Hill.", new BigDecimal("1200.00"), "per person", "3 Hours", 8);
        saveService(b4, "Full-Day Royal Circuit", "Vittala Temple, Lotus Mahal, Elephant Stables & local lunch stop.", new BigDecimal("2600.00"), "per person", "7 Hours", 6);

        Business b5 = saveBusiness("Malnad Spice Table", owner1, restaurants, mysuru,
                "A refined heritage dining room celebrating Mysuru royal kitchens, Udupi vegetarian feasts, and spicy Malnad heirloom recipes crafted with farm-fresh Karnataka produce.",
                "Sayyaji Rao Road, Near Mysuru Palace, Mysuru", "+91 82124 33990", "reserve@malnadspicetable.in",
                new BigDecimal("750.00"), "per person", ApprovalStatus.APPROVED, true,
                "/assets/thali.jpg");
        saveService(b5, "Royal Karnataka Tasting Thali", "Seven-course seasonal thali served on banana leaf with Mysuru Pak.", new BigDecimal("750.00"), "per person", "90 Mins", 20);
        saveService(b5, "Chef's Heritage Table Experience", "Curated five-course dinner with spice storytelling.", new BigDecimal("1450.00"), "per person", "2 Hours", 10);

        Business b6 = saveBusiness("Netrani Deep Blue Adventures", owner2, adventure, murudeshwar,
                "PADI-certified scuba diving and snorkelling expeditions to Netrani Island (Pigeon Island), featuring crystal-clear visibility, coral gardens, and marine conservation briefings.",
                "Temple Beach Road, Murudeshwar, Uttara Kannada", "+91 97400 88912", "dive@netranideepblue.in",
                new BigDecimal("3500.00"), "per person", ApprovalStatus.APPROVED, true,
                "/assets/scuba.jpg");
        saveService(b6, "Discover Scuba at Netrani", "Boat transfer, full gear, instructor guidance, and underwater photos.", new BigDecimal("4800.00"), "per person", "5 Hours", 10);
        saveService(b6, "Coral Reef Snorkelling Trip", "Beginner-friendly guided surface dive around Netrani reef.", new BigDecimal("2400.00"), "per person", "4 Hours", 14);

        Business b7 = saveBusiness("Mullayanagiri Ridge Cabs", owner1, taxi, chikmagalur,
                "Trusted local chauffeurs offering air-conditioned SUVs and tempo travellers for Chikmagalur peak drives, Baba Budangiri circuits, and Bengaluru airport transfers.",
                "IG Road, Near Town Canteen, Chikmagalur", "+91 98805 66711", "bookings@ridgecabs.in",
                new BigDecimal("2800.00"), "per day", ApprovalStatus.APPROVED, false,
                "/assets/chikmagalur.jpg");
        saveService(b7, "Full-Day Peak Sightseeing SUV", "Private SUV covering Mullayanagiri, Baba Budangiri & Jhari Falls.", new BigDecimal("3200.00"), "per vehicle", "8 Hours", 6);

        // One pending business to showcase Admin approval workflow immediately
        Business b8 = saveBusiness("Malpe Backwater Houseboats", owner2, homestays, udupi,
                "Traditional Kerala-meets-Tulunadu wooden backwater stays drifting quietly past coconut groves near Kodi Bengre and Malpe estuary.",
                "Harbour Road, Malpe, Udupi", "+91 98440 55412", "hello@malpebackwaters.in",
                new BigDecimal("5600.00"), "per night", ApprovalStatus.PENDING, false,
                "/assets/udupi.jpg");
        saveService(b8, "Sunset Backwater Suite", "Overnight stay with coastal dinner and morning kayaking.", new BigDecimal("5600.00"), "per night", "1 Night", 4);

        // Completed booking + verified review so public rating & review flow looks authentic
        Booking completed = new Booking();
        completed.setBookingReference("KTP-DEMO1001");
        completed.setTourist(tourist);
        completed.setBusiness(b1);
        completed.setService(s1a);
        completed.setBookingDate(LocalDate.now().minusDays(14));
        completed.setGuests(2);
        completed.setUnitPrice(s1a.getPrice());
        completed.setTotalAmount(s1a.getPrice().multiply(BigDecimal.valueOf(2)));
        completed.setSpecialRequests("Early morning coffee estate walk if available.");
        completed.setStatus(BookingStatus.COMPLETED);
        completed.setOwnerNote("Thank you for staying with us!");
        bookingRepository.save(completed);

        Review rev1 = new Review();
        rev1.setBooking(completed);
        rev1.setTourist(tourist);
        rev1.setBusiness(b1);
        rev1.setRating(5);
        rev1.setTitle("Unforgettable misty mornings in Kodagu");
        rev1.setComment("Waking up to the aroma of fresh arabica coffee and warm Kodava hospitality made this our favourite weekend trip in Karnataka. The guided trail was genuinely insightful.");
        rev1.setApproved(true);
        reviewRepository.save(rev1);

        b1.setAverageRating(new BigDecimal("5.00"));
        b1.setReviewCount(1);
        businessRepository.save(b1);

        // Second completed booking awaiting review so tourist can immediately test submitting a review!
        Booking completed2 = new Booking();
        completed2.setBookingReference("KTP-DEMO1002");
        completed2.setTourist(tourist);
        completed2.setBusiness(b3);
        completed2.setService(s3a);
        completed2.setBookingDate(LocalDate.now().minusDays(6));
        completed2.setGuests(2);
        completed2.setUnitPrice(s3a.getPrice());
        completed2.setTotalAmount(s3a.getPrice().multiply(BigDecimal.valueOf(2)));
        completed2.setSpecialRequests("High floor sea-view deck preferred.");
        completed2.setStatus(BookingStatus.COMPLETED);
        completed2.setOwnerNote("Hope you enjoyed the sunset at Om Beach!");
        bookingRepository.save(completed2);

        // Upcoming pending booking
        Booking pending = new Booking();
        pending.setBookingReference("KTP-DEMO1003");
        pending.setTourist(tourist);
        pending.setBusiness(b1);
        pending.setService(s1a);
        pending.setBookingDate(LocalDate.now().plusDays(12));
        pending.setGuests(3);
        pending.setUnitPrice(s1a.getPrice());
        pending.setTotalAmount(s1a.getPrice().multiply(BigDecimal.valueOf(3)));
        pending.setSpecialRequests("Vegetarian dinner for 3 guests.");
        pending.setStatus(BookingStatus.PENDING);
        bookingRepository.save(pending);

        // Favorite
        Favorite fav = new Favorite();
        fav.setTourist(tourist);
        fav.setBusiness(b2);
        favoriteRepository.save(fav);

        // Notifications
        Notification n1 = new Notification();
        n1.setUser(admin);
        n1.setTitle("Business Pending Approval");
        n1.setMessage("Malpe Backwater Houseboats (Udupi) is waiting for administrator verification.");
        n1.setType(NotificationType.APPROVAL);
        n1.setLinkUrl("/admin-dashboard.html");
        notificationRepository.save(n1);

        Notification n2 = new Notification();
        n2.setUser(tourist);
        n2.setTitle("Review Your Stay");
        n2.setMessage("Your stay at Om Cliff Coastal Retreat is completed. Share your experience with fellow travellers!");
        n2.setType(NotificationType.REVIEW);
        n2.setLinkUrl("/bookings.html");
        notificationRepository.save(n2);
    }

    private Destination findDest(String name) {
        return destinationRepository.search(name, null, null, "Karnataka").stream()
                .filter(d -> d.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow();
    }

    private Business saveBusiness(String name, User owner, BusinessCategory cat, Destination dest,
                                  String desc, String addr, String phone, String email,
                                  BigDecimal price, String unit, ApprovalStatus status, boolean featured, String imgUrl) {
        Business b = new Business();
        b.setName(name);
        b.setOwner(owner);
        b.setCategory(cat);
        b.setDestination(dest);
        b.setDescription(desc);
        b.setAddress(addr);
        b.setContactNumber(phone);
        b.setEmail(email);
        b.setBasePrice(price);
        b.setPriceUnit(unit);
        b.setApprovalStatus(status);
        b.setFeatured(featured);
        Business saved = businessRepository.save(b);

        BusinessImage img = new BusinessImage();
        img.setBusiness(saved);
        img.setImageUrl(imgUrl);
        img.setAltText(name);
        img.setPrimaryImage(true);
        img.setSortOrder(0);
        imageRepository.save(img);

        return saved;
    }

    private ServiceItem saveService(Business b, String name, String desc, BigDecimal price, String unit, String duration, int capacity) {
        ServiceItem s = new ServiceItem();
        s.setBusiness(b);
        s.setName(name);
        s.setDescription(desc);
        s.setPrice(price);
        s.setPriceUnit(unit);
        s.setDuration(duration);
        s.setMaxCapacity(capacity);
        s.setAvailable(true);
        return serviceRepository.save(s);
    }
}
