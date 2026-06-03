package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.MarketplaceDao
import com.example.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Database(
    entities = [
        User::class,
        Service::class,
        AvailabilitySlot::class,
        Booking::class,
        MarketplaceTransaction::class,
        Review::class,
        UserNotification::class
    ],
    version = 5,
    exportSchema = false
)
abstract class MarketplaceDatabase : RoomDatabase() {
    abstract fun marketplaceDao(): MarketplaceDao

    companion object {
        @Volatile
        private var INSTANCE: MarketplaceDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): MarketplaceDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MarketplaceDatabase::class.java,
                    "service_marketplace_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun checkAndSeedDatabase(database: MarketplaceDatabase) {
            val dao = database.marketplaceDao()
            val users = try {
                dao.getAllUsersFlow().first()
            } catch (e: Exception) {
                emptyList()
            }
            if (users.isEmpty()) {
                populateDatabase(dao)
            }
        }

        suspend fun populateDatabase(dao: MarketplaceDao) {
            // Seed Users
            val customerId = dao.insertUser(
                User(
                    name = "Aarav Sharma",
                    email = "aarav@demo.com",
                    role = "CUSTOMER",
                    avatarColorHex = "#E65100", // Divine Saffron
                    balance = 1500.00
                )
            )

            val provider1Id = dao.insertUser(
                User(
                    name = "Pandit Shrinivas Shastri",
                    email = "shrinivas@shastri.com",
                    role = "PROVIDER",
                    avatarColorHex = "#FF5722", // Vermillion
                    rating = 4.9,
                    earnings = 450.0,
                    isApproved = true,
                    biography = "Eminent Yajurveda and Astrological practitioner with 25+ years of experience conducting major Pujas, Havans, and holy rituals with strict phonetic precision.",
                    portfolio = "Conducted over 500+ Griha Pravesh ceremonies, sacred Vedic weddings, and corporate blessings across metropolitan regions.",
                    serviceArea = "South Mumbai, Bandra, Cuffe Parade, and Online Video"
                )
            )

            val provider2Id = dao.insertUser(
                User(
                    name = "Acharya Dev Dutt Vyas",
                    email = "devdutt@acharya.com",
                    role = "PROVIDER",
                    avatarColorHex = "#FF9800", // Marigold Orange
                    rating = 4.8,
                    earnings = 300.0,
                    isApproved = true,
                    biography = "Vedic scholar specializing in Chandi Path, Rudrabhishek Pujas, and ancestor ceremonies with serene spiritual guidance.",
                    portfolio = "Successfully performed 300+ Rudrabhishek recitations and elaborate Chandi Havans at leading heritage temples.",
                    serviceArea = "Thane, Nerul, Navi Mumbai, and Online recitations"
                )
            )

            val provider3Id = dao.insertUser(
                User(
                    name = "Pandit Hari Prasad Dwivedi",
                    email = "hariprasad@dwivedi.com",
                    role = "PROVIDER",
                    avatarColorHex = "#FFC107", // Holy Turmeric Yellow
                    rating = 4.9,
                    earnings = 250.0,
                    isApproved = true,
                    biography = "Traditional Reciter of Srimad Bhagavad Gita and Ramayana. Focuses on peaceful recitation, family harmony, and shloka chanting.",
                    portfolio = "Directed 150+ Gita recitals, Satyanarayan Pujas, and children's shloka recitation classes.",
                    serviceArea = "Pune City, Shivaji Nagar, and Online Video classes"
                )
            )

            val provider4Id = dao.insertUser(
                User(
                    name = "Shastri Manoj Kulkarni",
                    email = "manoj@shastri.com",
                    role = "PROVIDER",
                    avatarColorHex = "#D32F2F", // Sacred Red
                    rating = 4.7,
                    earnings = 180.0,
                    isApproved = true,
                    biography = "Experienced Priest performing Vastu Shanti Pujas, Navgrah Shanti, and marriage matchmaking consultations.",
                    portfolio = "Conducted over 200+ Vastu blessings, business inaugurations, and customized birth-chart readings.",
                    serviceArea = "Dadar, Kurla, Kalyan, and Online Consultations"
                )
            )

            // Seed Super Admin
            dao.insertUser(
                User(
                    name = "Dharma Admin Desk",
                    email = "admin@dharma.com",
                    role = "ADMIN",
                    avatarColorHex = "#4A148C" // Sacred Purple
                )
            )

            // Seed Services
            val svc1 = dao.insertService(
                Service(
                    providerId = provider1Id,
                    providerName = "Pandit Shrinivas Shastri",
                    name = "Maha Ganapati Havan & Grah Pravesh",
                    category = "Havan",
                    description = "Vedic home sanctification with complete Ganapati Havan, Vastu Shanti, and Navagraha Purification to eradicate negative blockages and usher in abundance and health.",
                    price = 151.0,
                    durationMinutes = 180,
                    rating = 4.9,
                    reviewCount = 42,
                    iconName = "Home"
                )
            )

            val svc2 = dao.insertService(
                Service(
                    providerId = provider1Id,
                    providerName = "Pandit Shrinivas Shastri",
                    name = "Vedic Vivah / Lagan Vidhi Sanskar",
                    category = "Lagan Vidhi",
                    description = "Comprehensive traditional marriage ritual complete with Saptapadi, Kanyadaan, Agni Parikrama, and meticulous chanting of authentic Sanskrit marriage mantras.",
                    price = 351.0,
                    durationMinutes = 240,
                    rating = 4.9,
                    reviewCount = 29,
                    iconName = "Favorite"
                )
            )

            val svc3 = dao.insertService(
                Service(
                    providerId = provider2Id,
                    providerName = "Acharya Dev Dutt Vyas",
                    name = "Sri Satyanarayan Katha & Puja",
                    category = "Sanskar",
                    description = "Vedic Kalash Sthapana, standard Pooja of Lord Vishnu, standard recitation of the 5-chapter holy Katha, and sacred Aarti. Ideal for monthly peace & harmony.",
                    price = 75.0,
                    durationMinutes = 120,
                    rating = 4.8,
                    reviewCount = 56,
                    iconName = "MenuBook"
                )
            )

            val svc4 = dao.insertService(
                Service(
                    providerId = provider2Id,
                    providerName = "Acharya Dev Dutt Vyas",
                    name = "Rudrabhishek Puja & Shiv Aradhana",
                    category = "Festival",
                    description = "A powerful, sacred liquid abhishekam to Lord Shiva Lingam with Ekadasa Dravyas (such as milk, gangajal, honey, cane juice, chandan) while chanting Vedic Sri Rudram.",
                    price = 121.0,
                    durationMinutes = 120,
                    rating = 4.8,
                    reviewCount = 31,
                    iconName = "WaterDrop"
                )
            )

            val svc5 = dao.insertService(
                Service(
                    providerId = provider3Id,
                    providerName = "Pandit Hari Prasad Dwivedi",
                    name = "Maha Sundarkand Path & Bhajans",
                    category = "Sanskar",
                    description = "Complete, devotional rendition of Ramayana's Sunderkand chapter to receive Lord Hanuman's protection, fill your home with absolute courage, strength, and ward off ailments.",
                    price = 101.0,
                    durationMinutes = 150,
                    rating = 4.9,
                    reviewCount = 38,
                    iconName = "SelfImprovement"
                )
            )

            val svc6 = dao.insertService(
                Service(
                    providerId = provider4Id,
                    providerName = "Shastri Manoj Kulkarni",
                    name = "Vastu Shanti & Navagraha Dosha Shanti",
                    category = "Havan",
                    description = "Personalized Vedic astrological remedy puja to harmonize directional energy in home/shop and appease malicious planetary placements (Shani, Rahu, Ketu, Mangal).",
                    price = 180.0,
                    durationMinutes = 150,
                    rating = 4.7,
                    reviewCount = 22,
                    iconName = "Star"
                )
            )

            // Seed Booking Dates: Today and Next 4 Days
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val cal = Calendar.getInstance()
            val dates = mutableListOf<String>()
            for (i in 0..4) {
                dates.add(sdf.format(cal.time))
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }

            // Seed Availability Slots
            val providers = listOf(
                Pair(provider1Id, "Pandit Shrinivas Shastri"),
                Pair(provider2Id, "Acharya Dev Dutt Vyas"),
                Pair(provider3Id, "Pandit Hari Prasad Dwivedi"),
                Pair(provider4Id, "Shastri Manoj Kulkarni")
            )

            val times = listOf("09:00 AM", "11:00 AM", "01:00 PM", "03:00 PM", "05:00 PM")

            for (prov in providers) {
                for (dateStr in dates) {
                    for ((index, t) in times.withIndex()) {
                        // Mark a couple of slots as booked initially to create historical realism
                        val initiallyBooked = (prov.first == provider1Id && index == 0) || (prov.first == provider2Id && index == 1)
                        dao.insertSlot(
                            AvailabilitySlot(
                                providerId = prov.first,
                                providerName = prov.second,
                                dateString = dateStr,
                                timeString = t,
                                isBooked = initiallyBooked
                            )
                        )
                    }
                }
            }

            // Seed historical real bookings and transactions
            // Booking 1 (completed, paid)
            val b1Id = dao.insertBooking(
                Booking(
                    serviceId = svc1,
                    serviceName = "Maha Ganapati Havan & Grah Pravesh",
                    category = "Havan",
                    customerId = customerId,
                    customerName = "Aarav Sharma",
                    providerId = provider1Id,
                    providerName = "Pandit Shrinivas Shastri",
                    bookingDate = dates[0],
                    bookingTime = times[0],
                    totalPrice = 151.0,
                    status = "COMPLETED",
                    paymentStatus = "PAID",
                    paymentId = "PAY-PUJA-SEED1",
                    createdAt = System.currentTimeMillis() - 86400000 * 2 // 2 days ago
                )
            )
            dao.insertTransaction(
                MarketplaceTransaction(
                    bookingId = b1Id,
                    serviceName = "Maha Ganapati Havan & Grah Pravesh",
                    amount = 151.0,
                    paymentId = "PAY-PUJA-SEED1",
                    status = "SUCCESS"
                )
            )

            // Booking 2 (completed, paid)
            val b2Id = dao.insertBooking(
                Booking(
                    serviceId = svc3,
                    serviceName = "Sri Satyanarayan Katha & Puja",
                    category = "Sanskar",
                    customerId = customerId,
                    customerName = "Aarav Sharma",
                    providerId = provider2Id,
                    providerName = "Acharya Dev Dutt Vyas",
                    bookingDate = dates[0],
                    bookingTime = times[1],
                    totalPrice = 75.0,
                    status = "COMPLETED",
                    paymentStatus = "PAID",
                    paymentId = "PAY-PUJA-SEED2",
                    createdAt = System.currentTimeMillis() - 86400000 * 1 // 1 day ago
                )
            )
            dao.insertTransaction(
                MarketplaceTransaction(
                    bookingId = b2Id,
                    serviceName = "Sri Satyanarayan Katha & Puja",
                    amount = 75.0,
                    paymentId = "PAY-PUJA-SEED2",
                    status = "SUCCESS"
                )
            )

            // Seed sample reviews to the completed historical bookings
            dao.insertReview(
                Review(
                    bookingId = b1Id,
                    serviceId = svc1,
                    customerId = customerId,
                    customerName = "Aarav Sharma",
                    providerId = provider1Id,
                    rating = 5,
                    comment = "Absolutely divine Grah Pravesh ceremony! Pandit Shrinivas ji chanted the exact Vedic hymns beautifully."
                )
            )

            dao.insertReview(
                Review(
                    bookingId = b2Id,
                    serviceId = svc3,
                    customerId = customerId,
                    customerName = "Aarav Sharma",
                    providerId = provider2Id,
                    rating = 4,
                    comment = "Acharya Dev Dutt ji narrated standard Katha extremely well. Highly recommended."
                )
            )
        }
    }
}
