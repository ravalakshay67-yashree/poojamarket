package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.data.database.MarketplaceDatabase
import com.example.data.repository.MarketplaceRepository
import com.example.ui.screens.MainAppContainer
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MarketplaceViewModel
import com.example.ui.viewmodel.MarketplaceViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Core persistence initialize securely wrapping any potential exceptions
        val repository = try {
            val database = MarketplaceDatabase.getDatabase(applicationContext, lifecycleScope)
            val dao = database.marketplaceDao()
            
            lifecycleScope.launch(Dispatchers.IO) {
                try {
                    MarketplaceDatabase.checkAndSeedDatabase(database)
                    android.util.Log.d("Marketplace", "Marketplace database successfully checked/seeded.")
                } catch (seedingError: Exception) {
                    android.util.Log.e("Marketplace", "Error during marketplace database seeding", seedingError)
                }
            }
            MarketplaceRepository(dao)
        } catch (dbError: Exception) {
            android.util.Log.e("Marketplace", "Critical failure initializing actual database, fallback mode active", dbError)
            // If the database setup fails completely, build a fallback using an in-memory database to prevent crashes
            try {
                val fallbackDb = androidx.room.Room.inMemoryDatabaseBuilder(
                    applicationContext,
                    MarketplaceDatabase::class.java
                ).build()
                MarketplaceRepository(fallbackDb.marketplaceDao())
            } catch (fallbackError: Exception) {
                android.util.Log.e("Marketplace", "Severe critical failure creating fallback in-memory database", fallbackError)
                throw fallbackError
            }
        }

        // Connect ViewModel
        val viewModel = ViewModelProvider(
            this,
            MarketplaceViewModelFactory(application, repository)
        )[MarketplaceViewModel::class.java]

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainAppContainer(viewModel = viewModel)
                }
            }
        }
    }
}
