package dam_a52057.wastewatch.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import dam_a52057.wastewatch.data.local.dao.CategoryDao
import dam_a52057.wastewatch.data.local.dao.InventoryItemDao
import dam_a52057.wastewatch.data.local.dao.ProductDao
import dam_a52057.wastewatch.data.local.dao.ShoppingItemDao
import dam_a52057.wastewatch.data.local.dao.MealPlanDao
import dam_a52057.wastewatch.data.local.entity.CategoryEntity
import dam_a52057.wastewatch.data.local.entity.InventoryItemEntity
import dam_a52057.wastewatch.data.local.entity.ProductEntity
import dam_a52057.wastewatch.data.local.entity.ShoppingItemEntity
import dam_a52057.wastewatch.data.local.entity.MealPlanEntity

@Database(
    entities = [
        CategoryEntity::class,
        ProductEntity::class,
        InventoryItemEntity::class,
        ShoppingItemEntity::class,
        MealPlanEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun categoryDao(): CategoryDao
    abstract fun productDao(): ProductDao
    abstract fun inventoryItemDao(): InventoryItemDao
    abstract fun shoppingItemDao(): ShoppingItemDao
    abstract fun mealPlanDao(): MealPlanDao
}
