package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val uid: String,
    val name: String,
    val email: String,
    val phone: String,
    val role: String, // "Donor", "Receiver", "Volunteer", "Admin"
    val profileImage: String = "",
    val points: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "food_listings")
data class FoodListing(
    @PrimaryKey val foodId: String,
    val donorId: String,
    val donorName: String,
    val foodName: String,
    val description: String,
    val quantity: String,
    val foodType: String, // "Veg", "Non-Veg"
    val images: String = "",
    val cookedTime: String,
    val expiryTime: String,
    val latitude: Double,
    val longitude: Double,
    val pickupAddress: String,
    val contactNumber: String,
    val status: String, // "Available", "Claimed", "Picked Up", "Delivered", "Expired"
    val safetyScore: Int = 90,
    val freshnessEstimate: String = "Good",
    val distributionRec: String = "Distribute within 4 hours",
    val rescueTimerEnd: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "claims")
data class Claim(
    @PrimaryKey val claimId: String,
    val foodId: String,
    val receiverId: String,
    val receiverName: String,
    val volunteerId: String = "",
    val volunteerName: String = "",
    val status: String, // "Claimed", "Picked Up", "Delivered"
    val verificationQrCode: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "emergency_requests")
data class EmergencyRequest(
    @PrimaryKey val requestId: String,
    val userId: String,
    val requesterName: String,
    val peopleCount: Int,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val contactNumber: String,
    val status: String, // "Active", "Fulfilled"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class AppNotification(
    @PrimaryKey val notificationId: String,
    val userId: String,
    val title: String,
    val body: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
