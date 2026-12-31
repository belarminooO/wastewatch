package dam_a52057.wastewatch.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dam_a52057.wastewatch.MainActivity
import dam_a52057.wastewatch.data.repository.InventoryRepository
import kotlinx.coroutines.flow.first
import dam_a52057.wastewatch.util.Validade

@HiltWorker
class ExpiryNotificationWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val inventoryRepository: InventoryRepository
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return Result.success()
        }

        createNotificationChannel()

        val itemsWithProduct = inventoryRepository.getAllActiveItemsWithProduct().first()
        val urgentItems = itemsWithProduct.filter { Validade.diasRestantes(it.item.expiryDate) <= 2 }

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Tocar na notificacao abre a aplicacao
        val abrirApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )

        for (itemInfo in urgentItems) {
            val dias = Validade.diasRestantes(itemInfo.item.expiryDate)
            val message = Validade.mensagem(itemInfo.product.name, dias)

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_alert) // Fallback icon
                .setContentTitle("Alerta de Validade")
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(abrirApp)
                .setAutoCancel(true)
                .build()

            notificationManager.notify(itemInfo.item.id, notification)
        }

        return Result.success()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Avisos de Validade"
            val descriptionText = "Notificações para produtos a expirar"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "EXPIRY_ALERTS"

        // Verifica logo, sem esperar pelo proximo dia
        fun checkNow(context: Context) {
            val workRequest = androidx.work.OneTimeWorkRequestBuilder<ExpiryNotificationWorker>().build()
            androidx.work.WorkManager.getInstance(context).enqueueUniqueWork(
                "ExpiryAlertsNow",
                androidx.work.ExistingWorkPolicy.REPLACE,
                workRequest
            )
        }

        fun schedule(context: Context) {
            val workRequest = androidx.work.PeriodicWorkRequestBuilder<ExpiryNotificationWorker>(
                1, java.util.concurrent.TimeUnit.DAYS
            ).build()

            androidx.work.WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "ExpiryAlerts",
                androidx.work.ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
        }
    }
}
