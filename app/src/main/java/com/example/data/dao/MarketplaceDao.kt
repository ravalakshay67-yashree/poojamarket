package com.example.data.dao

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MarketplaceDao {

    // --- USERS ---
    @Query("SELECT * FROM users")
    fun getAllUsersFlow(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserById(userId: Long): User?

    @Query("SELECT * FROM users WHERE role = :role")
    fun getUsersByRoleFlow(role: String): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Update
    suspend fun updateUser(user: User)

    // --- SERVICES ---
    @Query("SELECT * FROM services")
    fun getAllServicesFlow(): Flow<List<Service>>

    @Query("SELECT * FROM services WHERE id = :id")
    suspend fun getServiceById(id: Long): Service?

    @Query("SELECT * FROM services WHERE providerId = :providerId")
    fun getServicesByProviderFlow(providerId: Long): Flow<List<Service>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(service: Service): Long

    @Update
    suspend fun updateService(service: Service)

    @Delete
    suspend fun deleteService(service: Service)

    // --- AVAILABILITY SLOTS ---
    @Query("SELECT * FROM availability_slots")
    fun getAllSlotsFlow(): Flow<List<AvailabilitySlot>>

    @Query("SELECT * FROM availability_slots WHERE providerId = :providerId")
    fun getSlotsForProviderFlow(providerId: Long): Flow<List<AvailabilitySlot>>

    @Query("SELECT * FROM availability_slots WHERE providerId = :providerId AND dateString = :dateString AND isBooked = 0")
    suspend fun getAvailableSlotsForDate(providerId: Long, dateString: String): List<AvailabilitySlot>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSlot(slot: AvailabilitySlot): Long

    @Query("DELETE FROM availability_slots WHERE id = :slotId")
    suspend fun deleteSlot(slotId: Long)

    @Query("UPDATE availability_slots SET isBooked = :isBooked WHERE providerId = :providerId AND dateString = :dateString AND timeString = :timeString")
    suspend fun updateSlotBookingStatus(providerId: Long, dateString: String, timeString: String, isBooked: Boolean)

    // --- BOOKINGS ---
    @Query("SELECT * FROM bookings ORDER BY createdAt DESC")
    fun getAllBookingsFlow(): Flow<List<Booking>>

    @Query("SELECT * FROM bookings WHERE customerId = :customerId ORDER BY createdAt DESC")
    fun getBookingsByCustomerFlow(customerId: Long): Flow<List<Booking>>

    @Query("SELECT * FROM bookings WHERE providerId = :providerId ORDER BY createdAt DESC")
    fun getBookingsByProviderFlow(providerId: Long): Flow<List<Booking>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: Booking): Long

    @Update
    suspend fun updateBooking(booking: Booking)

    // --- TRANSACTIONS ---
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactionsFlow(): Flow<List<MarketplaceTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: MarketplaceTransaction): Long

    // --- REVIEWS ---
    @Query("SELECT * FROM reviews ORDER BY timestamp DESC")
    fun getAllReviewsFlow(): Flow<List<Review>>

    @Query("SELECT * FROM reviews WHERE serviceId = :serviceId ORDER BY timestamp DESC")
    fun getReviewsForServiceFlow(serviceId: Long): Flow<List<Review>>

    @Query("SELECT * FROM reviews WHERE providerId = :providerId ORDER BY timestamp DESC")
    fun getReviewsForProviderFlow(providerId: Long): Flow<List<Review>>

    @Query("SELECT * FROM reviews WHERE bookingId = :bookingId LIMIT 1")
    suspend fun getReviewForBooking(bookingId: Long): Review?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: Review): Long

    // --- NOTIFICATIONS ---
    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY timestamp DESC")
    fun getNotificationsForUserFlow(userId: Long): Flow<List<UserNotification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: UserNotification): Long

    @Query("UPDATE notifications SET status = 'READ' WHERE id = :notificationId")
    suspend fun markNotificationRead(notificationId: Long)

    @Query("UPDATE notifications SET status = 'READ' WHERE userId = :userId")
    suspend fun markAllNotificationsRead(userId: Long)

    @Query("DELETE FROM notifications WHERE id = :notificationId")
    suspend fun deleteNotification(notificationId: Long)

    // --- CLOUD DEVICE SYNC HELPER OPERATIONS ---
    @Query("DELETE FROM users")
    suspend fun clearUsers()

    @Query("DELETE FROM services")
    suspend fun clearServices()

    @Query("DELETE FROM availability_slots")
    suspend fun clearSlots()

    @Query("DELETE FROM bookings")
    suspend fun clearBookings()

    @Query("DELETE FROM transactions")
    suspend fun clearTransactions()

    @Query("DELETE FROM reviews")
    suspend fun clearReviews()

    @Query("DELETE FROM notifications")
    suspend fun clearNotifications()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<User>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServices(services: List<Service>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSlots(slots: List<AvailabilitySlot>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookings(bookings: List<Booking>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(transactions: List<MarketplaceTransaction>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviews(reviews: List<Review>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<UserNotification>)
}
