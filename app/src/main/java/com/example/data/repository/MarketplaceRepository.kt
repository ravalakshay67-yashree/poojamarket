package com.example.data.repository

import com.example.data.dao.MarketplaceDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

class MarketplaceRepository(private val dao: MarketplaceDao) {

    // Users
    fun getAllUsers(): Flow<List<User>> = dao.getAllUsersFlow()
    
    suspend fun getUserById(userId: Long): User? = dao.getUserById(userId)
    
    fun getUsersByRole(role: String): Flow<List<User>> = dao.getUsersByRoleFlow(role)
    
    suspend fun insertUser(user: User): Long = dao.insertUser(user)
    
    suspend fun updateUser(user: User) = dao.updateUser(user)

    // Services
    val allServices: Flow<List<Service>> = dao.getAllServicesFlow()
    
    suspend fun getServiceById(id: Long): Service? = dao.getServiceById(id)
    
    fun getServicesByProvider(providerId: Long): Flow<List<Service>> = 
        dao.getServicesByProviderFlow(providerId)
        
    suspend fun insertService(service: Service): Long = dao.insertService(service)
    
    suspend fun updateService(service: Service) = dao.updateService(service)
    
    suspend fun deleteService(service: Service) = dao.deleteService(service)

    // Slots
    val allSlots: Flow<List<AvailabilitySlot>> = dao.getAllSlotsFlow()

    fun getSlotsForProvider(providerId: Long): Flow<List<AvailabilitySlot>> = 
        dao.getSlotsForProviderFlow(providerId)
        
    suspend fun getAvailableSlotsForDate(providerId: Long, dateString: String): List<AvailabilitySlot> =
        dao.getAvailableSlotsForDate(providerId, dateString)
        
    suspend fun insertSlot(slot: AvailabilitySlot): Long = dao.insertSlot(slot)
    
    suspend fun deleteSlot(slotId: Long) = dao.deleteSlot(slotId)
    
    suspend fun updateSlotBooking(providerId: Long, dateString: String, timeString: String, isBooked: Boolean) =
        dao.updateSlotBookingStatus(providerId, dateString, timeString, isBooked)

    // Bookings
    val allBookings: Flow<List<Booking>> = dao.getAllBookingsFlow()
    
    fun getBookingsByCustomer(customerId: Long): Flow<List<Booking>> = 
        dao.getBookingsByCustomerFlow(customerId)
        
    fun getBookingsByProvider(providerId: Long): Flow<List<Booking>> = 
        dao.getBookingsByProviderFlow(providerId)
        
    suspend fun insertBooking(booking: Booking): Long = dao.insertBooking(booking)
    
    suspend fun updateBooking(booking: Booking) = dao.updateBooking(booking)

    // Transactions
    val allTransactions: Flow<List<MarketplaceTransaction>> = dao.getAllTransactionsFlow()
    
    suspend fun insertTransaction(transaction: MarketplaceTransaction): Long = dao.insertTransaction(transaction)

    // Reviews
    val allReviews: Flow<List<Review>> = dao.getAllReviewsFlow()

    fun getReviewsForService(serviceId: Long): Flow<List<Review>> = dao.getReviewsForServiceFlow(serviceId)

    fun getReviewsForProvider(providerId: Long): Flow<List<Review>> = dao.getReviewsForProviderFlow(providerId)

    suspend fun getReviewForBooking(bookingId: Long): Review? = dao.getReviewForBooking(bookingId)

    suspend fun insertReview(review: Review): Long = dao.insertReview(review)

    // Notifications
    fun getNotificationsForUser(userId: Long): Flow<List<UserNotification>> = dao.getNotificationsForUserFlow(userId)
    
    suspend fun insertNotification(notification: UserNotification): Long = dao.insertNotification(notification)
    
    suspend fun markNotificationRead(notificationId: Long) = dao.markNotificationRead(notificationId)
    
    suspend fun markAllNotificationsRead(userId: Long) = dao.markAllNotificationsRead(userId)
    
    suspend fun deleteNotification(notificationId: Long) = dao.deleteNotification(notificationId)

    // --- CLOUD SYNC DIRECT DAO EXPOSURE ---
    suspend fun clearAllData() {
        dao.clearNotifications()
        dao.clearTransactions()
        dao.clearReviews()
        dao.clearBookings()
        dao.clearSlots()
        dao.clearServices()
        dao.clearUsers()
    }

    suspend fun insertAllData(
        users: List<User>,
        services: List<Service>,
        slots: List<AvailabilitySlot>,
        bookings: List<Booking>,
        transactions: List<MarketplaceTransaction>,
        reviews: List<Review>,
        notifications: List<UserNotification> = emptyList()
    ) {
        if (users.isNotEmpty()) dao.insertUsers(users)
        if (services.isNotEmpty()) dao.insertServices(services)
        if (slots.isNotEmpty()) dao.insertSlots(slots)
        if (bookings.isNotEmpty()) dao.insertBookings(bookings)
        if (transactions.isNotEmpty()) dao.insertTransactions(transactions)
        if (reviews.isNotEmpty()) dao.insertReviews(reviews)
        if (notifications.isNotEmpty()) dao.insertNotifications(notifications)
    }
}
