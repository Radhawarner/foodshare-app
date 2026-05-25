package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.*
import com.example.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        User::class,
        FoodListing::class,
        Claim::class,
        EmergencyRequest::class,
        AppNotification::class,
        ChatMessage::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun foodListingDao(): FoodListingDao
    abstract fun claimDao(): ClaimDao
    abstract fun emergencyRequestDao(): EmergencyRequestDao
    abstract fun notificationDao(): NotificationDao
    abstract fun chatMessageDao(): ChatMessageDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "foodshare_database"
                )
                    .addCallback(AppDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(
                        database.userDao(),
                        database.foodListingDao(),
                        database.claimDao(),
                        database.emergencyRequestDao(),
                        database.notificationDao(),
                        database.chatMessageDao()
                    )
                }
            }
        }

        suspend fun populateDatabase(
            userDao: UserDao,
            foodListingDao: FoodListingDao,
            claimDao: ClaimDao,
            emergencyRequestDao: EmergencyRequestDao,
            notificationDao: NotificationDao,
            chatMessageDao: ChatMessageDao
        ) {
            // Seed Users
            val hotelUser = User(
                uid = "donor_royal",
                name = "Hotel Royal Plaza",
                email = "royal@plaza.com",
                phone = "+1 555-0192",
                role = "Donor",
                points = 1250, // Gold Donor Badge
                profileImage = "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=150"
            )
            val ngoUser = User(
                uid = "ngo_hope",
                name = "Hope Shelter (NGO)",
                email = "hope@shelter.org",
                phone = "+1 555-3810",
                role = "Receiver",
                points = 600, // NGO badge
                profileImage = "https://images.unsplash.com/photo-1488521787991-ed7bbaae773c?w=150"
            )
            val volunteerUser = User(
                uid = "vol_john",
                name = "John Doe (Volunteer)",
                email = "john@foodshare.org",
                phone = "+1 555-9018",
                role = "Volunteer",
                points = 850, // Silver Volunteer / Star Status
                profileImage = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150"
            )
            val adminUser = User(
                uid = "admin_main",
                name = "FoodShare Principal Admin",
                email = "admin@foodshare.org",
                phone = "+1 555-2244",
                role = "Admin",
                points = 9999,
                profileImage = "https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=150"
            )

            userDao.insertUser(hotelUser)
            userDao.insertUser(ngoUser)
            userDao.insertUser(volunteerUser)
            userDao.insertUser(adminUser)

            // Seed Food Listings
            val currentTime = System.currentTimeMillis()
            val list1 = FoodListing(
                foodId = "food_1",
                donorId = "donor_royal",
                donorName = "Hotel Royal Plaza",
                foodName = "Paneer Butter Masala & Naan",
                description = "Freshly prepared premium paneer curry with soft butter naans from our lunch buffet. Sealed and kept hot.",
                quantity = "30 Meals",
                foodType = "Veg",
                cookedTime = "2 hours ago",
                expiryTime = "in 4 hours",
                latitude = 13.0827, // Chennai Coordinates
                longitude = 80.2707,
                pickupAddress = "126, Anna Salai, Chennai",
                contactNumber = "+1 555-0192",
                status = "Available",
                safetyScore = 94,
                freshnessEstimate = "Excellent (Sealed Hot)",
                distributionRec = "Distribute to local shelters immediately.",
                rescueTimerEnd = currentTime + (4 * 60 * 60 * 1000) // 4 hours from now
            )

            val list2 = FoodListing(
                foodId = "food_2",
                donorId = "donor_royal",
                donorName = "Hotel Royal Plaza",
                foodName = "Saffron Vegetable Biryani",
                description = "Extremely healthy and pure vegetable biryani with raita. Kept clean in catering containers.",
                quantity = "50 Meals",
                foodType = "Veg",
                cookedTime = "3 hours ago",
                expiryTime = "in 2 hours",
                latitude = 13.0620,
                longitude = 80.2500,
                pickupAddress = "Hotel Royal Plaza Lobby, Egmore",
                contactNumber = "+1 555-0192",
                status = "Claimed",
                safetyScore = 89,
                freshnessEstimate = "Safe to Eat (Heated)",
                distributionRec = "Distribute to individual households.",
                rescueTimerEnd = currentTime + (2 * 60 * 60 * 1000)
            )

            val list3 = FoodListing(
                foodId = "food_3",
                donorId = "catering_salim",
                donorName = "Salim Catering Services",
                foodName = "Chicken Biryani & Egg",
                description = "Delicious, high quality non-vegetarian biryani. Kept in sealed airtight packages.",
                quantity = "15 Packs",
                foodType = "Non-Veg",
                cookedTime = "1 hour ago",
                expiryTime = "in 5 hours",
                latitude = 13.0400,
                longitude = 80.2100,
                pickupAddress = "Steward Stand, T. Nagar, Chennai",
                contactNumber = "+1 555-4019",
                status = "Available",
                safetyScore = 91,
                freshnessEstimate = "Excellent",
                distributionRec = "Distribute with cold-pack support.",
                rescueTimerEnd = currentTime + (5 * 60 * 60 * 1000)
            )

            val list4 = FoodListing(
                foodId = "food_4",
                donorId = "house_maria",
                donorName = "Maria's Kitchen",
                foodName = "Mixed Club Sandwiches",
                description = "Assorted vegetable, cheese, and egg fresh club sandwiches in cardboard boxes.",
                quantity = "12 Packs",
                foodType = "Veg",
                cookedTime = "12 hours ago",
                expiryTime = "Expired",
                latitude = 13.0900,
                longitude = 80.2300,
                pickupAddress = "Nungambakkam High Rd",
                contactNumber = "+1 555-7722",
                status = "Expired",
                safetyScore = 40,
                freshnessEstimate = "Expired / Stale",
                distributionRec = "Discard immediately. Do not distribute.",
                rescueTimerEnd = currentTime - 3600000
            )

            foodListingDao.insertFoodListing(list1)
            foodListingDao.insertFoodListing(list2)
            foodListingDao.insertFoodListing(list3)
            foodListingDao.insertFoodListing(list4)

            // Seed Claims
            val claim1 = Claim(
                claimId = "claim_1",
                foodId = "food_2",
                receiverId = "ngo_hope",
                receiverName = "Hope Shelter (NGO)",
                volunteerId = "vol_john",
                volunteerName = "John Doe (Volunteer)",
                status = "Claimed",
                verificationQrCode = "FSH-QR-77291-HOPE"
            )
            claimDao.insertClaim(claim1)

            // Seed Emergency Requests
            val emg1 = EmergencyRequest(
                requestId = "emg_1",
                userId = "ngo_hope",
                requesterName = "Hope Shelter (NGO)",
                peopleCount = 45,
                description = "Our main supply vehicle broke down. We urgently need food packets for 45 children and adult residents at our facility. Please coordinate!",
                latitude = 13.0720,
                longitude = 80.2600,
                contactNumber = "+1 555-3810",
                status = "Active"
            )
            emergencyRequestDao.insertEmergencyRequest(emg1)

            // Seed Notifications
            notificationDao.insertNotification(
                AppNotification(
                    notificationId = "notif_1",
                    userId = "",
                    title = "🔔 Emergency Request Nearby!",
                    body = "Hope Shelter (NGO) has posted an urgent request for 45 people close to Egmore, Chennai.",
                    createdAt = currentTime - 600000
                )
            )
            notificationDao.insertNotification(
                AppNotification(
                    notificationId = "notif_2",
                    userId = "vol_john",
                    title = "🚚 New Task Assigned!",
                    body = "You have been assigned to pick up 'Saffron Vegetable Biryani' from Hotel Royal Plaza and deliver it to Hope Shelter.",
                    createdAt = currentTime - 1200000
                )
            )
            notificationDao.insertNotification(
                AppNotification(
                    notificationId = "notif_3",
                    userId = "",
                    title = "🍲 New Food Donation: Chicken Biryani",
                    body = "Salim Catering Services added a fresh listing: 'Chicken Biryani & Egg' (15 Packs) in T. Nagar.",
                    createdAt = currentTime - 3600000
                )
            )

            // Seed Assistant Starter
            chatMessageDao.insertMessage(
                ChatMessage(
                    text = "Welcome to FoodShare Help Desk! 🍎 I can guide you on key safety measures, help you map nearby excess food donations, plan delivery tracking as a volunteer, or answer coordinate questions on minimizing local food wastage.",
                    isUser = false
                )
            )
        }
    }
}
