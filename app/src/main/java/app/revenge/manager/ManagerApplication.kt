package app.revenge.manager

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.work.WorkManager
import app.revenge.manager.di.httpModule
import app.revenge.manager.di.managerModule
import app.revenge.manager.di.repositoryModule
import app.revenge.manager.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class ManagerApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@ManagerApplication)
            modules(
                httpModule,
                managerModule,
                viewModelModule,
                repositoryModule
            )
        }

        // No update checks. Ever.
        WorkManager.getInstance(applicationContext)
            .cancelUniqueWork("app.revenge.manager.UPDATE_CHECK")
    }


}