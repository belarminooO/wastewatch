package dam_a52057.wastewatch

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import dam_a52057.wastewatch.data.local.AppDatabase
import dam_a52057.wastewatch.data.local.entity.InventoryItemEntity
import dam_a52057.wastewatch.data.local.entity.ProductEntity
import dam_a52057.wastewatch.data.model.RemoteInventoryItem
import dam_a52057.wastewatch.data.repository.InventoryMerger
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

// Simula um segundo telemovel na mesma casa
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class InventoryMergerTest {

    private lateinit var db: AppDatabase
    private lateinit var merger: InventoryMerger

    private val leiteRemoto = RemoteInventoryItem(
        id = "r1", productId = 1, productName = "Leite", productBrand = "Mimosa",
        expiryDate = 5000, quantity = 2, lastUpdated = 100
    )

    @Before
    fun abrir() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
        merger = InventoryMerger(db.inventoryItemDao(), db.productDao())
    }

    @After
    fun fechar() = db.close()

    private suspend fun ativos() = db.inventoryItemDao().getAllActiveItemsWithProduct().first()

    @Test
    fun produtosComOMesmoIdNoutroTelemovelNaoSeTrocam() = runBlocking {
        // Neste telemovel o produto 1 e o arroz, no outro e o leite
        val arroz = db.productDao().insert(ProductEntity(name = "Arroz")).toInt()
        assertEquals(1, arroz)

        merger.merge(leiteRemoto, "casa")

        assertEquals("Leite", ativos().single().product.name)
    }

    @Test
    fun oMesmoItemNaoFicaRepetido() = runBlocking {
        val id = db.productDao().insert(ProductEntity(name = "Leite", brand = "Mimosa")).toInt()
        db.inventoryItemDao().insert(
            InventoryItemEntity(productId = id, expiryDate = 5000, quantity = 2, lastUpdated = 100)
        )

        merger.merge(leiteRemoto, "casa")
        merger.merge(leiteRemoto, "casa")

        assertEquals("r1", ativos().single().item.remoteId)
        assertEquals(1, db.productDao().getAllProducts().first().size)
    }

    @Test
    fun soAceitaAlteracoesMaisRecentes() = runBlocking {
        merger.merge(leiteRemoto, "casa")
        merger.merge(leiteRemoto.copy(quantity = 9, lastUpdated = 50), "casa")
        assertEquals(2, ativos().single().item.quantity)

        merger.merge(leiteRemoto.copy(quantity = 1, lastUpdated = 200), "casa")
        assertEquals(1, ativos().single().item.quantity)

        merger.merge(leiteRemoto.copy(lastUpdated = 300).apply { isConsumed = true }, "casa")
        assertTrue(ativos().isEmpty())
    }

    @Test
    fun produtoSemMarcaEEncontrado() = runBlocking {
        val id = db.productDao().insert(ProductEntity(name = "Ovos", categoryId = null)).toInt()
        merger.merge(leiteRemoto.copy(productName = "Ovos", productBrand = ""), "casa")
        assertEquals(id, ativos().single().product.id)
    }
}
