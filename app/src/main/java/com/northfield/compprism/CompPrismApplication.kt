package com.northfield.compprism

import android.app.Application
import com.northfield.compprism.data.billing.BillingRepository
import com.northfield.compprism.data.local.CompPrismDatabase
import com.northfield.compprism.data.local.OfferRepository
import com.northfield.compprism.data.local.PreferencesRepository
import com.northfield.compprism.data.remote.CloudSyncRepository
import com.northfield.compprism.data.remote.OfferExtractorService

class AppContainer(application: Application) {
    private val database: CompPrismDatabase by lazy {
        CompPrismDatabase.getInstance(application)
    }
    val offerRepository: OfferRepository by lazy {
        OfferRepository(database.jobOfferDao())
    }
    val preferencesRepository: PreferencesRepository by lazy {
        PreferencesRepository(application)
    }
    val billingRepository: BillingRepository by lazy {
        BillingRepository(application)
    }
    val offerExtractorService: OfferExtractorService by lazy {
        OfferExtractorService(application)
    }
    val cloudSyncRepository: CloudSyncRepository by lazy {
        CloudSyncRepository(application)
    }
}

class CompPrismApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        container.billingRepository.startConnection()
    }
}
