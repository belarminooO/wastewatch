package dam_a52057.wastewatch

import android.content.ComponentName
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class ManifestTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()

    // Com o arranque automatico, o WorkManager nao consegue criar o worker do Hilt
    @Test
    fun workManagerNaoArrancaSozinho() {
        val provider = context.packageManager.getProviderInfo(
            ComponentName(context, "androidx.startup.InitializationProvider"),
            PackageManager.GET_META_DATA
        )
        assertFalse(provider.metaData.containsKey("androidx.work.WorkManagerInitializer"))
    }

    @Test
    fun osDadosNaoVaoParaACopiaDeSeguranca() {
        assertEquals(0, context.applicationInfo.flags and ApplicationInfo.FLAG_ALLOW_BACKUP)
    }
}
