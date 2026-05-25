package com.example.data.dao

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE uid = :uid")
    suspend fun getUserById(uid: String): User?

    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Query("UPDATE users SET points = points + :addPoints WHERE uid = :uid")
    suspend fun addPointsToUser(uid: String, addPoints: Int)
}

@Dao
interface FoodListingDao {
    @Query("SELECT * FROM food_listings ORDER BY createdAt DESC")
    fun getAllFoodListings(): Flow<List<FoodListing>>

    @Query("SELECT * FROM food_listings WHERE foodId = :foodId")
    suspend fun getFoodListingById(foodId: String): FoodListing?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodListing(listing: FoodListing)

    @Update
    suspend fun updateFoodListing(listing: FoodListing)

    @Query("UPDATE food_listings SET status = :status WHERE foodId = :foodId")
    suspend fun updateStatus(foodId: String, status: String)
}

@Dao
interface ClaimDao {
    @Query("SELECT * FROM claims ORDER BY createdAt DESC")
    fun getAllClaims(): Flow<List<Claim>>

    @Query("SELECT * FROM claims WHERE claimId = :claimId")
    suspend fun getClaimById(claimId: String): Claim?

    @Query("SELECT * FROM claims WHERE volunteerId = :volunteerId")
    fun getClaimsForVolunteer(volunteerId: String): Flow<List<Claim>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClaim(claim: Claim)

    @Update
    suspend fun updateClaim(claim: Claim)
}

@Dao
interface EmergencyRequestDao {
    @Query("SELECT * FROM emergency_requests ORDER BY createdAt DESC")
    fun getAllEmergencyRequests(): Flow<List<EmergencyRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmergencyRequest(request: EmergencyRequest)

    @Query("UPDATE emergency_requests SET status = :status WHERE requestId = :requestId")
    suspend fun updateStatus(requestId: String, status: String)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    fun getAllNotifications(): Flow<List<AppNotification>>

    @Query("SELECT * FROM notifications WHERE userId = :userId OR userId = '' ORDER BY createdAt DESC")
    fun getNotificationsForUser(userId: String): Flow<List<AppNotification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: AppNotification)
}

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getChatMessages(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage)

    @Query("DELETE FROM chat_messages")
    suspend fun clearChat()
}
