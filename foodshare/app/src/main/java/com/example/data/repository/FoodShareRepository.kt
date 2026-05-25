package com.example.data.repository

import com.example.data.dao.*
import com.example.data.model.*
import com.example.data.network.GeminiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FoodShareRepository(
    private val userDao: UserDao,
    private val foodListingDao: FoodListingDao,
    private val claimDao: ClaimDao,
    private val emergencyRequestDao: EmergencyRequestDao,
    private val notificationDao: NotificationDao,
    private val chatMessageDao: ChatMessageDao,
    private val externalScope: CoroutineScope
) {
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    init {
        externalScope.launch(Dispatchers.IO) {
            val defaultDonor = userDao.getUserById("donor_royal")
            _currentUser.value = defaultDonor
        }
    }

    suspend fun login(email: String, role: String): Boolean = withContext(Dispatchers.IO) {
        val uid = when (role) {
            "Donor" -> "donor_royal"
            "Receiver" -> "ngo_hope"
            "Volunteer" -> "vol_john"
            "Admin" -> "admin_main"
            else -> "donor_royal"
        }
        val user = userDao.getUserById(uid)
        if (user != null) {
            _currentUser.value = user
            return@withContext true
        }
        val temporaryUser = User(
            uid = uid,
            name = if (role == "Donor") "Hotel Royal Plaza" else if (role == "Receiver") "Hope Shelter (NGO)" else if (role == "Volunteer") "John Doe (Volunteer)" else "FoodShare Principal Admin",
            email = email,
            phone = "+1 555-0192",
            role = role,
            points = if (role == "Donor") 1250 else if (role == "Receiver") 600 else if (role == "Volunteer") 850 else 9999
        )
        userDao.insertUser(temporaryUser)
        _currentUser.value = temporaryUser
        return@withContext true
    }

    suspend fun register(name: String, email: String, phone: String, role: String): Boolean = withContext(Dispatchers.IO) {
        val uid = "user_" + System.currentTimeMillis()
        val defaultImg = when (role) {
            "Donor" -> "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=150"
            "Receiver" -> "https://images.unsplash.com/photo-1488521787991-ed7bbaae773c?w=150"
            "Volunteer" -> "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150"
            else -> "https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=150"
        }
        val newUser = User(
            uid = uid,
            name = name,
            email = email,
            phone = phone,
            role = role,
            profileImage = defaultImg,
            points = 200
        )
        userDao.insertUser(newUser)
        _currentUser.value = newUser
        
        createNotification(uid, "Welcome to FoodShare! 🎉", "Successfully registered as a $role. Start making a difference today!")
        true
    }

    fun logout() {
        _currentUser.value = null
    }

    fun getAllUsers(): Flow<List<User>> = userDao.getAllUsers()
    suspend fun getUserById(uid: String): User? = userDao.getUserById(uid)

    fun getAllListings(): Flow<List<FoodListing>> = foodListingDao.getAllFoodListings()
    suspend fun getListingById(id: String): FoodListing? = foodListingDao.getFoodListingById(id)

    suspend fun createListing(
        foodName: String,
        description: String,
        quantity: String,
        foodType: String,
        cookedTime: String,
        expiryHours: Int,
        pickupAddress: String,
        latitude: Double,
        longitude: Double,
        contactNumber: String
    ) = withContext(Dispatchers.IO) {
        val donor = _currentUser.value ?: return@withContext
        val foodId = "food_" + System.currentTimeMillis()
        
        val isVeg = (foodType == "Veg")
        val scoreVal = if (expiryHours > 6) {
            if (isVeg) 96 else 92
        } else if (expiryHours > 3) {
            if (isVeg) 91 else 88
        } else {
            if (isVeg) 82 else 75
        }
        val freshnessVal = when {
            scoreVal >= 92 -> "Highly Fresh (Safe to Consume)"
            scoreVal >= 85 -> "Good Condition (Reheat thoroughly)"
            else -> "Consume Immediately (Limited Shelf Life)"
        }
        val recVal = when {
            scoreVal >= 92 -> "Excellent for immediate delivery to local children's shelters."
            scoreVal >= 85 -> "Highly recommended for fast dispatch to nearby soup kitchens."
            else -> "Keep refrigerated and consume before the expiration timer expires."
        }

        val listing = FoodListing(
            foodId = foodId,
            donorId = donor.uid,
            donorName = donor.name,
            foodName = foodName,
            description = description,
            quantity = quantity,
            foodType = foodType,
            images = "",
            cookedTime = cookedTime,
            expiryTime = "in $expiryHours hours",
            latitude = latitude,
            longitude = longitude,
            pickupAddress = pickupAddress,
            contactNumber = contactNumber,
            status = "Available",
            safetyScore = scoreVal,
            freshnessEstimate = freshnessVal,
            distributionRec = recVal,
            rescueTimerEnd = System.currentTimeMillis() + (expiryHours * 60 * 60 * 1000)
        )
        
        foodListingDao.insertFoodListing(listing)
        userDao.addPointsToUser(donor.uid, 120) // add points for listing
        
        val updatedDonor = userDao.getUserById(donor.uid)
        _currentUser.value = updatedDonor

        createNotification("", "🍲 Extra Food Posted nearby!", "$foodName ($quantity) listed by ${donor.name} in $pickupAddress.")
    }

    fun getAllClaims(): Flow<List<Claim>> = claimDao.getAllClaims()
    fun getClaimsForVolunteer(volunteerId: String): Flow<List<Claim>> = claimDao.getClaimsForVolunteer(volunteerId)

    suspend fun claimFood(foodId: String) = withContext(Dispatchers.IO) {
        val receiver = _currentUser.value ?: return@withContext
        val listing = foodListingDao.getFoodListingById(foodId) ?: return@withContext
        
        foodListingDao.updateStatus(foodId, "Claimed")

        val claimId = "claim_" + System.currentTimeMillis()
        val claim = Claim(
            claimId = claimId,
            foodId = foodId,
            receiverId = receiver.uid,
            receiverName = receiver.name,
            status = "Claimed",
            verificationQrCode = "FSH-QR-${(10000..99999).random()}-${receiver.name.take(4).replace(" ", "").uppercase()}"
        )
        claimDao.insertClaim(claim)

        createNotification(listing.donorId, "📦 Your Food is Claimed!", "${receiver.name} has claimed your listing: '${listing.foodName}'.")
        createNotification("", "🚚 Delivery Route Ready!", "Volunteer pickup available: '${listing.foodName}' at ${listing.pickupAddress}.")
    }

    suspend fun assignVolunteer(claimId: String) = withContext(Dispatchers.IO) {
        val volunteer = _currentUser.value ?: return@withContext
        val claim = claimDao.getClaimById(claimId) ?: return@withContext
        val listing = foodListingDao.getFoodListingById(claim.foodId) ?: return@withContext

        val updatedClaim = claim.copy(
            volunteerId = volunteer.uid,
            volunteerName = volunteer.name,
            status = "Pickup Accepted"
        )
        claimDao.updateClaim(updatedClaim)

        createNotification(claim.receiverId, "🚚 Volunteer Dispatched!", "${volunteer.name} accepted your pickup request and is en route!")
        createNotification(listing.donorId, "🚚 Volunteer Heading Your Way!", "${volunteer.name} has accepted pickup of the claimed food.")
    }

    suspend fun markPickupComplete(claimId: String) = withContext(Dispatchers.IO) {
        val claim = claimDao.getClaimById(claimId) ?: return@withContext
        val listing = foodListingDao.getFoodListingById(claim.foodId) ?: return@withContext
        
        val updatedClaim = claim.copy(status = "Picked Up")
        claimDao.updateClaim(updatedClaim)
        foodListingDao.updateStatus(claim.foodId, "Picked Up")

        createNotification(claim.receiverId, "📦 Food Picked Up!", "Volunteer ${claim.volunteerName} has loaded the package from ${listing.donorName}.")
    }

    suspend fun markDeliveryComplete(claimId: String) = withContext(Dispatchers.IO) {
        val claim = claimDao.getClaimById(claimId) ?: return@withContext
        val listing = foodListingDao.getFoodListingById(claim.foodId) ?: return@withContext
        
        val updatedClaim = claim.copy(status = "Delivered")
        claimDao.updateClaim(updatedClaim)
        foodListingDao.updateStatus(claim.foodId, "Delivered")

        if (claim.volunteerId.isNotEmpty()) {
            userDao.addPointsToUser(claim.volunteerId, 180) // 180 Rescue Volunteer points!
        }
        userDao.addPointsToUser(claim.receiverId, 60)

        // Sync local caches
        _currentUser.value?.let { active ->
            val updatedActive = userDao.getUserById(active.uid)
            _currentUser.value = updatedActive
        }

        createNotification(listing.donorId, "🎉 Rescue Successful!", "Your donation reached ${claim.receiverName} successfully! Thank you for reducing food waste!")
        createNotification(claim.receiverId, "🍽️ Food Handover Complete!", "Volunteer delivered '${listing.foodName}' to your location.")
    }

    fun getAllEmergencyRequests(): Flow<List<EmergencyRequest>> = emergencyRequestDao.getAllEmergencyRequests()
    
    suspend fun createEmergencyRequest(
        peopleCount: Int,
        description: String,
        latitude: Double,
        longitude: Double,
        contactNumber: String
    ) = withContext(Dispatchers.IO) {
        val requester = _currentUser.value ?: return@withContext
        val id = "emg_" + System.currentTimeMillis()
        val emg = EmergencyRequest(
            requestId = id,
            userId = requester.uid,
            requesterName = requester.name,
            peopleCount = peopleCount,
            description = description,
            latitude = latitude,
            longitude = longitude,
            contactNumber = contactNumber,
            status = "Active"
        )
        emergencyRequestDao.insertEmergencyRequest(emg)

        createNotification("", "🚨 Emergency Food Needed!", "${requester.name} requested emergency food packets for $peopleCount people near your coordinates.")
    }

    suspend fun fulfillEmergency(id: String) = withContext(Dispatchers.IO) {
        emergencyRequestDao.updateStatus(id, "Fulfilled")
    }

    fun getNotificationsForUser(userId: String): Flow<List<AppNotification>> = notificationDao.getNotificationsForUser(userId)
    
    suspend fun createNotification(userId: String, title: String, body: String) = withContext(Dispatchers.IO) {
        val n = AppNotification(
            notificationId = "notif_" + System.currentTimeMillis() + "_" + (1000..9999).random(),
            userId = userId,
            title = title,
            body = body
        )
        notificationDao.insertNotification(n)
    }

    fun getChatMessages(): Flow<List<ChatMessage>> = chatMessageDao.getChatMessages()

    suspend fun sendChatMessage(text: String) = withContext(Dispatchers.IO) {
        val userMsg = ChatMessage(text = text, isUser = true)
        chatMessageDao.insertMessage(userMsg)

        val answer = "Your message content has been submitted to the local branch volunteers coordinator. We will reach back to you as soon as possible!"
        val botMsg = ChatMessage(text = answer, isUser = false)
        chatMessageDao.insertMessage(botMsg)
    }

    suspend fun clearChat() = withContext(Dispatchers.IO) {
        chatMessageDao.clearChat()
        chatMessageDao.insertMessage(ChatMessage(
            text = "Conversation cleared. Feel free to ask more queries!",
            isUser = false
        ))
    }
}
