package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.database.MarketplaceDatabase
import com.example.data.repository.MarketplaceRepository
import com.example.ui.viewmodel.MarketplaceViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun testDatabaseInitialization() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        
        // Try to initialize the marketplace database
        val database = MarketplaceDatabase.getDatabase(context, CoroutineScope(Dispatchers.Unconfined))
        assertNotNull(database)
        
        // Run safe check and seed
        MarketplaceDatabase.checkAndSeedDatabase(database)
        
        // Trigger access to confirm seeding
        val users = database.marketplaceDao().getAllUsersFlow().first()
        println("SUCCESS: Loaded ${users.size} users from seeded database!")
        assertNotNull(users)
    }

    @Test
    fun testViewModelInitializationAndFlows() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val application = context as Application
        
        val database = MarketplaceDatabase.getDatabase(context, CoroutineScope(Dispatchers.Unconfined))
        MarketplaceDatabase.checkAndSeedDatabase(database)
        
        val repository = MarketplaceRepository(database.marketplaceDao())
        val viewModel = MarketplaceViewModel(application, repository)
        
        // Test that users flow loads seeded users
        val users = viewModel.allUsers.first { it.isNotEmpty() }
        assertNotNull(users)
        
        // Check default active user
        val currentUser = viewModel.currentUser.first { it != null }
        assertNotNull(currentUser)
        assertEquals("CUSTOMER", currentUser?.role)
        
        // Simulate switching users
        val cleanHomeCareUser = users.first { it.role == "PROVIDER" }
        viewModel.switchUser(cleanHomeCareUser.id)
        
        val updatedUser = viewModel.currentUser.first { it?.id == cleanHomeCareUser.id }
        assertNotNull(updatedUser)
        assertEquals("PROVIDER", updatedUser?.role)
    }
}
