package dam_a52057.wastewatch.data.repository

import dam_a52057.wastewatch.data.local.dao.InventoryItemDao
import dam_a52057.wastewatch.data.local.dao.ProductDao
import dam_a52057.wastewatch.data.local.entity.InventoryItemEntity
import dam_a52057.wastewatch.data.local.entity.ProductEntity
import dam_a52057.wastewatch.data.model.RemoteInventoryItem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

// Junta um item vindo da casa partilhada com o inventario deste telemovel.
// O id do produto e diferente em cada telemovel, por isso o produto e procurado pelo nome e marca.
@Singleton
class InventoryMerger @Inject constructor(
    private val inventoryItemDao: InventoryItemDao,
    private val productDao: ProductDao
) {
    private val mutex = Mutex()

    suspend fun merge(remoteItem: RemoteInventoryItem, householdId: String) = mutex.withLock {
        // 1. Procurar pelo remoteId
        var existingItem = inventoryItemDao.getByRemoteId(remoteItem.id)

        // 2. Procurar um item local igual que ainda nao foi enviado
        if (existingItem == null) {
            existingItem = inventoryItemDao.getAllActiveItemsWithProduct().first().find {
                it.item.remoteId == null &&
                    mesmoProduto(it.product, remoteItem) &&
                    it.item.expiryDate == remoteItem.expiryDate &&
                    it.item.quantity == remoteItem.quantity
            }?.item

            if (existingItem != null) {
                inventoryItemDao.updateRemoteId(existingItem.id, remoteItem.id, householdId)
            }
        }

        // O que esta no telemovel e mais recente
        if (existingItem != null && remoteItem.lastUpdated <= existingItem.lastUpdated) return@withLock

        val newItem = InventoryItemEntity(
            id = existingItem?.id ?: 0,
            productId = encontrarProduto(remoteItem, existingItem),
            expiryDate = remoteItem.expiryDate,
            quantity = remoteItem.quantity,
            storageLocation = remoteItem.storageLocation,
            addedDate = existingItem?.addedDate ?: System.currentTimeMillis(),
            isConsumed = remoteItem.isConsumed,
            remoteId = remoteItem.id,
            householdId = householdId,
            lastUpdated = remoteItem.lastUpdated
        )

        if (existingItem == null) {
            inventoryItemDao.insert(newItem)
        } else {
            inventoryItemDao.update(newItem)
        }
    }

    private suspend fun encontrarProduto(remoteItem: RemoteInventoryItem, existingItem: InventoryItemEntity?): Int {
        val atual = existingItem?.let { productDao.getProductById(it.productId) }
        if (atual != null && mesmoProduto(atual, remoteItem)) return atual.id

        val igual = productDao.getProductByNameAndBrand(remoteItem.productName, remoteItem.productBrand)
        if (igual != null) return igual.id

        return productDao.insert(
            ProductEntity(
                name = remoteItem.productName,
                brand = remoteItem.productBrand.ifBlank { null }
            )
        ).toInt()
    }

    private fun mesmoProduto(produto: ProductEntity, remoteItem: RemoteInventoryItem): Boolean =
        produto.name == remoteItem.productName && (produto.brand ?: "") == remoteItem.productBrand
}
