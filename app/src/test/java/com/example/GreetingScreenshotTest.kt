package com.example

import android.content.Context
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.Product
import com.example.data.ProductRepository
import com.example.ui.ProductScreen
import com.example.ui.ProductViewModel
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun test_product_screen_rendering() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    val dao = database.productDao()
    val repository = ProductRepository(dao)
    
    // Add some mock products to trigger chart
    runBlocking {
        dao.insertProduct(Product(id = 1, name = "Milk", price = 3.5, category = "Dairy"))
        dao.insertProduct(Product(id = 2, name = "Cheese", price = 12.0, category = "Dairy"))
        dao.insertProduct(Product(id = 3, name = "Yogurt", price = 5.0, category = "Dairy"))
    }
    
    val viewModel = ProductViewModel(repository)
    
    composeTestRule.setContent { 
      MyApplicationTheme { 
        ProductScreen(
            viewModel = viewModel,
            modifier = Modifier.fillMaxSize()
        ) 
      } 
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
    database.close()
  }
}
