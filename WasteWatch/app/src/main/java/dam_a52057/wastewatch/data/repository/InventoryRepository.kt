package dam_a52057.wastewatch.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import dam_a52057.wastewatch.data.local.dao.InventoryItemDao
import dam_a52057.wastewatch.data.local.dao.ProductDao
import dam_a52057.wastewatch.data.local.entity.InventoryItemEntity
import dam_a52057.wastewatch.data.local.entity.InventoryItemWithProduct
import dam_a52057.wastewatch.data.local.entity.ProductEntity
import dam_a52057.wastewatch.data.model.RemoteInventoryItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InventoryRepository @Inject constructor(
    private val inventoryItemDao: InventoryItemDao,
    private val productDao: ProductDao,
    private val authRepository: AuthRepository,
    private val inventoryMerger: InventoryMerger
) {
    private val db = FirebaseFirestore.getInstance()
    private var syncListener: ListenerRegistration? = null
    private val repositoryScope = CoroutineScope(Dispatchers.IO)
    
    // Cache para evitar processar itens que nós próprios acabámos de enviar
    private val beingProcessedRemoteIds: MutableSet<String> = ConcurrentHashMap.newKeySet()

    fun getAllActiveItems(): Flow<List<InventoryItemEntity>> =
        inventoryItemDao.getAllActiveItems()

    fun getAllActiveItemsWithProduct(): Flow<List<InventoryItemWithProduct>> =
        inventoryItemDao.getAllActiveItemsWithProduct()

    fun getCountInDateRange(start: Long, end: Long): Flow<Int> =
        inventoryItemDao.getCountInDateRange(start, end)

    fun getUrgentCount(threshold: Long): Flow<Int> =
        inventoryItemDao.getCountInDateRange(0, threshold)

    suspend fun addItem(item: InventoryItemEntity): Long {
        val updatedItem = item.copy(lastUpdated = System.currentTimeMillis())
        val id = inventoryItemDao.insert(updatedItem)
        repositoryScope.launch { syncItemToCloud(id) }
        return id
    }

    suspend fun updateItem(item: InventoryItemEntity) {
        val updatedItem = item.copy(lastUpdated = System.currentTimeMillis())
        inventoryItemDao.update(updatedItem)
        repositoryScope.launch { syncItemToCloud(updatedItem.id.toLong()) }
    }

    suspend fun deleteItem(item: InventoryItemEntity) {
        inventoryItemDao.deleteById(item.id)
        val householdId = getHouseholdId()
        if (householdId != null && item.remoteId != null) {
            db.collection("households").document(householdId)
                .collection("inventory").document(item.remoteId).delete()
        }
    }

    suspend fun consumeItem(item: InventoryItemEntity) {
        if (item.quantity > 1) {
            updateItem(item.copy(quantity = item.quantity - 1))
        } else {
            markAsConsumed(item.id)
        }
    }

    suspend fun markAsConsumed(id: Int) {
        // Atualizar timestamp local para garantir que ganhamos a qualquer mudança remota antiga
        val item = inventoryItemDao.getById(id) ?: return
        val updatedItem = item.copy(isConsumed = true, lastUpdated = System.currentTimeMillis())
        inventoryItemDao.update(updatedItem)
        repositoryScope.launch { syncItemToCloud(id.toLong()) }
    }

    suspend fun getItemById(id: Int): InventoryItemEntity? =
        inventoryItemDao.getById(id)

    // --- Lógica de Sincronização ---

    fun startSync() {
        repositoryScope.launch {
            try {
                val householdId = getHouseholdId() ?: return@launch
                
                val localItems = inventoryItemDao.getAllActiveItemsWithProduct().first()
                localItems.forEach { 
                    if (it.item.remoteId == null) {
                        syncItemToCloud(it.item.id.toLong())
                    }
                }

                syncListener?.remove()
                syncListener = db.collection("households").document(householdId)
                    .collection("inventory")
                    .addSnapshotListener { snapshot, e ->
                        if (e != null || snapshot == null) return@addSnapshotListener
                        
                        repositoryScope.launch {
                            try {
                                snapshot.documentChanges.forEach { change ->
                                    val docId = change.document.id
                                    // Ignorar se formos nós a processar este ID agora
                                    if (beingProcessedRemoteIds.contains(docId)) return@forEach
                                    
                                    val remoteItem = change.document.toObject(RemoteInventoryItem::class.java).copy(id = docId)
                                    when (change.type) {
                                        com.google.firebase.firestore.DocumentChange.Type.ADDED,
                                        com.google.firebase.firestore.DocumentChange.Type.MODIFIED -> {
                                            inventoryMerger.merge(remoteItem, householdId)
                                        }
                                        com.google.firebase.firestore.DocumentChange.Type.REMOVED -> {
                                            inventoryItemDao.deleteByRemoteId(remoteItem.id)
                                        }
                                    }
                                }
                            } catch (err: Exception) {
                                err.printStackTrace()
                            }
                        }
                    }
            } catch (err: Exception) {
                err.printStackTrace()
            }
        }
    }

    private suspend fun syncItemToCloud(localId: Long) {
        try {
            val householdId = getHouseholdId() ?: return
            val itemWithProduct = inventoryItemDao.getWithProductById(localId.toInt()) ?: return
            
            val remoteItem = RemoteInventoryItem(
                productId = itemWithProduct.product.id,
                productName = itemWithProduct.product.name,
                productBrand = itemWithProduct.product.brand ?: "",
                productImageUrl = "",
                expiryDate = itemWithProduct.item.expiryDate,
                quantity = itemWithProduct.item.quantity,
                storageLocation = itemWithProduct.item.storageLocation,
                isConsumed = itemWithProduct.item.isConsumed,
                lastUpdated = itemWithProduct.item.lastUpdated // Usar sempre o timestamp local como fonte de verdade
            )

            val collection = db.collection("households").document(householdId).collection("inventory")
            
            if (itemWithProduct.item.remoteId != null) {
                beingProcessedRemoteIds.add(itemWithProduct.item.remoteId)
                try {
                    collection.document(itemWithProduct.item.remoteId).set(remoteItem).await()
                } finally {
                    beingProcessedRemoteIds.remove(itemWithProduct.item.remoteId)
                }
            } else {
                val docRef = collection.add(remoteItem).await()
                beingProcessedRemoteIds.add(docRef.id)
                inventoryItemDao.updateRemoteId(localId.toInt(), docRef.id, householdId)
                // Pequeno delay para garantir que o Room atualizou antes de libertar o ID
                delay(500)
                beingProcessedRemoteIds.remove(docRef.id)
            }
        } catch (err: Exception) {
            err.printStackTrace()
        }
    }

    private suspend fun getHouseholdId(): String? {
        val userId = authRepository.currentUser?.uid ?: return null
        return authRepository.getUserData(userId).getOrNull()?.householdId
    }

    fun stopSync() {
        syncListener?.remove()
        syncListener = null
    }

    fun getTotalActiveCount(): Flow<Int> = inventoryItemDao.getTotalActiveCount()
    fun getTop5UrgentItemsWithProduct(): Flow<List<InventoryItemWithProduct>> = inventoryItemDao.getTop5UrgentItemsWithProduct()

    suspend fun seedTestData() {
        val now = System.currentTimeMillis()
        val oneDay = 24 * 60 * 60 * 1000L
        
        // 1. Inserir produtos de teste
        val p1Id = productDao.insert(ProductEntity(name = "Peito de Frango", brand = "Lidl Poupança", categoryId = 2))
        val p2Id = productDao.insert(ProductEntity(name = "Arroz Agulha", brand = "Cigala", categoryId = 8))
        val p3Id = productDao.insert(ProductEntity(name = "Molho de Tomate", brand = "Guloso", categoryId = 8))
        val p4Id = productDao.insert(ProductEntity(name = "Queijo Flamengo", brand = "Terra Nostra", categoryId = 1))
        val p5Id = productDao.insert(ProductEntity(name = "Leite Meio Gordo", brand = "Mimosa", categoryId = 1))
        val p6Id = productDao.insert(ProductEntity(name = "Ovos do Campo XL", brand = "Matutano", categoryId = 8))
        
        // 2. Inserir itens de inventário correspondentes
        addItem(InventoryItemEntity(productId = p1Id.toInt(), expiryDate = now + oneDay * 2, quantity = 2, storageLocation = "Frigorífico"))
        addItem(InventoryItemEntity(productId = p2Id.toInt(), expiryDate = now + oneDay * 30, quantity = 1, storageLocation = "Despensa"))
        addItem(InventoryItemEntity(productId = p3Id.toInt(), expiryDate = now + oneDay * 15, quantity = 3, storageLocation = "Despensa"))
        addItem(InventoryItemEntity(productId = p4Id.toInt(), expiryDate = now + oneDay * 4, quantity = 2, storageLocation = "Frigorífico"))
        addItem(InventoryItemEntity(productId = p5Id.toInt(), expiryDate = now + oneDay * 7, quantity = 4, storageLocation = "Frigorífico"))
        addItem(InventoryItemEntity(productId = p6Id.toInt(), expiryDate = now + oneDay * 3, quantity = 12, storageLocation = "Frigorífico"))
    }
}
