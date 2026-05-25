package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.*
import com.example.data.repository.FoodShareRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class FoodShareViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application, viewModelScope)
    private val repository = FoodShareRepository(
        userDao = database.userDao(),
        foodListingDao = database.foodListingDao(),
        claimDao = database.claimDao(),
        emergencyRequestDao = database.emergencyRequestDao(),
        notificationDao = database.notificationDao(),
        chatMessageDao = database.chatMessageDao(),
        externalScope = viewModelScope
    )

    val currentUser: StateFlow<User?> = repository.currentUser

    val allListings: StateFlow<List<FoodListing>> = repository.getAllListings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allClaims: StateFlow<List<Claim>> = repository.getAllClaims()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allEmergencyRequests: StateFlow<List<EmergencyRequest>> = repository.getAllEmergencyRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val users: StateFlow<List<User>> = repository.getAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentLanguage = mutableStateOf("English") // "English", "Tamil", "Hindi"
    
    val darkModeOverride = mutableStateOf<Boolean?>(null) // null = system, true = dark, false = light

    val notifications: StateFlow<List<AppNotification>> = currentUser.flatMapLatest { user ->
        repository.getNotificationsForUser(user?.uid ?: "")
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<ChatMessage>> = repository.getChatMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    var isAILoading = mutableStateOf(false)

    fun login(email: String, role: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val success = repository.login(email, role)
            if (success) {
                onSuccess()
            }
        }
    }

    fun register(name: String, email: String, phone: String, role: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val success = repository.register(name, email, phone, role)
            if (success) {
                onSuccess()
            }
        }
    }

    fun logout(onSuccess: () -> Unit) {
        repository.logout()
        onSuccess()
    }

    fun createListing(
        foodName: String,
        description: String,
        quantity: String,
        foodType: String,
        cookedTime: String,
        expiryHours: Int,
        pickupAddress: String,
        latitude: Double,
        longitude: Double,
        contactNumber: String,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            isAILoading.value = true
            repository.createListing(
                foodName = foodName,
                description = description,
                quantity = quantity,
                foodType = foodType,
                cookedTime = cookedTime,
                expiryHours = expiryHours,
                pickupAddress = pickupAddress,
                latitude = latitude,
                longitude = longitude,
                contactNumber = contactNumber
            )
            isAILoading.value = false
            onComplete()
        }
    }

    fun claimFood(foodId: String) {
        viewModelScope.launch {
            repository.claimFood(foodId)
        }
    }

    fun acceptPickupTask(claimId: String) {
        viewModelScope.launch {
            repository.assignVolunteer(claimId)
        }
    }

    fun markPickupComplete(claimId: String) {
        viewModelScope.launch {
            repository.markPickupComplete(claimId)
        }
    }

    fun markDeliveryComplete(claimId: String) {
        viewModelScope.launch {
            repository.markDeliveryComplete(claimId)
        }
    }

    fun raiseEmergency(
        peopleCount: Int,
        description: String,
        latitude: Double,
        longitude: Double,
        contactNumber: String,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            repository.createEmergencyRequest(peopleCount, description, latitude, longitude, contactNumber)
            onComplete()
        }
    }

    fun resolveEmergency(reqId: String) {
        viewModelScope.launch {
            repository.fulfillEmergency(reqId)
        }
    }

    fun sendChatMessage(text: String) {
        viewModelScope.launch {
            repository.sendChatMessage(text)
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            repository.clearChat()
        }
    }
}
