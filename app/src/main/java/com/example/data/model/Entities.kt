package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val role: String, // "CUSTOMER", "PROVIDER", "ADMIN"
    val avatarColorHex: String = "#6200EE",
    val rating: Double = 5.0,
    val balance: Double = 500.0, // Default virtual wallet balance for customers
    val earnings: Double = 0.0,  // Service provider total earnings
    val isApproved: Boolean = true, // Admin can toggle approval
    val biography: String = "Traditional Vedic Scholar specializing in sacred recitations, rituals, and spiritual guidance.",
    val portfolio: String = "Organized over 200+ major family liturgies, holy recitations, and corporate blessings.",
    val serviceArea: String = "All Metropolitan Regions & Online Video",
    val firebaseUid: String? = null
)

@Entity(tableName = "services")
data class Service(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val providerId: Long,
    val providerName: String,
    val name: String,
    val category: String, // e.g., "Cleaning", "Repair", "Wellness", "Tutoring"
    val description: String,
    val price: Double,
    val durationMinutes: Int = 60,
    val rating: Double = 4.8,
    val reviewCount: Int = 12,
    val iconName: String = "Build" // Icon identifier for display
)

@Entity(tableName = "availability_slots")
data class AvailabilitySlot(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val providerId: Long,
    val providerName: String,
    val dateString: String, // "2026-05-29"
    val timeString: String, // "09:00 AM", "11:00 AM", etc.
    val isBooked: Boolean = false
)

@Entity(tableName = "bookings")
data class Booking(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val serviceId: Long,
    val serviceName: String,
    val category: String,
    val customerId: Long,
    val customerName: String,
    val providerId: Long,
    val providerName: String,
    val bookingDate: String, // "2026-05-29"
    val bookingTime: String, // "09:00 AM"
    val totalPrice: Double,
    val status: String, // "PENDING", "ACCEPTED", "COMPLETED", "CANCELLED"
    val paymentStatus: String, // "UNPAID", "PROCESSING", "PAID", "REFUNDED"
    val paymentId: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "transactions")
data class MarketplaceTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookingId: Long,
    val serviceName: String,
    val amount: Double,
    val paymentMethod: String = "Credit Card",
    val paymentId: String = "TXN-" + UUID.randomUUID().toString().substring(0, 8).uppercase(),
    val cardLast4: String = "4242",
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "SUCCESS" // "SUCCESS", "FAILED"
)

@Entity(tableName = "reviews")
data class Review(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookingId: Long,
    val serviceId: Long,
    val customerId: Long,
    val customerName: String,
    val providerId: Long,
    val rating: Int, // 1 to 5 stars
    val comment: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class UserNotification(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val bookingId: Long,
    val title: String,
    val message: String,
    val status: String = "UNREAD", // "UNREAD", "READ"
    val timestamp: Long = System.currentTimeMillis()
)

data class CloudSyncContainer(
    val users: List<User> = emptyList(),
    val services: List<Service> = emptyList(),
    val slots: List<AvailabilitySlot> = emptyList(),
    val bookings: List<Booking> = emptyList(),
    val transactions: List<MarketplaceTransaction> = emptyList(),
    val reviews: List<Review> = emptyList(),
    val notifications: List<UserNotification> = emptyList()
)

