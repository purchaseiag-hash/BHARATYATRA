package com.example.data

import com.example.model.BookingCategory
import com.example.model.CatalogItem
import com.example.model.DiningSpot
import com.example.model.DiningTier

object IndiaCatalogData {

    val cities: List<String> = listOf(
        "All India",
        "Jaipur",
        "Varanasi",
        "Bhubaneswar",
        "Delhi",
        "Mumbai",
        "Bengaluru",
        "Kolkata",
        "Kochi"
    )

    val catalogItems: List<CatalogItem> = listOf(
        // Trains
        CatalogItem(
            id = "train_vande_jaipur",
            category = BookingCategory.TRAIN,
            title = "Vande Bharat Express (20977)",
            subtitle = "Delhi Cantt -> Jaipur Jn • AC Chair Car",
            city = "Jaipur",
            scheduleLabel = "Daily • 06:40 AM (4h 20m)",
            priceInr = 1085,
            rating = "4.8",
            badge = "Fastest Rail"
        ),
        CatalogItem(
            id = "train_vande_kashi",
            category = BookingCategory.TRAIN,
            title = "Vande Bharat Express (22436)",
            subtitle = "New Delhi -> Varanasi Jn • Chair Car",
            city = "Varanasi",
            scheduleLabel = "Ex-Thu • 06:00 AM (8h 00m)",
            priceInr = 1750,
            rating = "4.9",
            badge = "IRCTC Popular"
        ),
        CatalogItem(
            id = "train_konark_puri",
            category = BookingCategory.TRAIN,
            title = "Vande Bharat Howrah-Puri (22895)",
            subtitle = "Kolkata -> Bhubaneswar -> Puri • CC",
            city = "Bhubaneswar",
            scheduleLabel = "Daily • 06:10 AM (5h 15m)",
            priceInr = 1430,
            rating = "4.7",
            badge = "Coastal Express"
        ),
        CatalogItem(
            id = "train_shatabdi_blr",
            category = BookingCategory.TRAIN,
            title = "Mysuru Shatabdi (12007)",
            subtitle = "Chennai Central -> Bengaluru -> Mysuru",
            city = "Bengaluru",
            scheduleLabel = "Ex-Wed • 06:00 AM (4h 50m)",
            priceInr = 990,
            rating = "4.6",
            badge = "Value Saver"
        ),

        // Domestic Flights
        CatalogItem(
            id = "flight_indigo_del_bom",
            category = BookingCategory.FLIGHT,
            title = "IndiGo 6E-204 Non-Stop",
            subtitle = "Delhi (DEL) -> Mumbai (BOM) • Saver Fare",
            city = "Mumbai",
            scheduleLabel = "09:15 AM -> 11:25 AM",
            priceInr = 4599,
            rating = "4.5",
            badge = "Non-Stop"
        ),
        CatalogItem(
            id = "flight_akasa_bom_cok",
            category = BookingCategory.FLIGHT,
            title = "Akasa Air QP-1352",
            subtitle = "Mumbai (BOM) -> Kochi (COK) • Economy",
            city = "Kochi",
            scheduleLabel = "01:40 PM -> 03:35 PM",
            priceInr = 3890,
            rating = "4.7",
            badge = "Lowest Fare"
        ),
        CatalogItem(
            id = "flight_airindia_del_bbi",
            category = BookingCategory.FLIGHT,
            title = "Air India AI-473",
            subtitle = "Delhi (DEL) -> Bhubaneswar (BBI) • Cabin Bag + 15kg",
            city = "Bhubaneswar",
            scheduleLabel = "10:30 AM -> 12:40 PM",
            priceInr = 4950,
            rating = "4.4",
            badge = "Includes Meal"
        ),

        // Hotels
        CatalogItem(
            id = "hotel_jaipur_haveli",
            category = BookingCategory.HOTEL,
            title = "Zostel Heritage Haveli Stay",
            subtitle = "MI Road, Jaipur • Private AC Room + Breakfast",
            city = "Jaipur",
            scheduleLabel = "Check-in 12:00 PM • Free Cancel",
            priceInr = 2450,
            rating = "4.7",
            badge = "Budget Heritage"
        ),
        CatalogItem(
            id = "hotel_varanasi_ghat",
            category = BookingCategory.HOTEL,
            title = "Kashi Riverside Boutique Inn",
            subtitle = "Assi Ghat Walk, Varanasi • Ganga View",
            city = "Varanasi",
            scheduleLabel = "Check-in 01:00 PM • Breakfast Included",
            priceInr = 3200,
            rating = "4.8",
            badge = "Ghat View"
        ),
        CatalogItem(
            id = "hotel_kochi_fort",
            category = BookingCategory.HOTEL,
            title = "Fort Kochi Courtyard Villa",
            subtitle = "Princess Street, Kochi • Family Suite",
            city = "Kochi",
            scheduleLabel = "Check-in 02:00 PM • Pay at Hotel",
            priceInr = 3650,
            rating = "4.8",
            badge = "Family Pick"
        ),

        // Movies (BookMyShow style)
        CatalogItem(
            id = "movie_pvr_imax_blr",
            category = BookingCategory.MOVIE,
            title = "PVR IMAX: Pushpa 2 / Pan-India Show",
            subtitle = "Forum Mall, Bengaluru • IMAX Laser 2D",
            city = "Bengaluru",
            scheduleLabel = "Today • 07:15 PM (Subtitled)",
            priceInr = 420,
            rating = "4.9",
            badge = "IMAX Laser"
        ),
        CatalogItem(
            id = "movie_inox_jaipur",
            category = BookingCategory.MOVIE,
            title = "INOX GT Central: Regional & Hindi Premiere",
            subtitle = "Malviya Nagar, Jaipur • Dolby Atmos",
            city = "Jaipur",
            scheduleLabel = "Today • 06:30 PM • Recliner Row",
            priceInr = 290,
            rating = "4.6",
            badge = "Dolby Atmos"
        ),
        CatalogItem(
            id = "movie_kolkata_nandan",
            category = BookingCategory.MOVIE,
            title = "South City INOX: Bengali Cinema Showcase",
            subtitle = "Prince Anwar Shah Rd, Kolkata • Screen 2",
            city = "Kolkata",
            scheduleLabel = "Today • 05:45 PM",
            priceInr = 260,
            rating = "4.7",
            badge = "Bestseller"
        ),

        // Live Events
        CatalogItem(
            id = "event_mumbai_concert",
            category = BookingCategory.EVENT,
            title = "Indian Classical & Sufi Live Evening",
            subtitle = "NCPA Jamshed Bhabha Theatre, Mumbai • Silver Zone",
            city = "Mumbai",
            scheduleLabel = "Sat • 07:00 PM",
            priceInr = 999,
            rating = "4.9",
            badge = "Live Concert"
        ),
        CatalogItem(
            id = "event_delhi_dastangoi",
            category = BookingCategory.EVENT,
            title = "Purani Dilli Heritage Walk & Qawwali",
            subtitle = "Red Fort & Jama Masjid Gate, Delhi",
            city = "Delhi",
            scheduleLabel = "Sun • 05:30 PM",
            priceInr = 650,
            rating = "4.8",
            badge = "Cultural Pass"
        ),

        // Zoo, Wildlife Safari, Museums & Heritage Parks
        CatalogItem(
            id = "attr_nandankanan_zoo",
            category = BookingCategory.ATTRACTION,
            title = "Nandankanan Zoological Park & White Tiger Safari",
            subtitle = "Bhubaneswar, Odisha • Entry + Bus Safari Combo",
            city = "Bhubaneswar",
            scheduleLabel = "09:00 AM - 04:30 PM • Instant QR",
            priceInr = 250,
            rating = "4.8",
            badge = "Zoo + Safari"
        ),
        CatalogItem(
            id = "attr_ranthambore_safari",
            category = BookingCategory.ATTRACTION,
            title = "Ranthambore National Park Canter Safari",
            subtitle = "Zone 1-5 Wildlife Permit • Jaipur Circuit",
            city = "Jaipur",
            scheduleLabel = "06:30 AM Morning Slot • Official Permit",
            priceInr = 1650,
            rating = "4.9",
            badge = "Wildlife Permit"
        ),
        CatalogItem(
            id = "attr_amber_fort_pass",
            category = BookingCategory.ATTRACTION,
            title = "Amber Fort & Nahargarh Heritage Combo Pass",
            subtitle = "Jaipur, Rajasthan • Skip-the-Line Entry",
            city = "Jaipur",
            scheduleLabel = "08:00 AM - 05:30 PM",
            priceInr = 200,
            rating = "4.8",
            badge = "Heritage Pass"
        ),
        CatalogItem(
            id = "attr_victoria_museum",
            category = BookingCategory.ATTRACTION,
            title = "Victoria Memorial Museum & Gardens Pass",
            subtitle = "Maidan, Kolkata • Gallery + Light Show",
            city = "Kolkata",
            scheduleLabel = "10:00 AM - 06:00 PM",
            priceInr = 150,
            rating = "4.7",
            badge = "Museum"
        ),
        CatalogItem(
            id = "attr_national_museum_del",
            category = BookingCategory.ATTRACTION,
            title = "National Museum & Qutub Minar Heritage Pass",
            subtitle = "Janpath, New Delhi • Audio Guide Included",
            city = "Delhi",
            scheduleLabel = "10:00 AM - 05:30 PM",
            priceInr = 180,
            rating = "4.7",
            badge = "Monument Combo"
        )
    )

    val diningSpots: List<DiningSpot> = listOf(
        // Street Food / Budget Dhaba
        DiningSpot(
            id = "food_jaipur_pyaaz_kachori",
            name = "Rawat Mishthan Bhandar Street Counter",
            city = "Jaipur",
            cuisine = "Rajasthani Street Food",
            signatureDish = "Pyaaz Kachori, Mirchi Vada & Kulhad Lassi",
            tier = DiningTier.BUDGET_STREET,
            avgCostForTwoInr = 180,
            rating = 4.8,
            routeNote = "400m from Jaipur Junction Railway Station"
        ),
        DiningSpot(
            id = "food_varanasi_kashi_chaat",
            name = "Kashi Chaat Bhandar",
            city = "Varanasi",
            cuisine = "Banarasi Street Chaat",
            signatureDish = "Tamatar Chaat, Palak Patta & Malaiyo",
            tier = DiningTier.BUDGET_STREET,
            avgCostForTwoInr = 200,
            rating = 4.9,
            routeNote = "On Godowlia-Dashashwamedh Ghat walk"
        ),
        DiningSpot(
            id = "food_bhubaneswar_dahibara",
            name = "Cuttackia Dahibara Aloodum Corner",
            city = "Bhubaneswar",
            cuisine = "Odia Street Classic",
            signatureDish = "Dahibara Aloodum, Ghuguni & Chhena Poda",
            tier = DiningTier.BUDGET_STREET,
            avgCostForTwoInr = 140,
            rating = 4.8,
            routeNote = "En route to Nandankanan Zoo Highway"
        ),
        DiningSpot(
            id = "food_delhi_paranthe",
            name = "Old Delhi Paranthe Wali Gali",
            city = "Delhi",
            cuisine = "Mughlai & North Street",
            signatureDish = "Stuffed Aloo-Paneer Paratha & Jalebi",
            tier = DiningTier.BUDGET_STREET,
            avgCostForTwoInr = 240,
            rating = 4.6,
            routeNote = "Near Chandni Chowk Metro Gate 5"
        ),

        // Casual Family Restaurants
        DiningSpot(
            id = "food_bhubaneswar_dalma",
            name = "Dalma Authentic Odia Kitchen",
            city = "Bhubaneswar",
            cuisine = "Traditional Odia Family Dining",
            signatureDish = "Kansa Thali with Dalma, Pakhala & Saga",
            tier = DiningTier.CASUAL_FAMILY,
            avgCostForTwoInr = 650,
            rating = 4.7,
            routeNote = "Madhusudan Nagar, 10 min from station"
        ),
        DiningSpot(
            id = "food_bengaluru_mtr",
            name = "MTR 1924 Heritage Tiffin Room",
            city = "Bengaluru",
            cuisine = "South Indian Heritage",
            signatureDish = "Rava Idli, Masala Dosa & Filter Kaapi",
            tier = DiningTier.CASUAL_FAMILY,
            avgCostForTwoInr = 520,
            rating = 4.8,
            routeNote = "Lalbagh Road, opposite Botanical Garden"
        ),
        DiningSpot(
            id = "food_jaipur_spice_court",
            name = "Spice Court Courtyard Family Dining",
            city = "Jaipur",
            cuisine = "Rajasthani & North Indian",
            signatureDish = "Dal Baati Churma & Ker Sangri Thali",
            tier = DiningTier.CASUAL_FAMILY,
            avgCostForTwoInr = 850,
            rating = 4.6,
            routeNote = "Civil Lines, near metro corridor"
        ),
        DiningSpot(
            id = "food_kochi_kashi_cafe",
            name = "Kashi Art & Coastal Kitchen",
            city = "Kochi",
            cuisine = "Kerala Coastal",
            signatureDish = "Appam with Vegetable Stew & Malabar Biryani",
            tier = DiningTier.CASUAL_FAMILY,
            avgCostForTwoInr = 780,
            rating = 4.7,
            routeNote = "Burger Street, Fort Kochi walk"
        ),

        // Premium Fine Dining
        DiningSpot(
            id = "food_jaipur_suvarna",
            name = "Suvarna Mahal Palace Dining",
            city = "Jaipur",
            cuisine = "Royal Rajasthani Fine Dining",
            signatureDish = "Royal Mewar Tasting Menu & Saffron Kheer",
            tier = DiningTier.PREMIUM_FINE,
            avgCostForTwoInr = 3800,
            rating = 4.9,
            routeNote = "Bhawani Singh Road Heritage Wing"
        ),
        DiningSpot(
            id = "food_kolkata_ballygunge",
            name = "6 Ballygunge Place Heritage",
            city = "Kolkata",
            cuisine = "Royal Bengali Fine Dining",
            signatureDish = "Daab Chingri, Kosha & Baked Mihidana",
            tier = DiningTier.PREMIUM_FINE,
            avgCostForTwoInr = 2200,
            rating = 4.8,
            routeNote = "Ballygunge Place, 15 min from Victoria Memorial"
        ),
        DiningSpot(
            id = "food_mumbai_peshawri",
            name = "Khyber Heritage Fine Dining",
            city = "Mumbai",
            cuisine = "Frontier & Mughlai Fine Dining",
            signatureDish = "Tandoori Platter & Slow-Simmered Dal",
            tier = DiningTier.PREMIUM_FINE,
            avgCostForTwoInr = 3200,
            rating = 4.8,
            routeNote = "Kala Ghoda Art Precinct, Fort"
        )
    )
}
